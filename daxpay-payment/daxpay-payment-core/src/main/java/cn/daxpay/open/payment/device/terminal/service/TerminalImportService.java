package cn.daxpay.open.payment.device.terminal.service;

import cn.daxpay.open.payment.device.terminal.bo.TerminalPullQuery;
import cn.daxpay.open.payment.device.terminal.bo.TerminalSnapshot;
import cn.daxpay.open.payment.device.terminal.dao.ChannelTerminalManager;
import cn.daxpay.open.payment.device.terminal.entity.DeviceChannelTerminal;
import cn.daxpay.open.payment.device.terminal.param.ChannelTerminalSaveParam;
import cn.daxpay.open.payment.device.terminal.param.TerminalImportParam;
import cn.daxpay.open.payment.device.terminal.result.TerminalImportResult;
import cn.daxpay.open.payment.device.terminal.strategy.AbsChannelTerminalStrategy;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.payment.strategy.PaymentStrategyFactory;
import cn.daxpay.open.platform.common.json.util.JacksonUtil;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

/// # 存量终端只读拉取与单条确认
///
/// 确认时按当前商户凭证和所选外部号重新查询。名称、类型及设备信息取自复查结果，不采信前端快照。
@Service
@RequiredArgsConstructor
public class TerminalImportService {

    private final ChannelMerchantManager merchantManager;
    private final ChannelTerminalManager terminalManager;
    private final ChannelTerminalManageSupport manageSupport;

    public List<TerminalImportResult> preview(TerminalImportParam param, String mchNo) {
        var merchant = requireMerchant(param.getChannelMchNo(), mchNo);
        var rows = query(merchant, param, null);
        var existing = terminalManager.listReported(merchant.getMchNo(), merchant.getChannelMchNo()).stream()
                .map(DeviceChannelTerminal::getOutTerminalNo).collect(Collectors.toSet());
        return rows.stream().map(row -> new TerminalImportResult(row.outTerminalNo(), row.sn(), row.name(),
                row.type(), row.feeType(), row.deviceType(), row.model(), row.status(),
                existing.contains(row.outTerminalNo()), version(merchant, row))).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void confirm(TerminalImportParam param, String mchNo) {
        if (!StrUtil.isAllNotBlank(param.getSystemTerminalNo(), param.getOutTerminalNo(), param.getImportVersion())) {
            // 导入条件不完整
            throw new BizInfoException("terminal.invalid");
        }
        var merchant = requireMerchant(param.getChannelMchNo(), mchNo);
        var rows = query(merchant, param, param.getOutTerminalNo());
        if (rows.size() != 1 || !"bound".equals(rows.getFirst().status())
                || !param.getOutTerminalNo().equals(rows.getFirst().outTerminalNo())
                || !version(merchant, rows.getFirst()).equals(param.getImportVersion())) {
            // 回执已变化或未确认绑定，请重新查询
            throw new BizInfoException("terminal.invalid");
        }
        var row = rows.getFirst();
        var extra = new HashMap<String, String>();
        if (ProductEnum.HKRT_PAY.getCode().equals(merchant.getProduct())) {
            // 海科查询及后续解绑按原设备 SN，不得改用新选的系统终端号。
            extra.put("sn", row.sn());
        }
        if (row.feeType() != null) {
            extra.put("fee_type", row.feeType());
            if (StrUtil.isNotBlank(row.sn())) {
                extra.put("serial_num", row.sn());
            }
            if (StrUtil.isNotBlank(row.deviceType())) {
                extra.put("device_type", row.deviceType());
            }
            if (StrUtil.isNotBlank(row.model())) {
                extra.put("device_machines_no", row.model());
            }
        }
        var save = new ChannelTerminalSaveParam().setChannelMchNo(merchant.getChannelMchNo())
                .setSystemTerminalNo(param.getSystemTerminalNo()).setType(row.type())
                .setName(StrUtil.sub(StrUtil.blankToDefault(row.name(), row.outTerminalNo()), 0, 100))
                .setExtra(extra.isEmpty() ? null : JacksonUtil.toJson(extra));
        manageSupport.addImported(save, merchant, row.outTerminalNo());
    }

    private ChannelMerchant requireMerchant(String channelMchNo, String mchNo) {
        var merchant = merchantManager.findByChannelMchNo(channelMchNo);
        return merchant.filter(value -> mchNo == null || mchNo.equals(value.getMchNo()))
                // 通道商户不存在或无权访问
                .orElseThrow(() -> new DataNotExistException("error.payment.channel.channelMerchantNotExist"));
    }

    private List<TerminalSnapshot> query(ChannelMerchant merchant, TerminalImportParam param, String outTerminalNo) {
        var strategy = PaymentStrategyFactory.findOptionallyByProduct(merchant.getProduct(), AbsChannelTerminalStrategy.class)
                .filter(AbsChannelTerminalStrategy::supportsImport)
                .orElseThrow(() -> new BizInfoException("error.device.terminal.syncUnsupported"));
        return strategy.pull(merchant.getMchNo(), merchant.getChannelMchNo(),
                new TerminalPullQuery(param.getSn(), param.getType(), param.getFeeType(), outTerminalNo));
    }

    /// 绑定本地商户、通道商户及原始上游快照，防止确认时换号或跨商户套用。
    private String version(ChannelMerchant merchant, TerminalSnapshot row) {
        return DigestUtil.sha256Hex(JacksonUtil.toJson(List.of(merchant.getMchNo(), merchant.getChannelMchNo(),
                merchant.getProduct(), row)));
    }
}
