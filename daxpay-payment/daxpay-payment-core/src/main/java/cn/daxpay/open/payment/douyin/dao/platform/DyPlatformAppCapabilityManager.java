package cn.daxpay.open.payment.douyin.dao.platform;

import cn.daxpay.open.payment.douyin.entity.platform.DyPlatformAppCapability;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/// # 平台抖音应用默认能力绑定 Manager
///
@Repository
@RequiredArgsConstructor
public class DyPlatformAppCapabilityManager extends BaseManager<DyPlatformAppCapabilityMapper, DyPlatformAppCapability> {

    /// 根据平台应用ID删除关联
    public void deleteByDyPlatformAppId(Long dyPlatformAppId) {
        lambdaUpdate()
                .eq(DyPlatformAppCapability::getDyPlatformAppId, dyPlatformAppId)
                .remove();
    }

    /// 是否存在指向该平台应用的能力绑定
    public boolean existsByDyPlatformAppId(Long dyPlatformAppId) {
        return lambdaQuery()
                .eq(DyPlatformAppCapability::getDyPlatformAppId, dyPlatformAppId)
                .exists();
    }
}
