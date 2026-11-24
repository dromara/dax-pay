package cn.daxpay.open.payment.merchant.service.dashboard;

import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantConfigCheckResult;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantConfigCheckService;
import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.device.qrcode.dao.DeviceQrCodeManager;
import cn.daxpay.open.payment.device.qrcode.entity.DeviceQrCode;
import cn.daxpay.open.payment.device.terminal.dao.TerminalDeviceManager;
import cn.daxpay.open.payment.douyin.dao.merchant.DyMchAppManager;
import cn.daxpay.open.payment.merchant.dao.appinfo.MchAppInfoManager;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.merchant.dao.info.MerchantUserManager;
import cn.daxpay.open.payment.merchant.dao.store.MchStoreInfoManager;
import cn.daxpay.open.payment.merchant.dao.wxverify.WxDomainVerifyManager;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.payment.merchant.result.dashboard.MchChannelMerchantUnconfiguredItem;
import cn.daxpay.open.payment.merchant.result.dashboard.MchDashboardMerchantCountResult;
import cn.daxpay.open.payment.strategy.device.MchDeviceCountSupport;
import cn.daxpay.open.payment.wx.dao.merchant.WxMchAppManager;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/// # 商户端功能导航计数
///
/// 供商户端 Web「功能导航」页分组卡片数字角标取数, 单次聚合页面需要的全部计数。
/// 计数口径移植自运营端商户工作台基础计数与设备计数, 逐项复用同一批 Manager:
/// - 商户号来源与 [MchDashboardDeviceService] 同款, 强制取会话上下文 [PaymentContext#getMchNo];
/// - 通道商户配置完整性复用 [ChannelMerchantConfigCheckService#batchCheck], 与通道商户列表页同源同口径。
///
/// 计数一律存量总数, 只过滤逻辑删除, 不按启用/状态过滤; 用户关系表行数即用户数(含停用账号)。
/// 配置不完整的通道商户只统计启用行; 未实现检查器的产品(结果为空)不计入。
@Service
@RequiredArgsConstructor
public class MchDashboardMerchantService {

    private final PaymentContext paymentContext;
    private final MerchantUserManager merchantUserManager;
    private final MchStoreInfoManager mchStoreInfoManager;
    private final MchAppInfoManager mchAppInfoManager;
    private final ChannelMerchantManager channelMerchantManager;
    private final ChannelMerchantConfigCheckService channelMerchantConfigCheckService;
    private final WxDomainVerifyManager wxDomainVerifyManager;
    private final WxMchAppManager wxMchAppManager;
    private final DyMchAppManager dyMchAppManager;
    private final DeviceQrCodeManager deviceQrCodeManager;
    private final TerminalDeviceManager terminalDeviceManager;
    private final ObjectProvider<MchDeviceCountSupport> mchDeviceCountSupportProvider;

    /// 解析并校验当前商户号
    private String requireMchNo() {
        String mchNo = paymentContext.getMchNo();
        if (Objects.isNull(mchNo) || mchNo.isBlank()) {
            // 商户: 数据错误未发现商户号
            throw new BizInfoException(CommonCode.FAIL_CODE, "error.payment.merchant.dataErrorNoMchNo");
        }
        return mchNo;
    }

    /// 功能导航全部计数(商户资料/支付与接入/收银与设备)
    public MchDashboardMerchantCountResult counts() {
        String mchNo = requireMchNo();
        MchDashboardMerchantCountResult result = new MchDashboardMerchantCountResult();

        // ===== 商户资料 =====
        // 商户用户数(用户-商户关联关系存量)
        result.setMerchantUserCount((int) merchantUserManager.countByMchNo(mchNo));
        // 名下门店数
        result.setStoreCount((int) mchStoreInfoManager.countByMchNo(mchNo));
        // 名下应用数
        result.setAppCount((int) mchAppInfoManager.countByMchNo(mchNo));
        // 名下通道商户数
        result.setChannelMerchantCount((int) channelMerchantManager.countByMchNo(mchNo));
        // 启用但配置不完整的通道商户统计(一次批量判定该商户全部通道商户, 与列表页同源同口径)
        this.fillChannelMerchantUnconfigured(result, mchNo);

        // ===== 支付与接入 =====
        // 名下域名校验文件数(平台级不计入)
        result.setWxVerifyCount((int) wxDomainVerifyManager.countByMchNo(mchNo));
        // 微信/抖音支付应用存量数(与 Web 端应用列表同源, 按商户号计数)
        result.setWxAppCount((int) wxMchAppManager.countByMchNo(mchNo));
        result.setDyAppCount((int) dyMchAppManager.countByMchNo(mchNo));

        // ===== 收银与设备 =====
        // 名下码牌张数(码牌实体在支付内核, 直接依赖无需 SPI)
        Long qrCodeCount = deviceQrCodeManager.countByField(DeviceQrCode::getMchNo, mchNo);
        result.setQrCodeCount(qrCodeCount == null ? 0 : qrCodeCount.intValue());
        // 商户终端数(逻辑终端台账存量)
        result.setTerminalCount((int) terminalDeviceManager.countByMchNo(mchNo));
        // 虚拟设备台数(设备域 SPI, 缺席时零值降级)
        MchDeviceCountSupport countSupport = mchDeviceCountSupportProvider.getIfAvailable();
        MchDeviceCountSupport.MchDeviceCount deviceCount = countSupport == null
                ? MchDeviceCountSupport.MchDeviceCount.empty()
                : countSupport.countByMchNo(mchNo);
        result.setVirtualDeviceCount((int) deviceCount.virtualDeviceCount());
        return result;
    }

    /// 统计启用且配置不完整的通道商户(数量 + tooltip 摘要列表)
    ///
    /// 只统计启用行(停用行不影响当前可用性); 未实现检查器的产品(configured=null)不计入。
    private void fillChannelMerchantUnconfigured(MchDashboardMerchantCountResult result, String mchNo) {
        List<ChannelMerchant> merchants = channelMerchantManager.findAllByMchNo(mchNo).stream()
                .filter(m -> Boolean.TRUE.equals(m.getEnable()))
                .toList();
        if (merchants.isEmpty()) {
            result.setChannelMerchantUnconfiguredCount(0);
            result.setChannelMerchantUnconfiguredList(List.of());
            return;
        }
        Map<Long, ChannelMerchantConfigCheckResult> checkMap = channelMerchantConfigCheckService.batchCheck(merchants);
        List<MchChannelMerchantUnconfiguredItem> unconfiguredList = merchants.stream()
                .filter(m -> {
                    ChannelMerchantConfigCheckResult checkResult = checkMap.get(m.getId());
                    return Objects.nonNull(checkResult) && !checkResult.isConfigured();
                })
                .map(m -> new MchChannelMerchantUnconfiguredItem()
                        .setProduct(m.getProduct())
                        .setChannelMchNo(m.getChannelMchNo())
                        .setChannelMerchantName(m.getChannelMerchantName()))
                .toList();
        result.setChannelMerchantUnconfiguredCount(unconfiguredList.size());
        result.setChannelMerchantUnconfiguredList(unconfiguredList);
    }
}
