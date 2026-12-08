package cn.daxpay.open.channel.alipay.dao.isv;

import cn.daxpay.open.channel.alipay.entity.isv.AlipayIsvChannelMerchant;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/// # 支付宝服务商通道商户绑定
///
@Repository
public class AlipayIsvChannelMerchantManager extends BaseManager<AlipayIsvChannelMerchantMapper, AlipayIsvChannelMerchant> {

    /// 校验同一服务商应用下是否已绑定该子商户
    public boolean existsByIsvAppIdAndAlipayUserId(Long isvAppId, String alipayUserId) {
        return lambdaQuery()
                .eq(AlipayIsvChannelMerchant::getIsvAppId, isvAppId)
                .eq(AlipayIsvChannelMerchant::getAlipayUserId, alipayUserId)
                .exists();
    }

    /// 根据平台商户号查询服务商通道商户绑定(单绑定场景, 按创建时间升序取第一条)
    public Optional<AlipayIsvChannelMerchant> findByMchNo(String mchNo) {
        return firstOpt(q -> q
                .eq(AlipayIsvChannelMerchant::getMchNo, mchNo)
                .orderByAsc(AlipayIsvChannelMerchant::getCreateTime)
                .orderByAsc(AlipayIsvChannelMerchant::getId));
    }

    /// 根据通道商户号查询服务商通道商户绑定(通道商户号全局唯一, 凭证精确定位用)
    public Optional<AlipayIsvChannelMerchant> findByChannelMchNo(String channelMchNo) {
        return lambdaQuery()
                .eq(AlipayIsvChannelMerchant::getChannelMchNo, channelMchNo)
                .oneOpt();
    }

    /// 根据通道商户号集合批量查询绑定(只读, 配置完整性检查用)
    public List<AlipayIsvChannelMerchant> listByChannelMchNos(Collection<String> channelMchNos) {
        return lambdaQuery()
                .in(AlipayIsvChannelMerchant::getChannelMchNo, channelMchNos)
                .list();
    }

    /// 删除前脱敏: 清空应用授权令牌(逻辑删前置动作, 防库内残留)
    public void sanitizeByChannelMchNo(String channelMchNo) {
        lambdaUpdate()
                .set(AlipayIsvChannelMerchant::getAppAuthToken, null)
                .eq(AlipayIsvChannelMerchant::getChannelMchNo, channelMchNo)
                .update();
    }
}
