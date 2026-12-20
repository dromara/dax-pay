package cn.daxpay.open.channel.douyin.service.payment.alloc;

import cn.daxpay.open.channel.douyin.client.DouyinChannelClient;
import cn.daxpay.open.channel.douyin.client.credential.DouyinSdkCredential;
import cn.daxpay.open.channel.douyin.client.req.DouyinAllocReq;
import cn.daxpay.open.channel.douyin.client.resp.DouyinAllocResp;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/// # 抖音分账执行业务服务
///
/// 通过 [DouyinChannelClient] 调用子应用 dax-pay-channel-one 完成抖音分账
/// (splitFund / querySplitFund / finishSplitFund)。
/// 抖音分账有异步回调, 发起时需传 notifyUrl。
///
/// 多次分账档: 发起时 unfreeze_unsplit=false 保持冻结, 收尾经 finishSplitFund 独立解冻。
/// 完结结果判定: 子应用"结果未知/系统错误"与抖音系统错误一律抛 [ChannelResultUnknownException],
/// 由编排层保持 processing 并注册延迟同步; 明确业务拒绝(接收方非法/余额不足等)仍抛 [BizInfoException]。
@Slf4j
@Service
@RequiredArgsConstructor
public class DouyinAllocService {

    /// 子应用系统内部错误码(与 channel-one 的 ChannelErrorCode#SYSTEM_ERROR 跨应用约定一致)
    ///
    /// 子应用未捕获的运行时异常可能发生在抖音受理之后, 结果不可判定, 须按结果未知处理
    private static final int SUB_APP_SYSTEM_ERROR_CODE = 10006;

    /// 抖音系统错误码(上游已受理但内部处理失败, 结果不可判定, 须查询确认)
    private static final String DOUYIN_SYSTEM_ERROR = "SYSTEM_ERROR";

    private final DouyinChannelClient douyinChannelClient;

    /// 发起分账(splitFund, unfreeze_unsplit 由完结模式决定)
    ///
    /// 抖音分账发起返回 orderId, 实际分账结果通过异步回调或查询确认。
    ///
    /// @param unfreezeUnsplit 是否随本笔解冻剩余冻结资金(分账即完结; false 保持冻结可多次分账)
    public AllocResultBo alloc(List<AllocDetailInfo> details, String allocNo, String tradeNo,
                               Boolean unfreezeUnsplit, String notifyUrl, DouyinSdkCredential credential) {
        DouyinAllocReq req = new DouyinAllocReq()
                .setOutTradeNo(allocNo)
                .setTradeNo(tradeNo)
                .setUnfreezeUnsplit(unfreezeUnsplit)
                .setNotifyUrl(notifyUrl)
                .setCredential(credential);
        List<DouyinAllocReq.ReceiverInfo> receiverInfos = new ArrayList<>();
        for (AllocDetailInfo d : details) {
            receiverInfos.add(new DouyinAllocReq.ReceiverInfo()
                    .setType(d.type())
                    .setAccount(d.account())
                    .setName(d.name())
                    .setAmount(d.amount()));
        }
        req.setReceiverInfoDtos(receiverInfos);

        DaxResult<DouyinAllocResp> result = douyinChannelClient.alloc(req);
        // 结果未知判定须先于"明确拒绝"(同完结): 分账可能已在抖音侧受理
        this.assertResultDetermined(result.getCode(), result.getMsg());
        if (result.getCode() != 0) {
            throw new BizInfoException(DaxPayErrorCode.TRADE_FAIL, "error.channel.douyin.allocFailed", result.getMsg());
        }
        DouyinAllocResp resp = result.getData();
        if (Objects.isNull(resp)) {
            // 子应用 code=0 但响应体缺失: 是否受理不可判定, 按结果未知处理防重复分账
            throw new ChannelResultUnknownException("pay.error.channelResultUnknown",
                    new RuntimeException("抖音分账响应体为空"));
        }
        this.assertNotSystemError(resp.getErrorCode(), resp.getErrorMsg());
        if (StrUtil.isNotBlank(resp.getErrorCode())) {
            throw new BizInfoException(DaxPayErrorCode.TRADE_FAIL, "error.channel.douyin.allocFailed",
                    StrUtil.blankToDefault(resp.getErrorMsg(), resp.getErrorCode()));
        }
        AllocResultBo bo = new AllocResultBo().setOutAllocNo(resp.getOrderId());
        List<AllocResultBo.DetailResult> detailResults = new ArrayList<>();
        for (AllocDetailInfo d : details) {
            detailResults.add(new AllocResultBo.DetailResult()
                    .setReceiverAccount(d.account())
                    .setResult(AllocDetailResultEnum.PENDING.getCode()));
        }
        bo.setDetails(detailResults);
        return bo;
    }

