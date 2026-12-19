package cn.daxpay.open.payment.trade.alloc.group.facade;

import cn.daxpay.open.payment.trade.alloc.group.dao.AllocReceiverLedgerMapper;
import cn.daxpay.open.payment.trade.alloc.param.AllocReceiverLedgerQuery;
import cn.daxpay.open.payment.trade.alloc.result.AllocReceiverLedgerResult;
import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.util.List;

/// # 分账接收方档案查询服务(core 侧分派)
///
/// 按通道商户的支付产品选择 [AllocReceiverArchiveFacade] 实现, 屏蔽"6 张接收方档案表在通道模块"的跨模块细节。
/// 实现方缺席(如 mock 模块仅 DEV 装配、产品不支持分账)时返回空列表, 由调用方按"档案不存在"处理。
@Service
@RequiredArgsConstructor
public class AllocReceiverArchiveService {

    /// 各通道模块的档案门面实现(空判注入, 通道模块缺席时优雅降级)
    private final ObjectProvider<AllocReceiverArchiveFacade> facadeProvider;

    private final AllocReceiverLedgerMapper ledgerMapper;

    /// 跨产品只读分页。停用的通道模块不进入列表。
    public PageResult<AllocReceiverLedgerResult> page(PageParam pageParam, AllocReceiverLedgerQuery query) {
        var facades = facadeProvider.orderedStream().toList();
        var products = java.util.Arrays.stream(ProductEnum.values())
                .filter(product -> facades.stream().anyMatch(facade -> facade.supports(product)))
                .map(ProductEnum::getCode).toList();
        var page = MpUtil.<AllocReceiverLedgerResult>getMpPage(pageParam);
        if (!products.isEmpty()) {
            page = ledgerMapper.page(page, query, products);
        }
        return new PageResult<AllocReceiverLedgerResult>().setRecords(page.getRecords())
                .setTotal(page.getTotal()).setCurrent(page.getCurrent()).setSize(page.getSize());
    }

    /// 查询通道商户下的接收方档案(只读)
    ///
    /// @param channelMchNo 通道商户号
    /// @param product      通道商户所属支付产品(决定读取哪张档案表)
    /// @return 接收方档案只读视图, 无实现时为空列表
    public List<AllocReceiverArchiveView> listByChannelMchNo(String channelMchNo, ProductEnum product) {
        if (product == null) {
            return List.of();
        }
        return facadeProvider.orderedStream()
                .filter(facade -> facade.supports(product))
                .findFirst()
                .map(facade -> facade.listByChannelMchNo(channelMchNo))
                .orElseGet(List::of);
    }
}
