package cn.daxpay.open.payment.masterdata.service.provider;

import cn.daxpay.open.payment.masterdata.dao.method.PayMethodManager;
import cn.daxpay.open.payment.masterdata.dao.provider.PayProviderManager;
import cn.daxpay.open.payment.masterdata.dao.provider.PayProviderMethodManager;
import cn.daxpay.open.payment.masterdata.entity.method.PayMethod;
import cn.daxpay.open.payment.masterdata.entity.provider.PayProvider;
import cn.daxpay.open.payment.masterdata.entity.provider.PayProviderMethod;
import cn.daxpay.open.payment.masterdata.result.provider.PayProviderMethodResult;
import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.daxpay.open.platform.core.enums.pay.channel.PayMethodEnum;
import cn.daxpay.open.platform.core.enums.pay.channel.PayProviderEnum;
import cn.daxpay.open.platform.core.model.PayProviderMethodEntry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/// # 支付渠道与支付方式的配置与查询
///
/// 读取 `pay_md_provider`、`pay_md_method`、`pay_md_provider_method`，供下单校验和管理端「支付渠道」页面使用。
/// 内调约定：`providerCode` / `methodCode` 均为已解析的合法编码，不在本类重复判空。
@Service
@RequiredArgsConstructor
public class PayProviderMethodService {

    private final PayMethodManager payMethodManager;
    private final PayProviderManager payProviderManager;
    private final PayProviderMethodManager payProviderMethodManager;

    /// 预加载全部支付渠道、支付方式及二者关联
    public DirectoryLoadContext loadDirectoryContext() {
        Map<String, PayProvider> providerMap = payProviderManager.mapByCode();
        Map<String, PayMethod> methodMap = payMethodManager.mapByCode();
        Map<String, PayProviderMethod> relationMap = payProviderMethodManager.mapByPairKey();
        Map<String, List<PayProviderMethod>> realsByProvider = payProviderMethodManager.listAllOrdered().stream()
                .collect(Collectors.groupingBy(PayProviderMethod::getProvider));
        Map<String, List<MergedRelationRow>> relationsByProvider = new HashMap<>();
        for (Map.Entry<String, List<PayProviderMethod>> entry : realsByProvider.entrySet()) {
            relationsByProvider.put(entry.getKey(), mergeRelations(entry.getValue(), methodMap));
        }
        return new DirectoryLoadContext(providerMap, methodMap, relationMap, relationsByProvider);
    }

    /// 从预加载数据中取目录中的「渠道 + 支付方式」
    public List<PayProviderMethodEntry> listDirectoryEntriesFromContext(DirectoryLoadContext context) {
        List<PayProviderMethodEntry> entries = new ArrayList<>();
        for (PayProviderEnum providerEnum : PayProviderEnum.values()) {
            PayProvider dbProvider = context.providerMap().get(providerEnum.getCode());
            if (Objects.nonNull(dbProvider) && !dbProvider.isEnabled()) {
                continue;
            }
            for (MergedRelationRow row : context.relationsByProvider()
                    .getOrDefault(providerEnum.getCode(), List.of())) {
                entries.add(new PayProviderMethodEntry(providerEnum, row.methodEnum()));
            }
        }
        return entries;
    }

    /// 返回目录中全部「渠道 + 支付方式」
    public List<PayProviderMethodEntry> listDirectoryEntries() {
        DirectoryLoadContext context = loadDirectoryContext();
        return listDirectoryEntriesFromContext(context);
    }

    /// 判断该支付渠道下是否存在该支付方式（目录有效组合）
    public boolean contains(String providerCode, String methodCode) {
        if (Objects.isNull(PayProviderEnum.findByCode(providerCode))) {
            return false;
        }
        if (payMethodManager.findByCode(methodCode).isEmpty()) {
            return false;
        }
        return payProviderMethodManager.mapByPairKey()
                .containsKey(PayProviderMethodManager.pairKey(providerCode, methodCode));
    }

