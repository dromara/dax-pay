package cn.daxpay.open.plugin.ai.tool;

import cn.daxpay.open.payment.merchant.dao.appinfo.MchAppInfoManager;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.merchant.dao.info.MerchantInfoManager;
import cn.daxpay.open.payment.merchant.dao.store.MchStoreInfoManager;
import cn.daxpay.open.payment.merchant.entity.appinfo.MchAppInfo;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.payment.merchant.entity.info.MerchantInfo;
import cn.daxpay.open.payment.merchant.entity.store.MchStoreInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/// # 商户资料查询工具组
///
/// 商户/应用/门店/通道商户的只读点查工具, 只返回非敏感业务字段,
/// 不返回任何密钥/凭证类字段; 线程纪律见 [AiToolGroup]。
@Slf4j
@Component
@RequiredArgsConstructor
public class MerchantQueryTools implements AiToolGroup {

    /// 应用列表最大输出条数(超过时仅展示最新前 10 个并明示总数)
    private static final int APP_MAX_ROWS = 10;

    private final MerchantInfoManager merchantInfoManager;
    private final MchAppInfoManager mchAppInfoManager;
    private final MchStoreInfoManager mchStoreInfoManager;
    private final ChannelMerchantManager channelMerchantManager;

    /// 根据商户号查询商户概况
    @Tool(description = "根据商户号(mchNo)查询商户概况: 名称、简称、主体类型、状态。当用户提供商户号需要了解商户基本情况时调用")
    public String queryMerchant(
            @ToolParam(description = "商户号 mchNo") String mchNo,
            ToolContext toolContext) {
        return AiToolCallRecorder.wrap(toolContext, "queryMerchant", () ->
                merchantInfoManager.findByMchNoNotTenant(mchNo)
                        .map(MerchantQueryTools::formatMerchant)
                        .orElse("未找到商户号为 " + mchNo + " 的商户。"));
    }

    /// 根据应用号查询商户应用
    @Tool(description = "根据应用号(appId)查询商户应用: 应用名称、状态、是否默认应用、所属商户号。当用户提供应用号或交易里出现 appId 需要确认归属时调用")
    public String queryApp(
            @ToolParam(description = "应用号 appId") String appId,
            ToolContext toolContext) {
        return AiToolCallRecorder.wrap(toolContext, "queryApp", () ->
                mchAppInfoManager.findByAppIdNotTenant(appId)
                        .map(MerchantQueryTools::formatApp)
                        .orElse("未找到应用号为 " + appId + " 的应用。"));
    }

    /// 根据商户号查询该商户的全部应用列表
    @Tool(description = "根据商户号(mchNo)查询该商户的全部应用列表: 每个应用的应用号、应用名称、状态、是否默认应用。当用户问某商户有哪些应用/开通了几个应用时调用")
    public String queryAppsByMerchant(
            @ToolParam(description = "商户号 mchNo") String mchNo,
            ToolContext toolContext) {
        return AiToolCallRecorder.wrap(toolContext, "queryAppsByMerchant", () -> {
            List<MchAppInfo> apps = mchAppInfoManager.findAllByMchNoNotTenant(mchNo);
            if (apps.isEmpty()) {
                return "未找到商户号为 " + mchNo + " 的应用。";
            }
            StringBuilder builder = new StringBuilder("商户号 ").append(mchNo)
                    .append(" 共 ").append(apps.size()).append(" 个应用:\n");
            List<MchAppInfo> shown = apps.size() > APP_MAX_ROWS
                    ? apps.subList(0, APP_MAX_ROWS) : apps;
            if (shown.size() < apps.size()) {
                builder.append("(仅展示最新 ").append(shown.size()).append(" 个)\n");
            }
            for (MchAppInfo app : shown) {
                builder.append("- 应用号: ").append(ToolFormatSupport.text(app.getAppId()))
                        .append(", 应用名称: ").append(ToolFormatSupport.text(app.getAppName()))
                        .append(", 状态: ").append(ToolFormatSupport.text(app.getStatus()))
                        .append(", 是否默认应用: ").append(ToolFormatSupport.bool(app.isDefaultApp()))
                        .append("\n");
            }
            return builder.toString();
        });
    }