    /// 发起完结(解冻剩余冻结资金, finishSplitFund)
    ///
    /// 抖音完结为异步受理, 完结单状态由查询/回调推进。
    public AllocResultBo finish(String allocNo, String tradeNo, String notifyUrl,
                                DouyinSdkCredential credential) {
        DouyinAllocReq req = new DouyinAllocReq()
                .setOutTradeNo(allocNo)
                .setTradeNo(tradeNo)
                .setNotifyUrl(notifyUrl)
                .setCredential(credential);
        DaxResult<DouyinAllocResp> result = douyinChannelClient.allocFinish(req);
        // 结果未知判定须先于"明确拒绝"(同发起): 解冻可能已在抖音侧受理
        this.assertResultDetermined(result.getCode(), result.getMsg());
        if (result.getCode() != 0) {
            throw new BizInfoException(DaxPayErrorCode.TRADE_FAIL, "error.channel.douyin.allocFailed", result.getMsg());
        }
        DouyinAllocResp resp = result.getData();
        this.assertNotSystemError(resp.getErrorCode(), resp.getErrorMsg());
        if (StrUtil.isNotBlank(resp.getErrorCode())) {
            throw new BizInfoException(DaxPayErrorCode.TRADE_FAIL, "error.channel.douyin.allocFailed",
                    StrUtil.blankToDefault(resp.getErrorMsg(), resp.getErrorCode()));
        }
        // 受理成功: 完结单整体 pending, 延迟同步推进
        return new AllocResultBo()
                .setOutAllocNo(resp.getOrderId())
                .setFinishState(AllocDetailResultEnum.PENDING.getCode());
    }

    /// 子应用返回码判定: 结果未知/系统错误一律抛结果未知异常
    ///
    /// - 10009 结果未知: 子应用对上游传输异常(读超时/响应中断)主动返回, 抖音可能已受理;
    /// - 10006 系统内部错误: 子应用未捕获的运行时异常, 可能发生在上游受理之后, 同样不可判定。
    /// 其余非 0 码(通道不存在/配置无效/参数校验)表示请求未到达抖音, 由调用方按明确拒绝处理。
    private void assertResultDetermined(int code, String msg) {
        if (code == ChannelResultUnknownException.RESULT_UNKNOWN_CODE || code == SUB_APP_SYSTEM_ERROR_CODE) {
            throw new ChannelResultUnknownException("pay.error.channelResultUnknown", new RuntimeException(msg));
        }
    }

    /// 抖音响应系统错误判定(SYSTEM_ERROR): 结果不可判定, 按结果未知处理
    private void assertNotSystemError(String errorCode, String errorMsg) {
        if (DOUYIN_SYSTEM_ERROR.equals(errorCode)) {
            throw new ChannelResultUnknownException("pay.error.channelResultUnknown",
                    new RuntimeException(StrUtil.blankToDefault(errorMsg, errorCode)));
        }
    }

