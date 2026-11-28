package cn.daxpay.open.channel.alipay.service.payment.alloc;

import cn.daxpay.open.channel.alipay.client.AlipayChannelClient;
import cn.daxpay.open.channel.alipay.client.credential.AlipaySdkCredential;
import cn.daxpay.open.channel.alipay.client.req.AlipayAllocReq;
import cn.daxpay.open.channel.alipay.client.resp.AlipayAllocResp;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.alloc.bo.AllocResultBo;
import cn.daxpay.open.payment.trade.alloc.enums.AllocDetailResultEnum;
import cn.daxpay.open.platform.core.code.DaxPayErrorCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/// # 支付宝分账执行业务服务
///
/// 通过 [AlipayChannelClient] 调用子应用 dax-pay-channel-one 完成支付宝分账
/// (alipay.trade.order.settle / alipay.trade.order.settle.query)。
/// 请求构建、响应解析与状态映射在本类中完成。
///
/// 支付宝分账为纯查询式(无异步回调), 发起返回 settle_no 后靠同步轮询推进状态。
/// 多次分账档: 发起时 royalty_finish=false 保持冻结, 收尾经 settle 空明细 + royalty_finish=true 独立解冻。
/// 结果判定: 子应用"结果未知/系统错误/SDK 调用失败"与支付宝系统错误一律抛 [ChannelResultUnknownException],
/// 由编排层保持 processing 并注册延迟同步; 明确业务拒绝(接收方未绑定等)仍抛 [BizInfoException]。
@Slf4j
@Service
@RequiredArgsConstructor
public class AlipayAllocService {

    /// 支付宝时间格式(东八区本地时间字面量)
    private static final DateTimeFormatter ALIPAY_DATE_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /// 异步分账模式
    private static final String ROYALTY_MODE_ASYNC = "async";

    /// 子应用系统内部错误码(与 channel-one 的 ChannelErrorCode#SYSTEM_ERROR 跨应用约定一致)
    ///
    /// 子应用未捕获的运行时异常可能发生在支付宝受理之后, 结果不可判定, 须按结果未知处理
    private static final int SUB_APP_SYSTEM_ERROR_CODE = 10006;

    /// 子应用 SDK 调用失败错误码(与 channel-one 的 ChannelErrorCode#SDK_CALL_FAILED 跨应用约定一致)
    ///
    /// 支付宝 SDK 的 AlipayApiException 同时覆盖本地签名异常与上游传输失败(读超时/连接中断),
    /// 后者请求可能已送达支付宝, 结果不可判定
    private static final int SUB_APP_SDK_CALL_FAILED_CODE = 10003;

    /// 支付宝网关服务不可用返回码(系统错误, 结果不可判定)
    private static final String ALIPAY_GATEWAY_UNAVAILABLE = "20000";

    /// 支付宝系统错误子码(上游受理后内部处理失败, 结果不可判定)
    private static final String ALIPAY_SUB_SYSTEM_ERROR = "ACQ.SYSTEM_ERROR";

    private final AlipayChannelClient alipayChannelClient;

    /// 发起分账(alipay.trade.order.settle)
    ///
    /// 支付宝分账发起返回 settle_no, 但实际分账结果需查询确认(异步分账)。
    /// 本方法返回的明细结果均为 pending, 由编排层注册延迟同步。
    ///
    /// @param royaltyFinish 是否随本笔解冻剩余冻结资金(分账即完结; false 保持冻结可多次分账)
    public AllocResultBo alloc(List<AllocDetailInfo> details, String allocNo, String outOrderNo,
                               Boolean royaltyFinish, AlipaySdkCredential credential) {
        AlipayAllocReq req = new AlipayAllocReq()
                .setOutRequestNo(allocNo)
                .setTradeNo(outOrderNo)
                .setRoyaltyMode(ROYALTY_MODE_ASYNC)
                .setRoyaltyFinish(royaltyFinish)
                .setCredential(credential);
        // 构建分账子参数
        List<AlipayAllocReq.RoyaltyParam> royaltyParams = new ArrayList<>();
        for (AllocDetailInfo d : details) {
            royaltyParams.add(new AlipayAllocReq.RoyaltyParam()
                    .setTransInType(d.transInType())
                    .setTransIn(d.transIn())
                    .setAmount(d.amount()));
        }
        req.setRoyaltyParameters(royaltyParams);

        return this.doAlloc(req, details);
    }

