package cn.daxpay.open.channel.alipay.service.payment.alloc;

import cn.daxpay.open.channel.alipay.dao.direct.AlipayDirectAllocReceiverManager;
import cn.daxpay.open.channel.alipay.dao.isv.AlipayIsvAllocReceiverManager;
import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectAllocReceiver;
import cn.daxpay.open.channel.alipay.entity.isv.AlipayIsvAllocReceiver;
import cn.daxpay.open.payment.trade.alloc.group.facade.AllocReceiverArchiveFacade;
import cn.daxpay.open.payment.trade.alloc.group.facade.AllocReceiverArchiveView;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/// # 支付宝分账接收方档案只读门面实现
///
/// [AllocReceiverArchiveFacade] 的 channel-alipay 实现: 聚合直连/服务商两张接收方档案表。
/// 支付宝接收方无应用维度, [AllocReceiverArchiveView#getChannelAppId] 恒为空(分账时不按应用过滤)。
/// 只读: 不解绑、不改档案。
@Service
@RequiredArgsConstructor
public class AlipayAllocReceiverArchiveService implements AllocReceiverArchiveFacade {

    private final AlipayDirectAllocReceiverManager alipayDirectAllocReceiverManager;
    private final AlipayIsvAllocReceiverManager alipayIsvAllocReceiverManager;

    /// 支付宝直连/服务商两产品共用本实现
    @Override
    public boolean supports(ProductEnum product) {
        return product == ProductEnum.ALIPAY || product == ProductEnum.ALIPAY_ISV;
    }

    /// 查询通道商户下全部接收方档案(直连 + 服务商两表合并)
    @Override
    public List<AllocReceiverArchiveView> listByChannelMchNo(String channelMchNo) {
        List<AllocReceiverArchiveView> views = new ArrayList<>();
        alipayDirectAllocReceiverManager.lambdaQuery()
                .eq(AlipayDirectAllocReceiver::getChannelMchNo, channelMchNo)
                .list()
                .forEach(entity -> views.add(new AllocReceiverArchiveView()
                        .setId(entity.getId())
                        .setReceiverType(entity.getReceiverType())
                        .setReceiverAccount(entity.getReceiverAccount())
                        .setReceiverName(entity.getReceiverName())
                        .setStatus(entity.getStatus())));
        alipayIsvAllocReceiverManager.lambdaQuery()
                .eq(AlipayIsvAllocReceiver::getChannelMchNo, channelMchNo)
                .list()
                .forEach(entity -> views.add(new AllocReceiverArchiveView()
                        .setId(entity.getId())
                        .setReceiverType(entity.getReceiverType())
                        .setReceiverAccount(entity.getReceiverAccount())
                        .setReceiverName(entity.getReceiverName())
                        .setStatus(entity.getStatus())));
        return views;
    }
}
