package cn.daxpay.open.channel.vbill.strategy.terminal;

import cn.daxpay.open.channel.vbill.client.VbillChannelClient;
import cn.daxpay.open.channel.vbill.client.req.VbillTerminalOperateReq;
import cn.daxpay.open.channel.vbill.client.resp.VbillTerminalOperateResp;
import cn.daxpay.open.channel.vbill.service.isv.VbillIsvConfigAssembler;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.device.terminal.bo.TerminalExtraField;
import cn.daxpay.open.payment.device.terminal.bo.TerminalOperateResult;
import cn.daxpay.open.payment.device.terminal.entity.DeviceChannelTerminal;
import cn.daxpay.open.payment.device.terminal.strategy.AbsChannelTerminalStrategy;
import cn.daxpay.open.platform.common.json.util.JacksonUtil;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.hutool.core.map.MapUtil;
import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/// # 随行付终端报备策略
///
/// 编排壳: 组装随行付服务商与天阙商户凭证及扩展参数后，经 [VbillChannelClient] 转发子应用执行
/// 终端报备绑定、解绑注销与状态同步，并将通道返回的 `pn` 写入 [TerminalOperateResult#deviceNo]。
@Slf4j
@Service
@RequiredArgsConstructor
public class VbillTerminalStrategy extends AbsChannelTerminalStrategy {

    private final VbillChannelClient vbillChannelClient;
    private final VbillIsvConfigAssembler assembler;

    @Override
    public ProductEnum getProduct() {
        return ProductEnum.VBILL_PAY;
    }

    /// 随行付终端报备扩展参数(运营端结构化表单展示, 存储于通道终端 extra JSON)
    @Override
    public List<TerminalExtraField> getExtraFields() {
        return List.of(
                TerminalExtraField.input("storeId", I18nUtil.get("terminal.storeId"), "storeId"),
                TerminalExtraField.input("devicesName", I18nUtil.get("terminal.devicesName"), "devicesName"),
                TerminalExtraField.input("belongTo", I18nUtil.get("terminal.belongTo"), "0 / 1"),
                TerminalExtraField.input("modelNo", I18nUtil.get("terminal.modelNo"), "modelNo"),
                TerminalExtraField.input("serialNo", I18nUtil.get("terminal.serialNo"), "serialNo"));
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
    public TerminalOperateResult submit(DeviceChannelTerminal terminal, String systemTerminalNo) {
        return resolve(vbillChannelClient.terminalRegister(buildReq(terminal, systemTerminalNo)), null);
    }

    @Override
    public TerminalOperateResult cancel(DeviceChannelTerminal terminal, String systemTerminalNo) {
        requireNumber(terminal);
        return resolve(vbillChannelClient.terminalCancel(buildReq(terminal, systemTerminalNo)), terminal.getOutTerminalNo());
    }

    @Override
    public TerminalOperateResult sync(DeviceChannelTerminal terminal, String systemTerminalNo) {
        requireNumber(terminal);
        return resolve(vbillChannelClient.terminalSync(buildReq(terminal, systemTerminalNo)), terminal.getOutTerminalNo());
    }

    private void requireNumber(DeviceChannelTerminal terminal) {
        if (StrUtil.isBlank(terminal.getOutTerminalNo())) {
            // 需先核实通道侧设备号
            throw new BizInfoException("terminal.invalid");
        }
    }

    private TerminalOperateResult resolve(DaxResult<VbillTerminalOperateResp> result, String expected) {
        if (result == null || result.getCode() != 0 || result.getData() == null) {
            return TerminalOperateResult.pending(expected);
        }
        var response = result.getData();
        if (!response.isSuccess()) {
            return TerminalOperateResult.fail(response.getErrorMsg());
        }
        String id = response.getDeviceNo();
        if (StrUtil.isBlank(id) || id.length() > 64 || (expected != null && !expected.equals(id))
                || !("submit".equals(response.getStatus()) || "logged".equals(response.getStatus())
                || "error".equals(response.getStatus()))) {
            return TerminalOperateResult.pending(expected);
        }
        return TerminalOperateResult.success(response.getStatus(), id);
    }

    /// 组装转发请求: 随行付运维凭证(已含 orgId 与 mno) + 通道终端号 + 扩展参数
    private VbillTerminalOperateReq buildReq(DeviceChannelTerminal terminal, String systemTerminalNo) {
        var credential = assembler.buildConfig(terminal.getMchNo(), terminal.getChannelMchNo(), null);
        if (!"common".equals(terminal.getType()) || StrUtil.isBlank(credential.getMno())) {
            // 仅支持标准上报，须配置完整的通道身份。
            throw new BizInfoException("terminal.invalid");
        }
        Map<String, Object> extraMap = this.parseExtra(terminal.getExtra());
        String serialNo = StrUtil.blankToDefault(MapUtil.getStr(extraMap, "serialNo"), systemTerminalNo);
        return new VbillTerminalOperateReq()
                .setCredential(credential)
                .setOutTerminalNo(terminal.getOutTerminalNo())
                .setStoreId(MapUtil.getStr(extraMap, "storeId"))
                .setDevicesName(MapUtil.getStr(extraMap, "devicesName"))
                .setBelongTo(MapUtil.getStr(extraMap, "belongTo"))
                .setModelNo(MapUtil.getStr(extraMap, "modelNo"))
                .setSerialNo(serialNo);
    }

    /// extra JSON 转参数 Map(空安全)
    @SuppressWarnings("unchecked")
    private Map<String, Object> parseExtra(String extra) {
        if (StrUtil.isBlank(extra)) {
            return Map.of();
        }
        return JacksonUtil.toBean(extra, Map.class);
    }
}
