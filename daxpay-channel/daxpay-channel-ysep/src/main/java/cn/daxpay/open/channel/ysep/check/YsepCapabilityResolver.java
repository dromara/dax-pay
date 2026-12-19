package cn.daxpay.open.channel.ysep.check;

import cn.daxpay.open.channel.ysep.strategy.product.YsepPayProductStrategy;
import cn.daxpay.open.channel.ysep.strategy.product.YseqtPayProductStrategy;
import cn.daxpay.open.payment.auth.core.AppScopeEnum;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantRef;
import cn.daxpay.open.payment.strategy.product.AbsProductStrategy;
import cn.daxpay.open.payment.wx.dao.channel.WxChannelAppCapabilityManager;
import cn.daxpay.open.payment.wx.dao.merchant.WxMchAppManager;
import cn.daxpay.open.payment.wx.entity.channel.WxChannelAppCapability;
import cn.daxpay.open.payment.wx.entity.merchant.WxMchApp;
import cn.daxpay.open.payment.wx.enums.WxAppTypeEnum;
import cn.daxpay.open.payment.wx.service.platform.WxPlatformAppCapabilityService;
import cn.daxpay.open.platform.core.enums.pay.channel.PayCapabilityEnum;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/// 银盛按产品加载默认应用，按通道商户批量校验已绑定应用。
@Component
@RequiredArgsConstructor
public class YsepCapabilityResolver {

    private final WxChannelAppCapabilityManager capabilityManager;
    private final WxMchAppManager appManager;
    private final WxPlatformAppCapabilityService platformCapabilities;
    private final YsepPayProductStrategy standard;
    private final YseqtPayProductStrategy eqt;

    public Map<Long, List<String>> resolve(List<ChannelMerchantRef> refs) {
        var caps = capabilityManager.lambdaQuery()
                .in(WxChannelAppCapability::getChannelMchNo, refs.stream().map(ChannelMerchantRef::getChannelMchNo).toList())
                .eq(WxChannelAppCapability::getAppScope, AppScopeEnum.MERCHANT.getCode()).list();
        var ids = caps.stream().map(WxChannelAppCapability::getWxAppRefId).filter(Objects::nonNull).distinct().toList();
        Map<Long, WxMchApp> apps = ids.isEmpty() ? Map.of() : appManager.lambdaQuery()
                .select(WxMchApp::getId, WxMchApp::getMchNo, WxMchApp::getWxAppId, WxMchApp::getAppType)
                .in(WxMchApp::getId, ids).list().stream().collect(Collectors.toMap(WxMchApp::getId, Function.identity()));
        var bindings = caps.stream().collect(Collectors.groupingBy(WxChannelAppCapability::getChannelMchNo));
        Map<String, Set<String>> defaults = new HashMap<>();
        Map<Long, List<String>> result = new HashMap<>();
        for (var ref : refs) {
            var fallback = defaults.computeIfAbsent(ref.getProduct(), product -> platformCapabilities.listByProduct(product)
                    .stream().filter(row -> StrUtil.isAllNotBlank(row.getWxAppId(), row.getAppType())
                            && WxAppTypeEnum.isCompatible(row.getAppType(), row.getCapability()))
                    .map(row -> row.getCapability()).collect(Collectors.toSet()));
            var strategy = standard.getProduct().getCode().equals(ref.getProduct()) ? standard : eqt;
            result.put(ref.getId(), available(strategy, ref, fallback, bindings.getOrDefault(ref.getChannelMchNo(), List.of()), apps));
        }
        return result;
    }

    public static List<String> available(AbsProductStrategy strategy, ChannelMerchantRef ref, Set<String> defaults,
                                         List<WxChannelAppCapability> bindings, Map<Long, WxMchApp> apps) {
        var usable = new HashSet<>(defaults);
        for (var binding : bindings) {
            // 与下单解析一致，显式绑定失效时不能用产品默认应用掩盖。
            usable.remove(binding.getCapability());
            var app = binding.getWxAppRefId() == null ? null : apps.get(binding.getWxAppRefId());
            if (app != null && Objects.equals(ref.getMchNo(), binding.getMchNo()) && Objects.equals(ref.getMchNo(), app.getMchNo())
                    && StrUtil.isAllNotBlank(app.getWxAppId(), app.getAppType())
                    && WxAppTypeEnum.isCompatible(app.getAppType(), binding.getCapability())) {
                usable.add(binding.getCapability());
            }
        }
        var required = strategy.wxAppRequiredCapabilities();
        return strategy.methodCapabilityMapping().values().stream().flatMap(List::stream)
                .filter(cap -> !required.contains(cap) || usable.contains(cap.getCode()))
                .map(PayCapabilityEnum::getCode).distinct().toList();
    }
}