    /// 发起完结(解冻剩余冻结资金给商户, royalty_parameters 为空 + royalty_finish=true)
    ///
    /// 支付宝解冻也走 settle 接口(异步受理), 完结单状态由同步查询推进。
    public AllocResultBo finish(String allocNo, String outOrderNo, AlipaySdkCredential credential) {
        AlipayAllocReq req = new AlipayAllocReq()
                .setOutRequestNo(allocNo)
                .setTradeNo(outOrderNo)
                .setRoyaltyFinish(Boolean.TRUE)
                .setCredential(credential);
        return this.doAlloc(req, List.of());
    }

    /// 分账/完结发起公共实现
    private AllocResultBo doAlloc(AlipayAllocReq req, List<AllocDetailInfo> details) {
        DaxResult<AlipayAllocResp> result = alipayChannelClient.alloc(req);
        // 结果未知判定须先于"明确拒绝": 子应用结果未知/系统错误/SDK 传输失败时支付宝可能已受理,
        // 误判明确拒绝会置 fail 并回退原支付分账状态, 商户换号重发即造成重复分账
        this.assertResultDetermined(result.getCode(), result.getMsg());
        if (result.getCode() != 0) {
            throw new BizInfoException(DaxPayErrorCode.TRADE_FAIL, "error.channel.alipay.allocFailed", result.getMsg());
        }
        AlipayAllocResp resp = result.getData();
        // 网关服务不可用/系统错误子码: 结果不可判定, 同按结果未知处理
        this.assertNotSystemError(resp.getCode(), resp.getSubCode(), resp.getSubMsg());
        // 支付宝业务失败(如接收方未绑定): 通道明确拒绝, 结果确定未受理
        if (StrUtil.isNotBlank(resp.getSubCode())) {
            throw new BizInfoException(DaxPayErrorCode.TRADE_FAIL, "error.channel.alipay.allocFailed",
                    StrUtil.blankToDefault(resp.getSubMsg(), resp.getSubCode()));
        }
        // 发起成功: 返回 settle_no, 明细均为 pending(异步分账); 完结单无明细, 整体 pending
        AllocResultBo bo = new AllocResultBo().setOutAllocNo(resp.getSettleNo());
        List<AllocResultBo.DetailResult> detailResults = new ArrayList<>();
        for (AllocDetailInfo d : details) {
            detailResults.add(new AllocResultBo.DetailResult()
                    .setReceiverAccount(d.transIn())
                    .setResult(AllocDetailResultEnum.PENDING.getCode()));
        }
        bo.setDetails(detailResults);
        if (details.isEmpty()) {
            bo.setFinishState(AllocDetailResultEnum.PENDING.getCode());
        }
        return bo;
    }

    /// 子应用返回码判定: 结果未知/系统错误/SDK 调用失败一律抛结果未知异常
    ///
    /// - 10009 结果未知: 子应用对上游传输异常(读超时/响应中断)主动返回, 支付宝可能已受理;
    /// - 10006 系统内部错误: 子应用未捕获的运行时异常, 可能发生在上游受理之后, 同样不可判定;
    /// - 10003 SDK 调用失败: AlipayApiException 含上游传输失败, 请求可能已送达支付宝。
    /// 其余非 0 码(通道不存在/配置无效/参数校验)表示请求未到达支付宝, 由调用方按明确拒绝处理。
    private void assertResultDetermined(int code, String msg) {
        if (code == ChannelResultUnknownException.RESULT_UNKNOWN_CODE
                || code == SUB_APP_SYSTEM_ERROR_CODE
                || code == SUB_APP_SDK_CALL_FAILED_CODE) {
            throw new ChannelResultUnknownException("pay.error.channelResultUnknown", new RuntimeException(msg));
        }
    }

    /// 支付宝响应系统错误判定(网关 20000 / 子码 ACQ.SYSTEM_ERROR): 结果不可判定, 按结果未知处理
    private void assertNotSystemError(String code, String subCode, String subMsg) {
        if (ALIPAY_GATEWAY_UNAVAILABLE.equals(code) || ALIPAY_SUB_SYSTEM_ERROR.equals(subCode)) {
            throw new ChannelResultUnknownException("pay.error.channelResultUnknown",
                    new RuntimeException(StrUtil.blankToDefault(subMsg, StrUtil.blankToDefault(subCode, code))));
        }
    }

