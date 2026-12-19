package cn.daxpay.open.payment.wx.dao.channel;

import cn.daxpay.open.payment.wx.entity.channel.WxChannelAppCapability;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/// # 通道商户微信应用能力绑定 Manager
///
@Slf4j
@Repository
@RequiredArgsConstructor
public class WxChannelAppCapabilityManager extends BaseManager<WxChannelAppCapabilityMapper, WxChannelAppCapability> {

    /// 根据通道商户号查询全部关联(按创建时间升序)
    public List<WxChannelAppCapability> listByChannelMchNo(String channelMchNo) {
        return lambdaQuery()
                .eq(WxChannelAppCapability::getChannelMchNo, channelMchNo)
                .orderByAsc(WxChannelAppCapability::getCreateTime)
                .orderByAsc(WxChannelAppCapability::getId)
                .list();
    }

    /// 按通道商户号和支付能力查询商户应用绑定
    public Optional<WxChannelAppCapability> findByChannelMchNoAndCapability(
            String channelMchNo, String capability) {
        return lambdaQuery()
                .eq(WxChannelAppCapability::getChannelMchNo, channelMchNo)
                .eq(WxChannelAppCapability::getCapability, capability)
                .oneOpt();
    }

    /// 根据通道商户号删除全部关联(批量保存时先清后插)
    public void deleteByChannelMchNo(String channelMchNo) {
        lambdaUpdate()
                .eq(WxChannelAppCapability::getChannelMchNo, channelMchNo)
                .remove();
    }

    /// 是否存在指向该主数据的通道绑定
    public boolean existsByRefId(Long wxAppRefId) {
        return lambdaQuery()
                .eq(WxChannelAppCapability::getWxAppRefId, wxAppRefId)
                .exists();
    }
}
