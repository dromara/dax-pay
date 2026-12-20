package cn.daxpay.open.channel.wechat.service.payment.alloc;

import cn.daxpay.open.channel.wechat.client.WechatChannelClient;
import cn.daxpay.open.channel.wechat.client.credential.WechatSdkCredential;
import cn.daxpay.open.channel.wechat.client.req.WechatAllocReq;
import cn.daxpay.open.channel.wechat.client.resp.WechatAllocResp;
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

/// # 微信分账执行业务服务
///
/// 通过 [WechatChannelClient] 调用子应用 dax-pay-channel-one 完成微信分账
/// (V3 profitsharing/orders / profitsharing/orders/{out_order_no} / profitsharing/orders/unfreeze)。
/// 请求构建、响应解析与状态映射在本类中完成。
///
/// 微信分账为纯查询式(无异步回调), 发起返回后靠同步轮询推进状态。
/// 多次分账档: 发起时 unfreeze_unsplit=false 保持冻结, 收尾经完结接口独立解冻剩余资金。
/// 结果判定: 子应用"结果未知/系统错误"与微信系统错误一律抛 [ChannelResultUnknownException],
/// 由编排层保持 processing 并注册延迟同步; 明确业务拒绝(余额不足/接收方非法等)仍抛 [BizInfoException]。
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatAllocService {

    /// 子应用系统内部错误码(与 channel-one 的 ChannelErrorCode#SYSTEM_ERROR 跨应用约定一致)
    ///
    /// 子应用未捕获的运行时异常可能发生在微信受理之后, 结果不可判定, 须按结果未知处理, 不可当明确拒绝置 fail
    private static final int SUB_APP_SYSTEM_ERROR_CODE = 10006;

    /// 微信系统错误码(上游已受理但内部处理失败, 结果不可判定, 须查询确认)
    private static final String WECHAT_SYSTEM_ERROR = "SYSTEM_ERROR";

    private final WechatChannelClient wechatChannelClient;

    /// 发起分账(V3 profitsharing/orders, unfreeze_unsplit 由完结模式决定)
    ///
    /// 微信分账发起返回 transactionId, 实际分账结果需查询确认(异步)。
    /// 本方法返回的明细结果均为 pending, 由编排层注册延迟同步。
    ///
    /// @param unfreezeUnsplit 是否随本笔解冻剩余冻结资金(分账即完结; false 保持冻结可多次分账)
    public AllocResultBo alloc(List<AllocDetailInfo> details, String allocNo, String transactionId,
                               Boolean unfreezeUnsplit, WechatSdkCredential credential) {
        WechatAllocReq req = new WechatAllocReq()
                .setOutOrderNo(allocNo)
                .setTransactionId(transactionId)
                .setUnfreezeUnsplit(unfreezeUnsplit)
                .setCredential(credential);
        List<WechatAllocReq.Receiver> receivers = new ArrayList<>();
        for (AllocDetailInfo d : details) {
            receivers.add(new WechatAllocReq.Receiver()
                    .setType(d.type())
                    .setAccount(d.account())
                    .setName(d.name())
                    .setAmount(d.amount())
                    .setDescription("订单分账"));
        }
        req.setReceivers(receivers);

        DaxResult<WechatAllocResp> result = wechatChannelClient.alloc(req);
        // 结果未知判定须先于"明确拒绝": 子应用结果未知/系统错误时微信可能已受理, 置 fail 会导致商户重发重复分账
        this.assertResultDetermined(result.getCode(), result.getMsg());
        if (result.getCode() != 0) {
            throw new BizInfoException(DaxPayErrorCode.TRADE_FAIL, "error.channel.wechat.allocFailed", result.getMsg());
        }
        WechatAllocResp resp = result.getData();
        // 微信系统错误: 上游已受理但内部处理失败, 结果不可判定, 同按结果未知处理
        this.assertNotSystemError(resp.getErrorCode(), resp.getErrorMsg());
        // 业务失败(余额不足/接收方非法/未开通分账等): 通道明确拒绝, 结果确定未受理
        if (StrUtil.isNotBlank(resp.getErrorCode())) {
            throw new BizInfoException(DaxPayErrorCode.TRADE_FAIL, "error.channel.wechat.allocFailed",
                    StrUtil.blankToDefault(resp.getErrorMsg(), resp.getErrorCode()));
        }
        // 发起成功: 返回 transactionId, 明细均为 pending
        AllocResultBo bo = new AllocResultBo().setOutAllocNo(resp.getTransactionId());
        List<AllocResultBo.DetailResult> detailResults = new ArrayList<>();
        for (AllocDetailInfo d : details) {
            detailResults.add(new AllocResultBo.DetailResult()
                    .setReceiverAccount(d.account())
                    .setResult(AllocDetailResultEnum.PENDING.getCode()));
        }
        bo.setDetails(detailResults);
        return bo;
    }

    /// 发起完结(V3 profitsharing/orders/unfreeze, 解冻剩余冻结资金给商户)
    ///
    /// 微信解冻为异步受理, 完结单状态由同步查询(outOrderNo=完结单号)推进。
    public AllocResultBo finish(String allocNo, String transactionId, WechatSdkCredential credential) {
        WechatAllocReq req = new WechatAllocReq()
                .setOutOrderNo(allocNo)
                .setTransactionId(transactionId)
                .setCredential(credential);
        DaxResult<WechatAllocResp> result = wechatChannelClient.allocFinish(req);
        // 结果未知判定须先于"明确拒绝"(同发起): 解冻可能已在微信侧受理
        this.assertResultDetermined(result.getCode(), result.getMsg());
        if (result.getCode() != 0) {
            throw new BizInfoException(DaxPayErrorCode.TRADE_FAIL, "error.channel.wechat.allocFailed", result.getMsg());
        }
        WechatAllocResp resp = result.getData();
        this.assertNotSystemError(resp.getErrorCode(), resp.getErrorMsg());
        if (StrUtil.isNotBlank(resp.getErrorCode())) {
            throw new BizInfoException(DaxPayErrorCode.TRADE_FAIL, "error.channel.wechat.allocFailed",
                    StrUtil.blankToDefault(resp.getErrorMsg(), resp.getErrorCode()));
        }
        // 受理成功: 完结单整体 pending, 延迟同步推进
        return new AllocResultBo()
                .setOutAllocNo(resp.getTransactionId())
                .setFinishState(AllocDetailResultEnum.PENDING.getCode());
    }

    /// 子应用返回码判定: 结果未知/系统错误一律抛结果未知异常
    ///
    /// - 10009 结果未知: 子应用对上游传输异常(读超时/响应中断)主动返回, 微信可能已受理;
    /// - 10006 系统内部错误: 子应用未捕获的运行时异常, 可能发生在上游受理之后, 同样不可判定。
    /// 其余非 0 码(通道不存在/配置无效/参数校验)表示请求未到达微信, 由调用方按明确拒绝处理。
    private void assertResultDetermined(int code, String msg) {
        if (code == ChannelResultUnknownException.RESULT_UNKNOWN_CODE || code == SUB_APP_SYSTEM_ERROR_CODE) {
            throw new ChannelResultUnknownException("pay.error.channelResultUnknown", new RuntimeException(msg));
        }
    }

    /// 微信响应系统错误判定(SYSTEM_ERROR): 结果不可判定, 按结果未知处理
    private void assertNotSystemError(String errorCode, String errorMsg) {
        if (WECHAT_SYSTEM_ERROR.equals(errorCode)) {
            throw new ChannelResultUnknownException("pay.error.channelResultUnknown",
                    new RuntimeException(StrUtil.blankToDefault(errorMsg, errorCode)));
        }
    }

    /// 同步查询分账状态(V3 profitsharing/orders/{out_order_no})
    public AllocResultBo sync(String allocNo, String transactionId, WechatSdkCredential credential) {
        WechatAllocReq req = new WechatAllocReq()
                .setOutOrderNo(allocNo)
                .setTransactionId(transactionId)
                .setCredential(credential);

        DaxResult<WechatAllocResp> result = wechatChannelClient.allocSync(req);
        if (result.getCode() != 0) {
            return new AllocResultBo()
                    .setSyncSuccess(false)
                    .setSyncErrorMsg(result.getMsg());
        }
        WechatAllocResp resp = result.getData();
        if (StrUtil.isNotBlank(resp.getErrorCode())) {
            log.warn("微信分账查询业务失败: allocNo={}, errorCode={}, errorMsg={}",
                    allocNo, resp.getErrorCode(), resp.getErrorMsg());
            return new AllocResultBo()
                    .setSyncSuccess(false)
                    .setSyncErrorCode(resp.getErrorCode())
                    .setSyncErrorMsg(StrUtil.blankToDefault(resp.getErrorMsg(), "微信分账查询失败"));
        }
        // 映射逐明细结果
        AllocResultBo bo = new AllocResultBo().setOutAllocNo(resp.getTransactionId());
        List<AllocResultBo.DetailResult> detailResults = new ArrayList<>();
        if (Objects.nonNull(resp.getReceivers())) {
            for (WechatAllocResp.ReceiverResult r : resp.getReceivers()) {
                detailResults.add(new AllocResultBo.DetailResult()
                        .setReceiverAccount(r.getAccount())
                        .setAmount(r.getAmount())
                        .setResult(mapDetailResult(r.getResult()))
                        .setErrorMsg(r.getFailReason())
                        .setFinishTime(r.getFinishTime()));
            }
        }
        bo.setDetails(detailResults);
        return bo;
    }

    /// 同步查询完结单状态(按 outOrderNo 查询解冻单, 无明细按整体 state 推进)
    ///
    /// 查询幂等, 失败不改单据状态: 一律返回 syncSuccess=false 保持 processing 由下次同步推进。
    public AllocResultBo syncFinish(String allocNo, String transactionId, WechatSdkCredential credential) {
        WechatAllocReq req = new WechatAllocReq()
                .setOutOrderNo(allocNo)
                .setTransactionId(transactionId)
                .setCredential(credential);
        DaxResult<WechatAllocResp> result = wechatChannelClient.allocSync(req);
        if (result.getCode() != 0) {
            return new AllocResultBo()
                    .setSyncSuccess(false)
                    .setSyncErrorMsg(result.getMsg());
        }
        WechatAllocResp resp = result.getData();
        if (StrUtil.isNotBlank(resp.getErrorCode())) {
            log.warn("微信分账完结查询业务失败: allocNo={}, errorCode={}, errorMsg={}",
                    allocNo, resp.getErrorCode(), resp.getErrorMsg());
            return new AllocResultBo()
                    .setSyncSuccess(false)
                    .setSyncErrorCode(resp.getErrorCode())
                    .setSyncErrorMsg(StrUtil.blankToDefault(resp.getErrorMsg(), "微信分账完结查询失败"));
        }
        // 完结单无接收方明细, 按解冻单整体状态推进
        return new AllocResultBo()
                .setOutAllocNo(resp.getTransactionId())
                .setFinishState(mapFinishState(resp.getState()));
    }

    /// 映射微信解冻单整体状态到平台完结状态(FINISHED → success / CLOSED → fail / 其他 → pending)
    private String mapFinishState(String state) {
        if (Objects.equals(state, "FINISHED")) {
            return AllocDetailResultEnum.SUCCESS.getCode();
        }
        if (Objects.equals(state, "CLOSED")) {
            return AllocDetailResultEnum.FAIL.getCode();
        }
        return AllocDetailResultEnum.PENDING.getCode();
    }

    /// 映射微信明细状态到平台明细结果
    /// PENDING → pending / SUCCESS → success / CLOSED → fail / 其他 → pending
    private String mapDetailResult(String state) {
        if (Objects.equals(state, "SUCCESS")) {
            return AllocDetailResultEnum.SUCCESS.getCode();
        } else if (Objects.equals(state, "CLOSED")) {
            return AllocDetailResultEnum.FAIL.getCode();
        } else if (Objects.equals(state, "PENDING")) {
            return AllocDetailResultEnum.PENDING.getCode();
        }
        // 未知状态保持 pending
        return AllocDetailResultEnum.PENDING.getCode();
    }

    /// 分账明细信息(策略层传递)
    public record AllocDetailInfo(String type, String account, String name, Long amount) {
    }
}
