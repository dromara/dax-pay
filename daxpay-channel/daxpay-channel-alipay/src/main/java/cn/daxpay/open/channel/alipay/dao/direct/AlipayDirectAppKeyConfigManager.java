package cn.daxpay.open.channel.alipay.dao.direct;

import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectAppKeyConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/// # 支付宝直连商户应用密钥配置
///
/// 直连商户应用密钥配置数据访问管理器，提供按应用ID查询和删除密钥配置的方法。
///
@Slf4j
@Service
@RequiredArgsConstructor
public class AlipayDirectAppKeyConfigManager extends BaseManager<AlipayDirectAppKeyConfigMapper, AlipayDirectAppKeyConfig> {

    /// 根据应用ID查询密钥配置
    public Optional<AlipayDirectAppKeyConfig> findByAlipayDirectAppId(Long alipayDirectAppId) {
        return lambdaQuery()
                .eq(AlipayDirectAppKeyConfig::getAlipayDirectAppId, alipayDirectAppId)
                .oneOpt();
    }

    /// 根据应用ID和沙箱标志查询(双环境并存)
    public Optional<AlipayDirectAppKeyConfig> findByAlipayDirectAppIdAndSandbox(Long alipayDirectAppId, boolean sandbox) {
        return lambdaQuery()
                .eq(AlipayDirectAppKeyConfig::getAlipayDirectAppId, alipayDirectAppId)
                .eq(AlipayDirectAppKeyConfig::getSandbox, sandbox)
                .oneOpt();
    }

    /// 根据应用ID集合和沙箱标志批量查询(双环境并存, 只读, 配置完整性检查用)
    public List<AlipayDirectAppKeyConfig> listByAppIdsAndSandbox(Collection<Long> appIds, boolean sandbox) {
        return lambdaQuery()
                .in(AlipayDirectAppKeyConfig::getAlipayDirectAppId, appIds)
                .eq(AlipayDirectAppKeyConfig::getSandbox, sandbox)
                .list();
    }

    /// 根据应用ID删除密钥配置
    public void deleteByAlipayDirectAppId(Long alipayDirectAppId) {
        lambdaUpdate()
                .eq(AlipayDirectAppKeyConfig::getAlipayDirectAppId, alipayDirectAppId)
                .remove();
    }

    /// 删除前脱敏: 清空密钥/证书字段(逻辑删前置动作, 防库内残留)
    public void sanitizeByChannelMchNo(String channelMchNo) {
        lambdaUpdate()
                .set(AlipayDirectAppKeyConfig::getAlipayPublicKey, null)
                .set(AlipayDirectAppKeyConfig::getPrivateKey, null)
                .set(AlipayDirectAppKeyConfig::getAppCert, null)
                .set(AlipayDirectAppKeyConfig::getAlipayCert, null)
                .set(AlipayDirectAppKeyConfig::getAlipayRootCert, null)
                .set(AlipayDirectAppKeyConfig::getSecretKey, null)
                .eq(AlipayDirectAppKeyConfig::getChannelMchNo, channelMchNo)
                .update();
    }
}
