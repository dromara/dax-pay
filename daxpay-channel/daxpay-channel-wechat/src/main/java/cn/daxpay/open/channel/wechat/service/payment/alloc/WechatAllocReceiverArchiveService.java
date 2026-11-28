package cn.daxpay.open.channel.wechat.service.payment.alloc;

import cn.daxpay.open.channel.wechat.dao.direct.WechatDirectAllocReceiverManager;
import cn.daxpay.open.channel.wechat.dao.isv.WechatIsvAllocReceiverManager;
import cn.daxpay.open.channel.wechat.entity.direct.WechatDirectAllocReceiver;
import cn.daxpay.open.channel.wechat.entity.isv.WechatIsvAllocReceiver;
import cn.daxpay.open.payment.trade.alloc.group.facade.AllocReceiverArchiveFacade;
import cn.daxpay.open.payment.trade.alloc.group.facade.AllocReceiverArchiveView;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/// # 微信分账接收方档案只读门面实现
///
/// [AllocReceiverArchiveFacade] 的 channel-wechat 实现: 聚合直连/服务商两张接收方档案表,
/// 供 payment-core 的分账组成员校验与列表绑定状态展示读取。
/// 通道商户号全局唯一, 直连与服务商各占一张表, 实际只命中其中一张, 合并返回可避免按产品再分派。
/// 只读: 不解绑、不改档案。
@Service
@RequiredArgsConstructor
public class WechatAllocReceiverArchiveService implements AllocReceiverArchiveFacade {

    private final WechatDirectAllocReceiverManager wechatDirectAllocReceiverManager;
    private final WechatIsvAllocReceiverManager wechatIsvAllocReceiverManager;

    /// 微信直连/服务商两产品共用本实现
    @Override
    public boolean supports(ProductEnum product) {
        return product == ProductEnum.WECHAT_PAY || product == ProductEnum.WECHAT_ISV;
    }

    /// 查询通道商户下全部接收方档案(直连 + 服务商两表合并)
    @Override
    public List<AllocReceiverArchiveView> listByChannelMchNo(String channelMchNo) {
        List<AllocReceiverArchiveView> views = new ArrayList<>();
        // 直连: 应用维度为 channelAppId
        wechatDirectAllocReceiverManager.lambdaQuery()
                .eq(WechatDirectAllocReceiver::getChannelMchNo, channelMchNo)
                .list()
                .forEach(entity -> views.add(new AllocReceiverArchiveView()
                        .setId(entity.getId())
                        .setReceiverType(entity.getReceiverType())
                        .setReceiverAccount(entity.getReceiverAccount())
                        .setReceiverName(entity.getReceiverName())
                        .setChannelAppId(entity.getChannelAppId())
                        .setStatus(entity.getStatus())));
        // 服务商: 应用维度为子商户应用 subAppId(个人子商户 openid 维度)
        wechatIsvAllocReceiverManager.lambdaQuery()
                .eq(WechatIsvAllocReceiver::getChannelMchNo, channelMchNo)
                .list()
                .forEach(entity -> views.add(new AllocReceiverArchiveView()
                        .setId(entity.getId())
                        .setReceiverType(entity.getReceiverType())
                        .setReceiverAccount(entity.getReceiverAccount())
                        .setReceiverName(entity.getReceiverName())
                        .setChannelAppId(entity.getSubAppId())
                        .setStatus(entity.getStatus())));
        return views;
    }
}
