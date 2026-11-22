package cn.daxpay.open.payment.unipay.client.service;

import cn.daxpay.open.payment.merchant.dao.info.MerchantInfoManager;
import cn.daxpay.open.payment.merchant.dao.store.MchStoreInfoManager;
import cn.daxpay.open.payment.merchant.entity.store.MchStoreInfo;
import cn.daxpay.open.payment.unipay.client.result.ConsumerStoreResult;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.enums.merchant.StoreStatusEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/// # 消费端门店查询
///
/// 面向小程序「门店详情」的公开查询, 无登录态、无商户上下文:
/// - 详情: 按门店号查询, 只返回启用门店
/// - 「常去的店」由消费订单聚合(见 [ConsumerOrderService#visited]), 不走本服务
/// - 不承载买单入口: 门店与码牌一对多, 买单必须现场扫店内码牌(建单参数由码牌决定)
///
/// 注意: 不返回 mchNo/appId 等内部字段; 门店对外展示开关(consumer_visible)本期未建列,
/// 默认全部启用门店可见, 后续加列后在此补过滤。
@Slf4j
@Service
@RequiredArgsConstructor
public class ConsumerStoreService {

    private final MchStoreInfoManager mchStoreInfoManager;
    private final MerchantInfoManager merchantInfoManager;

    /// 门店详情(按门店号): 列表点击进入, 只返回启用门店
    public ConsumerStoreResult getByStoreNo(String storeNo) {
        MchStoreInfo store = mchStoreInfoManager.findByStoreNoNotTenant(storeNo)
                // 门店不存在
                .orElseThrow(() -> new DataNotExistException("error.payment.merchant.storeNotFound"));
        if (!StoreStatusEnum.ENABLE.getCode().equals(store.getStatus())) {
            // 门店已停用
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "error.payment.merchant.storeDisabled");
        }
        ConsumerStoreResult result = this.toResults(List.of(store)).getFirst();
        // 商户简称(详情页副标题展示; 简称空则回退商户全称, 不含 mchNo)
        merchantInfoManager.findByMchNoNotTenant(store.getMchNo())
                .ifPresent(merchant -> result.setMchShortName(
                        StrUtil.blankToDefault(merchant.getMchShortName(), merchant.getMchName())));
        return result;
    }

    /// 按门店号批量取门店(供订单聚合补店名), 仅返回存在记录
    public Map<String, ConsumerStoreResult> mapByStoreNos(Collection<String> storeNos) {
        Map<String, ConsumerStoreResult> map = new HashMap<>();
        if (CollUtil.isEmpty(storeNos)) {
            return map;
        }
        for (ConsumerStoreResult store : this.toResults(
                mchStoreInfoManager.findAllByStoreNosNotTenant(storeNos))) {
            map.put(store.getStoreNo(), store);
        }
        return map;
    }

    /// 门店实体 → 消费端结果
    private List<ConsumerStoreResult> toResults(List<MchStoreInfo> stores) {
        if (CollUtil.isEmpty(stores)) {
            return new ArrayList<>();
        }
        List<ConsumerStoreResult> results = new ArrayList<>(stores.size());
        for (MchStoreInfo store : stores) {
            results.add(new ConsumerStoreResult()
                    .setStoreNo(store.getStoreNo())
                    .setStoreName(store.getStoreName())
                    .setLogoUrl(store.getLogoUrl())
                    .setFacadeUrl(store.getFacadeUrl())
                    .setAddress(store.getAddress())
                    .setContactPhone(store.getContactPhone())
                    .setLongitude(store.getLongitude())
                    .setLatitude(store.getLatitude()));
        }
        return results;
    }
}