    /// 同步查询完结单状态(querySplitFund, 无明细按整体 status 推进)
    ///
    /// 查询幂等, 失败不改单据状态: 一律返回 syncSuccess=false 保持 processing 由下次同步推进。
    public AllocResultBo syncFinish(String allocNo, String tradeNo, DouyinSdkCredential credential) {
        DouyinAllocReq req = new DouyinAllocReq()
                .setOutTradeNo(allocNo)
                .setTradeNo(tradeNo)
                .setCredential(credential);
        DaxResult<DouyinAllocResp> result = douyinChannelClient.allocSync(req);
        if (result.getCode() != 0) {
            return new AllocResultBo()
                    .setSyncSuccess(false)
                    .setSyncErrorMsg(result.getMsg());
        }
        DouyinAllocResp resp = result.getData();
        if (StrUtil.isNotBlank(resp.getErrorCode())) {
            return new AllocResultBo()
                    .setSyncSuccess(false)
                    .setSyncErrorCode(resp.getErrorCode())
                    .setSyncErrorMsg(StrUtil.blankToDefault(resp.getErrorMsg(), "抖音分账完结查询失败"));
        }
        return new AllocResultBo()
                .setOutAllocNo(resp.getOrderId())
                .setFinishState(mapFinishState(resp.getStatus()));
    }

    /// 映射抖音完结单整体状态(SUCCESS/FINISHED → success / FAIL/CLOSED → fail / 其他 → pending)
    public static String mapFinishState(String state) {
        if (Objects.equals(state, "SUCCESS") || Objects.equals(state, "FINISHED")) {
            return AllocDetailResultEnum.SUCCESS.getCode();
        }
        if (Objects.equals(state, "FAIL") || Objects.equals(state, "CLOSED")) {
            return AllocDetailResultEnum.FAIL.getCode();
        }
        return AllocDetailResultEnum.PENDING.getCode();
    }

    /// 同步查询分账状态(querySplitFund)
    public AllocResultBo sync(String allocNo, String tradeNo, DouyinSdkCredential credential) {
        DouyinAllocReq req = new DouyinAllocReq()
                .setOutTradeNo(allocNo)
                .setTradeNo(tradeNo)
                .setCredential(credential);

        DaxResult<DouyinAllocResp> result = douyinChannelClient.allocSync(req);
        if (result.getCode() != 0) {
            return new AllocResultBo()
                    .setSyncSuccess(false)
                    .setSyncErrorMsg(result.getMsg());
        }
        DouyinAllocResp resp = result.getData();
        if (StrUtil.isNotBlank(resp.getErrorCode())) {
            return new AllocResultBo()
                    .setSyncSuccess(false)
                    .setSyncErrorCode(resp.getErrorCode())
                    .setSyncErrorMsg(StrUtil.blankToDefault(resp.getErrorMsg(), "抖音分账查询失败"));
        }
        AllocResultBo bo = new AllocResultBo().setOutAllocNo(resp.getOrderId());
        List<AllocResultBo.DetailResult> detailResults = new ArrayList<>();
        if (Objects.nonNull(resp.getReceiverSplitResultDtos())) {
            for (DouyinAllocResp.ReceiverSplitResult r : resp.getReceiverSplitResultDtos()) {
                detailResults.add(new AllocResultBo.DetailResult()
                        .setReceiverAccount(r.getAccount())
                        .setAmount(r.getAmount())
                        .setResult(mapDetailResult(r.getSplitStatus()))
                        .setErrorMsg(r.getFailReason())
                        .setFinishTime(r.getFinishTime()));
            }
        }
        bo.setDetails(detailResults);
        return bo;
    }

    /// 映射抖音明细状态(SUCCESS → success / CLOSED → fail / PROCESSING → pending)
    private String mapDetailResult(String state) {
        if (Objects.equals(state, "SUCCESS")) {
            return AllocDetailResultEnum.SUCCESS.getCode();
        } else if (Objects.equals(state, "CLOSED") || Objects.equals(state, "FAIL")) {
            return AllocDetailResultEnum.FAIL.getCode();
        }
        return AllocDetailResultEnum.PENDING.getCode();
    }

    /// 分账明细信息
    public record AllocDetailInfo(String type, String account, String name, Long amount) {
    }
}
