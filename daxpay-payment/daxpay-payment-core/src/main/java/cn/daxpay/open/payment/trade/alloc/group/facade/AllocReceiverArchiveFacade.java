package cn.daxpay.open.payment.trade.alloc.group.facade;

import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;

import java.util.List;

/// # 分账接收方档案只读门面
///
/// 分账接收方档案分散在 6 张通道私有表(微信/支付宝 直连与服务商、抖音直连、mock),
/// 归属各通道模块; 分账组成员新增校验与列表绑定状态展示需读取这些表, 而通道模块单向依赖 core。
/// 故接口放 core 解除反向依赖, 各通道模块实现本接口(只读, 不修改档案), 运行期由单体装配注入。
///
/// 产品 → 表分派: 实现方通过 [#supports] 声明负责的产品, 由 core 侧按通道商户的 product 选择实现。
public interface AllocReceiverArchiveFacade {

    /// 是否负责该支付产品对应的接收方档案表
    boolean supports(ProductEnum product);

    /// 查询通道商户下全部接收方档案(只读, 含各绑定状态, 由调用方自行过滤)
    List<AllocReceiverArchiveView> listByChannelMchNo(String channelMchNo);
}