    /// 根据门店号查询门店
    @Tool(description = "根据门店号(storeNo)查询门店: 名称、状态、所属商户号、默认支付应用号。当用户提供门店号需要确认门店归属时调用")
    public String queryStore(
            @ToolParam(description = "门店号 storeNo") String storeNo,
            ToolContext toolContext) {
        return AiToolCallRecorder.wrap(toolContext, "queryStore", () ->
                mchStoreInfoManager.findByStoreNoNotTenant(storeNo)
                        .map(MerchantQueryTools::formatStore)
                        .orElse("未找到门店号为 " + storeNo + " 的门店。"));
    }

    /// 根据通道商户号查询通道商户
    @Tool(description = "根据通道商户号(channelMchNo)查询通道商户: 名称、所属支付产品、启用状态、是否沙箱、所属商户号。当交易里的通道商户号需要确认归属或商户开通情况时调用")
    public String queryChannelMerchant(
            @ToolParam(description = "通道商户号 channelMchNo") String channelMchNo,
            ToolContext toolContext) {
        return AiToolCallRecorder.wrap(toolContext, "queryChannelMerchant", () ->
                channelMerchantManager.findByChannelMchNoNotTenant(channelMchNo)
                        .map(MerchantQueryTools::formatChannelMerchant)
                        .orElse("未找到通道商户号为 " + channelMchNo + " 的通道商户。"));
    }

    /// 格式化商户摘要
    private static String formatMerchant(MerchantInfo merchant) {
        return """
                商户号: %s
                商户名称: %s
                商户简称: %s
                主体类型: %s
                状态: %s
                """.formatted(
                ToolFormatSupport.text(merchant.getMchNo()),
                ToolFormatSupport.text(merchant.getMchName()),
                ToolFormatSupport.text(merchant.getMchShortName()),
                ToolFormatSupport.text(merchant.getSubjectType()),
                ToolFormatSupport.text(merchant.getStatus()));
    }

    /// 格式化商户应用摘要
    private static String formatApp(MchAppInfo app) {
        return """
                应用号: %s
                应用名称: %s
                状态: %s
                是否默认应用: %s
                所属商户号: %s
                """.formatted(
                ToolFormatSupport.text(app.getAppId()),
                ToolFormatSupport.text(app.getAppName()),
                ToolFormatSupport.text(app.getStatus()),
                ToolFormatSupport.bool(app.isDefaultApp()),
                ToolFormatSupport.text(app.getMchNo()));
    }

    /// 格式化门店摘要
    private static String formatStore(MchStoreInfo store) {
        return """
                门店号: %s
                门店名称: %s
                状态: %s
                所属商户号: %s
                默认支付应用号: %s
                是否默认门店: %s
                """.formatted(
                ToolFormatSupport.text(store.getStoreNo()),
                ToolFormatSupport.text(store.getStoreName()),
                ToolFormatSupport.text(store.getStatus()),
                ToolFormatSupport.text(store.getMchNo()),
                ToolFormatSupport.text(store.getAppId()),
                ToolFormatSupport.bool(store.isDefaultStore()));
    }

    /// 格式化通道商户摘要(不含密钥)
    private static String formatChannelMerchant(ChannelMerchant channelMerchant) {
        return """
                通道商户号: %s
                通道商户名称: %s
                所属支付产品: %s
                是否启用: %s
                是否沙箱: %s
                所属商户号: %s
                """.formatted(
                ToolFormatSupport.text(channelMerchant.getChannelMchNo()),
                ToolFormatSupport.text(channelMerchant.getChannelMerchantName()),
                ToolFormatSupport.text(channelMerchant.getProduct()),
                ToolFormatSupport.bool(channelMerchant.getEnable()),
                ToolFormatSupport.bool(channelMerchant.isSandbox()),
                ToolFormatSupport.text(channelMerchant.getMchNo()));
    }
}
