package cn.daxpay.open.channel.sheng.dao;

import cn.daxpay.open.channel.sheng.entity.ShengIsvChannelMerchant;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/// # 盛付通服务商通道商户绑定
@Repository
public class ShengIsvChannelMerchantManager extends BaseManager<ShengIsvChannelMerchantMapper, ShengIsvChannelMerchant> {

    /// 根据通道商户号查询
    public Optional<ShengIsvChannelMerchant> findByChannelMchNo(String channelMchNo) {
        return lambdaQuery()
                .eq(ShengIsvChannelMerchant::getChannelMchNo, channelMchNo)
                .oneOpt();
    }

    /// 根据通道商户号集合批量查询(只读, 配置完整性检查用, 无懒建副作用)
    public List<ShengIsvChannelMerchant> listByChannelMchNos(Collection<String> channelMchNos) {
        return lambdaQuery()
                .in(ShengIsvChannelMerchant::getChannelMchNo, channelMchNos)
                .list();
    }
}
