package cn.daxpay.open.channel.mock.service.alloc;

import cn.daxpay.open.channel.mock.dao.alloc.MockAllocReceiverManager;
import cn.daxpay.open.channel.mock.entity.alloc.MockAllocReceiver;
import cn.daxpay.open.payment.trade.alloc.group.facade.AllocReceiverArchiveFacade;
import cn.daxpay.open.payment.trade.alloc.group.facade.AllocReceiverArchiveView;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/// # 模拟通道分账接收方档案只读门面实现
///
/// [AllocReceiverArchiveFacade] 的 channel-mock 实现: mock 一表跨界双产品(mock_pay/mock_isv),
/// 无应用维度, [AllocReceiverArchiveView#getChannelAppId] 恒为空。
/// mock 模块仅 DEV 装配, 生产环境无实现时 core 侧按无档案降级。
/// 只读: 不解绑、不改档案。
@Service
@RequiredArgsConstructor
public class MockAllocReceiverArchiveService implements AllocReceiverArchiveFacade {

    private final MockAllocReceiverManager mockAllocReceiverManager;

    /// mock 直连/服务商两产品共用本实现
    @Override
    public boolean supports(ProductEnum product) {
        return product == ProductEnum.MOCK_PAY || product == ProductEnum.MOCK_ISV;
    }

    /// 查询通道商户下全部接收方档案(mock 单表)
    @Override
    public List<AllocReceiverArchiveView> listByChannelMchNo(String channelMchNo) {
        List<AllocReceiverArchiveView> views = new ArrayList<>();
        mockAllocReceiverManager.lambdaQuery()
                .eq(MockAllocReceiver::getChannelMchNo, channelMchNo)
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