    /// 某支付渠道目录中的支付方式列表
    public List<PayMethodEnum> listMethodsForProvider(PayProviderEnum provider) {
        return listMergedRelationsForProvider(provider.getCode()).stream()
                .map(MergedRelationRow::methodEnum)
                .toList();
    }

    /// 平铺返回目录中的渠道与支付方式（不按渠道分组，不含支持的产品）
    public List<PayProviderMethodResult> listDirectoryFlat() {
        DirectoryLoadContext context = loadDirectoryContext();
        return listDirectoryEntriesFromContext(context).stream()
                .map(entry -> toFlatMethod(entry, context))
                .toList();
    }

    /// 支付调试台专用: 渠道目录前追加平台虚拟方式(付款码自动识别)
    ///
    /// 虚拟方式无渠道归属, 不进主数据目录(`pay_md_*`), 故路由场景配置/APP 路由页不可见;
    /// 仅调试台需要让运营/商户选择该方式下单, 因此在返回结果头部追加一条, provider 置空。
    public List<PayProviderMethodResult> listDirectoryFlatForDevelop() {
        List<PayProviderMethodResult> results = new ArrayList<>(this.listDirectoryFlat());
        results.add(0, new PayProviderMethodResult()
                .setProvider(null)
                .setMethod(PayMethodEnum.AUTO_BARCODE.getCode())
                .setMethodLabel(I18nUtil.getEnumName(PayMethodEnum.AUTO_BARCODE))
                .setDescription(I18nUtil.get("pay.develop.autoBarcodeDescription")));
        return results;
    }

    /// 管理端：某支付渠道下的全部支付方式
    public List<MergedRelationRow> listMergedRelationsForProvider(String providerCode) {
        return mergeRelations(payProviderMethodManager.listByProvider(providerCode), payMethodManager.mapByCode());
    }

    /// 转为平铺展示用的渠道+方式结果
    private PayProviderMethodResult toFlatMethod(PayProviderMethodEntry entry, DirectoryLoadContext context) {
        String pairKey = PayProviderMethodManager.pairKey(entry.getProviderCode(), entry.getMethodCode());
        PayProviderMethod relation = context.relationMap().get(pairKey);
        return new PayProviderMethodResult()
                .setProvider(entry.getProviderCode())
                .setMethod(entry.getMethodCode())
                .setMethodLabel(I18nUtil.getEnumName(entry.getMethod()))
                .setDescription(Objects.nonNull(relation) ? relation.getDescription() : null);
    }

    /// 合并关联表与支付方式主数据
    private List<MergedRelationRow> mergeRelations(List<PayProviderMethod> relations, Map<String, PayMethod> methodMap) {
        List<MergedRelationRow> rows = new ArrayList<>();
        int ordinal = 0;
        for (PayProviderMethod rel : relations) {
            PayMethod methodRow = methodMap.get(rel.getMethod());
            if (Objects.isNull(methodRow)) {
                continue;
            }
            PayMethodEnum methodEnum = resolveMethodEnum(rel.getMethod());
            if (Objects.isNull(methodEnum)) {
                continue;
            }
            int sortNo = Objects.nonNull(rel.getSortNo()) ? rel.getSortNo() : ordinal;
            rows.add(new MergedRelationRow(methodEnum, sortNo, rel.getDescription()));
            ordinal++;
        }
        rows.sort(Comparator.comparingInt(MergedRelationRow::sortNo));
        return rows;
    }

    /// 按编码解析支付方式枚举
    private PayMethodEnum resolveMethodEnum(String methodCode) {
        return Arrays.stream(PayMethodEnum.values())
                .filter(e -> Objects.equals(e.getCode(), methodCode))
                .findFirst()
                .orElse(null);
    }

    /// 预加载的渠道、方式、关联数据
    public record DirectoryLoadContext(
            Map<String, PayProvider> providerMap,
            Map<String, PayMethod> methodMap,
            Map<String, PayProviderMethod> relationMap,
            Map<String, List<MergedRelationRow>> relationsByProvider) {
    }

    /// 一条「渠道 + 支付方式」合并后的展示行
    public record MergedRelationRow(
            PayMethodEnum methodEnum,
            int sortNo,
            String description) {
    }
}