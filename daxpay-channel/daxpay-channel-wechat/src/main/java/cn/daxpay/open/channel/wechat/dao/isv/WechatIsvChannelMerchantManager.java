package cn.daxpay.open.channel.wechat.dao.isv;

import cn.daxpay.open.channel.wechat.entity.isv.WechatIsvChannelMerchant;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import cn.daxpay.open.platform.core.annotation.IgnoreTenant;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/// # 微信服务商通道商户绑定
///
@Repository
public class WechatIsvChannelMerchantManager extends BaseManager<WechatIsvChannelMerchantMapper, WechatIsvChannelMerchant> {

    /// 校验同一商户下特约商户号不重复
    public boolean existsByMchNoAndSubMchId(String mchNo, String subMchId) {
        return lambdaQuery()
                .eq(WechatIsvChannelMerchant::getMchNo, mchNo)
                .eq(WechatIsvChannelMerchant::getSubMchId, subMchId)
                .exists();
    }

    /// 根据通道商户号查询（支付/回调, 已装载 mchNo, 租户内）
    ///
    /// channelMchNo 系统生成全局唯一; 非 admin 端由 TenantLine 拦截器自动追加 mch_no 过滤,
    /// admin 端拦截器关闭走全局。忽略租户查询用 [findByChannelMchNoNotTenant]。
    public Optional<WechatIsvChannelMerchant> findByChannelMchNo(String channelMchNo) {
        return lambdaQuery()
                .eq(WechatIsvChannelMerchant::getChannelMchNo, channelMchNo)
                .oneOpt();
    }

    /// 根据通道商户号查询（认证引导，忽略租户）
    @IgnoreTenant
    public Optional<WechatIsvChannelMerchant> findByChannelMchNoNotTenant(String channelMchNo) {
        return findByChannelMchNo(channelMchNo);
    }

    /// 根据特约商户号查询绑定(服务商级投诉回调路由, 忽略租户)
    ///
    /// 服务商投诉通知收全部子商户推送, 回调解密后只能拿到被诉商户号(sub_mchid),
    /// 需跨商户反查对应通道商户号, 故忽略租户隔离。
    @IgnoreTenant
    public Optional<WechatIsvChannelMerchant> findBySubMchIdNotTenant(String subMchId) {
        return lambdaQuery()
                .eq(WechatIsvChannelMerchant::getSubMchId, subMchId)
                .oneOpt();
    }

    /// 根据通道商户号集合批量查询绑定(只读, 配置完整性检查用)
    public List<WechatIsvChannelMerchant> listByChannelMchNos(Collection<String> channelMchNos) {
        return lambdaQuery()
                .in(WechatIsvChannelMerchant::getChannelMchNo, channelMchNos)
                .list();
    }
}
