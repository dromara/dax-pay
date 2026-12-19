package cn.daxpay.open.channel.dougong.strategy.terminal;

import cn.daxpay.open.channel.dougong.client.DougongChannelClient;
import cn.daxpay.open.channel.dougong.client.req.DougongTerminalOperateReq;
import cn.daxpay.open.channel.dougong.client.resp.DougongTerminalOperateResp;
import cn.daxpay.open.channel.dougong.service.isv.DougongIsvConfigAssembler;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.device.terminal.bo.TerminalOperateResult;
import cn.daxpay.open.payment.device.terminal.bo.TerminalPullQuery;
import cn.daxpay.open.payment.device.terminal.bo.TerminalSnapshot;
import cn.daxpay.open.payment.device.terminal.bo.TerminalSnapshotPage;
import cn.daxpay.open.payment.device.terminal.entity.DeviceChannelTerminal;
import cn.daxpay.open.payment.device.terminal.strategy.AbsChannelTerminalStrategy;
import cn.daxpay.open.platform.core.enums.pay.channel.ChannelTerminalStatusEnum;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.hutool.core.util.IdUtil;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/// # 斗拱终端报备策略
///
/// 编排壳: 按通道商户号解析汇付商户号与归属服务商凭证后, 经 [DougongChannelClient]
/// 转发子应用执行斗拱终端新增、状态同步与解绑注销:
/// - 报备: 新增终端(固定扫码枪), 成功回传 device_id 作通道侧终端号;
/// - 同步: 按通道侧终端号查询绑定状态;
/// - 注销: 按通道侧终端号与解绑原因执行解绑。
@Slf4j
@Service
@RequiredArgsConstructor
public class DougongTerminalStrategy extends AbsChannelTerminalStrategy {

    private final DougongChannelClient client;
    private final DougongIsvConfigAssembler assembler;

    @Override
    public ProductEnum getProduct() {
        return ProductEnum.DOUGONG_PAY;
    }

    @Override
    public boolean supportsSync() {
        return true;
    }

    @Override
    public boolean supportsCancel() {
        return true;
    }

    @Override
    public boolean supportsImport() {
        return true;
    }

    @Override
    public boolean cancelReasonRequired() {
        return true;
    }

    @Override
    public List<TerminalSnapshot> pull(String mchNo, String channelMchNo, TerminalPullQuery query) {
        var credential = assembler.buildConfig(mchNo, channelMchNo, null);
        return TerminalSnapshotPage.collect(credential.getMerchantNo(), "common", null, query.outTerminalNo(), 50,
                page -> client.terminalQueryPage(new DougongTerminalOperateReq()
                        .setCredential(credential).setHuifuId(credential.getMerchantNo())
                        .setDeviceId(query.outTerminalNo()).setPageNum(page).setPageSize(50)));
    }

    @Override
    public TerminalOperateResult submit(DeviceChannelTerminal terminal, String systemTerminalNo) {
        if (StrUtil.isNotBlank(terminal.getOutTerminalNo())) {
            // 已有通道侧终端号，不重复发起
            throw new BizInfoException("error.device.terminal.reportDuplicate");
        }
        return binding(client.terminalRegister(buildReq(terminal).setDeviceName(terminal.getName())), null);
    }

    @Override
    public TerminalOperateResult sync(DeviceChannelTerminal terminal, String systemTerminalNo) {
        requireDevice(terminal);
        return binding(client.terminalSync(buildReq(terminal)), terminal.getOutTerminalNo());
    }

    @Override
    public TerminalOperateResult cancel(DeviceChannelTerminal terminal, String systemTerminalNo, String reason) {
        requireDevice(terminal);
        if (StrUtil.isBlank(reason) || reason.length() > 100) {
            // 斗拱解绑须提供原因
            throw new BizInfoException("terminal.reason");
        }
        var result = client.terminalCancel(buildReq(terminal).setReason(reason));
        if (result == null || result.getCode() != 0 || result.getData() == null || result.getData().isPending()) {
            return TerminalOperateResult.pending(terminal.getOutTerminalNo());
        }
        return result.getData().isSuccess()
                ? TerminalOperateResult.success(ChannelTerminalStatusEnum.LOGGED.getCode(), null)
                : TerminalOperateResult.fail(result.getData().getErrorMsg());
    }

    private TerminalOperateResult binding(DaxResult<DougongTerminalOperateResp> result, String expectedId) {
        if (result == null || result.getCode() != 0 || result.getData() == null) {
            return TerminalOperateResult.pending(expectedId);
        }
        var response = result.getData();
        if (response.isPending() || (expectedId != null && !expectedId.equals(response.getDeviceId()))) {
            return TerminalOperateResult.pending(expectedId == null ? response.getDeviceId() : expectedId);
        }
        if (!response.isSuccess()) {
            return TerminalOperateResult.fail(response.getErrorMsg());
        }
        String id = response.getDeviceId();
        return StrUtil.isNotBlank(id) && id.length() <= 64 && "Y".equals(response.getBindStatus())
                ? TerminalOperateResult.success(ChannelTerminalStatusEnum.SUBMIT.getCode(), id)
                : TerminalOperateResult.pending(id);
    }

    private void requireDevice(DeviceChannelTerminal terminal) {
        if (StrUtil.isBlank(terminal.getOutTerminalNo())) {
            // 同步与注销须已获得通道终端号
            throw new BizInfoException("terminal.invalid");
        }
    }

    private DougongTerminalOperateReq buildReq(DeviceChannelTerminal terminal) {
        var credential = assembler.buildConfig(terminal.getMchNo(), terminal.getChannelMchNo(), null);
        if (!"common".equals(terminal.getType()) || StrUtil.isBlank(credential.getMerchantNo())) {
            // 斗拱仅支持标准上报
            throw new BizInfoException("terminal.invalid");
        }
        return new DougongTerminalOperateReq().setCredential(credential).setHuifuId(credential.getMerchantNo())
                .setOperationNo(IdUtil.getSnowflakeNextIdStr()).setDeviceId(terminal.getOutTerminalNo());
    }
}
