package cn.daxpay.open.channel.leshua.strategy.terminal;

import cn.daxpay.open.channel.leshua.client.LeshuaChannelClient;
import cn.daxpay.open.channel.leshua.client.req.LeshuaTerminalOperateReq;
import cn.daxpay.open.channel.leshua.client.resp.LeshuaTerminalOperateResp;
import cn.daxpay.open.channel.leshua.service.isv.LeshuaIsvConfigAssembler;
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

/// # 乐刷终端报备策略
///
/// 编排壳: 组装乐刷服务商与子商户凭证及扩展参数后，经 [LeshuaChannelClient] 转发子应用执行
/// 终端报备、注销与状态同步，成功回传的 `deviceNo` 回填为通道侧终端号(`outTerminalNo`)。
@Slf4j
@Service
@RequiredArgsConstructor
public class LeshuaTerminalStrategy extends AbsChannelTerminalStrategy {

    private final LeshuaChannelClient leshuaChannelClient;
    private final LeshuaIsvConfigAssembler assembler;

    @Override
    public ProductEnum getProduct() {
        return ProductEnum.LESHUA_PAY;
    }

    /// 乐刷终端报备扩展参数(运营端结构化表单展示, 存储于通道终端 extra JSON)
    @Override
    public List<TerminalExtraField> getExtraFields() {
        return List.of(
                TerminalExtraField.input("newTerminalType", I18nUtil.get("terminal.newTerminalType"), "newTerminalType"),
                TerminalExtraField.input("serialNum", I18nUtil.get("terminal.serialNum"), "serialNum"),
                TerminalExtraField.input("industryName", I18nUtil.get("terminal.industryName"), "industryName"));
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
        return resolve(leshuaChannelClient.terminalRegister(buildReq(terminal, systemTerminalNo)), null);
    }

    @Override
    public TerminalOperateResult cancel(DeviceChannelTerminal terminal, String systemTerminalNo) {
        requireNumber(terminal);
        return resolve(leshuaChannelClient.terminalCancel(buildReq(terminal, systemTerminalNo)), terminal.getOutTerminalNo());
    }

    @Override
    public TerminalOperateResult sync(DeviceChannelTerminal terminal, String systemTerminalNo) {
        return resolve(leshuaChannelClient.terminalSync(buildReq(terminal, systemTerminalNo)), terminal.getOutTerminalNo());
    }

    private void requireNumber(DeviceChannelTerminal terminal) {
        if (StrUtil.isBlank(terminal.getOutTerminalNo())) {
            // 需先核实通道侧设备号
            throw new BizInfoException("terminal.invalid");
        }
    }

    private TerminalOperateResult resolve(DaxResult<LeshuaTerminalOperateResp> result, String expected) {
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

    /// 组装转发请求: 乐刷运维凭证(已含 lsIsvNo 与 lsMchNo) + 通道终端号 + 扩展参数
    private LeshuaTerminalOperateReq buildReq(DeviceChannelTerminal terminal, String systemTerminalNo) {
        var credential = assembler.buildConfig(terminal.getMchNo(), terminal.getChannelMchNo(), null);
        if (!"common".equals(terminal.getType()) || !StrUtil.isAllNotBlank(credential.getLsMchNo(), credential.getLsIsvNo())) {
            // 仅支持标准上报，须配置完整的通道身份。
            throw new BizInfoException("terminal.invalid");
        }
        Map<String, Object> extraMap = this.parseExtra(terminal.getExtra());
        String serialNum = StrUtil.blankToDefault(MapUtil.getStr(extraMap, "serialNum"), systemTerminalNo);
        return new LeshuaTerminalOperateReq()
                .setCredential(credential)
                .setOutTerminalNo(terminal.getOutTerminalNo())
                .setNewTerminalType(MapUtil.getStr(extraMap, "newTerminalType"))
                .setSerialNum(serialNum)
                .setIndustryName(MapUtil.getStr(extraMap, "industryName"));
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