    /// 同步查询分账状态(alipay.trade.order.settle.query)
    public AllocResultBo sync(String allocNo, String outOrderNo,
                              List<String> receiverAccounts, AlipaySdkCredential credential) {
        AlipayAllocReq req = new AlipayAllocReq()
                .setOutRequestNo(allocNo)
                .setTradeNo(outOrderNo)
                .setCredential(credential);

        DaxResult<AlipayAllocResp> result = alipayChannelClient.allocSync(req);
        if (result.getCode() != 0) {
            return new AllocResultBo()
                    .setSyncSuccess(false)
                    .setSyncErrorMsg(result.getMsg());
        }
        AlipayAllocResp resp = result.getData();
        // 支付宝业务失败(如分账单不存在): 透传错误, 保持 processing 由定时任务兜底
        if (StrUtil.isNotBlank(resp.getSubCode())) {
            log.warn("支付宝分账查询业务失败: allocNo={}, subCode={}, subMsg={}",
                    allocNo, resp.getSubCode(), resp.getSubMsg());
            return new AllocResultBo()
                    .setSyncSuccess(false)
                    .setSyncErrorCode(resp.getSubCode())
                    .setSyncErrorMsg(StrUtil.blankToDefault(resp.getSubMsg(), "支付宝分账查询失败"));
        }
        // 映射逐明细结果
        AllocResultBo bo = new AllocResultBo().setOutAllocNo(resp.getSettleNo());
        List<AllocResultBo.DetailResult> detailResults = new ArrayList<>();
        if (Objects.nonNull(resp.getRoyaltyDetailList())) {
            for (AlipayAllocResp.RoyaltyDetailResult r : resp.getRoyaltyDetailList()) {
                detailResults.add(new AllocResultBo.DetailResult()
                        .setReceiverAccount(r.getTransIn())
                        .setOutDetailId(r.getDetailId())
                        .setResult(mapDetailResult(r.getState()))
                        .setErrorMsg(r.getErrorDesc())
                        .setFinishTime(parseAlipayDate(r.getExecuteDt())));
            }
        }
        bo.setDetails(detailResults);
        return bo;
    }

    /// 同步查询完结单状态(完结单无明细, 接口成功即视为解冻完成)
    ///
    /// 支付宝纯解冻单查询不返回逐明细结果, 以接口受理成功(code=10000)为完结完成依据;
    /// 业务失败(如无冻结资金可解冻)返回 syncSuccess=false 保持 processing 由定时任务/人工兜底。
    public AllocResultBo syncFinish(String allocNo, String outOrderNo, AlipaySdkCredential credential) {
        AlipayAllocReq req = new AlipayAllocReq()
                .setOutRequestNo(allocNo)
                .setTradeNo(outOrderNo)
                .setCredential(credential);
        DaxResult<AlipayAllocResp> result = alipayChannelClient.allocSync(req);
        if (result.getCode() != 0) {
            return new AllocResultBo()
                    .setSyncSuccess(false)
                    .setSyncErrorMsg(result.getMsg());
        }
        AlipayAllocResp resp = result.getData();
        if (StrUtil.isNotBlank(resp.getSubCode())) {
            log.warn("支付宝分账完结查询业务失败: allocNo={}, subCode={}, subMsg={}",
                    allocNo, resp.getSubCode(), resp.getSubMsg());
            return new AllocResultBo()
                    .setSyncSuccess(false)
                    .setSyncErrorCode(resp.getSubCode())
                    .setSyncErrorMsg(StrUtil.blankToDefault(resp.getSubMsg(), "支付宝分账完结查询失败"));
        }
        // 完结单以接口成功为完成依据
        return new AllocResultBo()
                .setOutAllocNo(resp.getSettleNo())
                .setFinishState(AllocDetailResultEnum.SUCCESS.getCode());
    }

    /// 映射支付宝明细状态到平台明细结果
    /// PROCESSING → pending / SUCCESS → success / 其他 → fail
    private String mapDetailResult(String state) {
        if (Objects.equals(state, "SUCCESS")) {
            return AllocDetailResultEnum.SUCCESS.getCode();
        } else if (Objects.equals(state, "PROCESSING")) {
            return AllocDetailResultEnum.PENDING.getCode();
        }
        return AllocDetailResultEnum.FAIL.getCode();
    }

    /// 解析支付宝时间字面量(东八区 yyyy-MM-dd HH:mm:ss)为 OffsetDateTime
    private OffsetDateTime parseAlipayDate(String dateStr) {
        if (StrUtil.isBlank(dateStr)) {
            return null;
        }
        return LocalDateTime.parse(dateStr, ALIPAY_DATE_FMT).atOffset(ZoneOffset.ofHours(8));
    }

    /// 分账明细信息(策略层传递, 避免直接依赖实体)
    public record AllocDetailInfo(String transInType, String transIn, Long amount) {
    }
}
