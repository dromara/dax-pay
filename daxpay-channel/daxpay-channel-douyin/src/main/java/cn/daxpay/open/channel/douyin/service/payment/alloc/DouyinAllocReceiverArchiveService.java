package cn.daxpay.open.channel.douyin.service.payment.alloc;

import cn.daxpay.open.channel.douyin.dao.direct.DouyinDirectAllocReceiverManager;
import cn.daxpay.open.channel.douyin.entity.direct.DouyinDirectAllocReceiver;
import cn.daxpay.open.payment.trade.alloc.group.facade.AllocReceiverArchiveFacade;
import cn.daxpay.open.payment.trade.alloc.group.facade.AllocReceiverArchiveView;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/// # 抖音分账接收方档案只读门面实现
///
/// [AllocReceiverArchiveFacade] 的 channel-douyin 实现: 抖音仅直连一套接收方档案表,
/// 个人类型带商户档抖音应用 channelAppId 维度。
/// 只读: 不解绑、不改档案。
@Service
@RequiredArgsConstructor
public class DouyinAllocReceiverArchiveService implements AllocReceiverArchiveFacade {

    private final DouyinDirectAllocReceiverManager douyinDirectAllocReceiverManager;

    @Override
    public boolean supports(ProductEnum product) {
        return product == ProductEnum.DOUYIN_PAY;
    }

    /// 查询通道商户下全部接收方档案(仅直连一张表)
    @Override
    public List<AllocReceiverArchiveView> listByChannelMchNo(String channelMchNo) {
        List<AllocReceiverArchiveView> views = new ArrayList<>();
        douyinDirectAllocReceiverManager.lambdaQuery()
                .eq(DouyinDirectAllocReceiver::getChannelMchNo, channelMchNo)
                .list()
                .forEach(entity -> views.add(new AllocReceiverArchiveView()
                        .setId(entity.getId())
                        .setReceiverType(entity.getReceiverType())
                        .setReceiverAccount(entity.getReceiverAccount())
                        .setReceiverName(entity.getReceiverName())
                        .setChannelAppId(entity.getChannelAppId())
                        .setStatus(entity.getStatus())));
        return views;
    }
}
