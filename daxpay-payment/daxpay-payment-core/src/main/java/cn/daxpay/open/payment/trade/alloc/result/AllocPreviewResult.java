package cn.daxpay.open.payment.trade.alloc.result;

import cn.daxpay.open.payment.strategy.alloc.AllocStrategyContext;
import cn.daxpay.open.payment.trade.alloc.group.bo.AllocGroupAllocBo;
import cn.daxpay.open.payment.trade.alloc.param.AllocParam;
import cn.daxpay.open.payment.trade.transfer.util.PayeeDesensitizeUtil;
import cn.hutool.crypto.digest.DigestUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

/// # 分账发起预览
///
/// 所有金额单位均为分。版本仅用于检测预览后资金、接收方或请求变化，不能代替发起权限和资金校验。
@Getter
@Schema(title = "分账预览")
public class AllocPreviewResult {

    private String previewVersion;
    private String currency;
    private String finishMode;
    private long orderAmount;
    private long refundedAmount;
    private long pendingRefundAmount;
    private long allocatedAmount;
    private long pendingAllocAmount;
    private long availableAmount;
    private long amount;
    private long retainedAmount;

    private final List<Item> items = new ArrayList<>();
    private final List<Skipped> skipped = new ArrayList<>();

    /// 本次实际参与的接收方。比例为万分比，手填金额时为空。
    public record Item(String receiverType, String receiverAccount, String receiverName, long amount, Integer ratio) {}

    /// 本次未参与的分账组成员与原因码，由前端翻译。
    public record Skipped(String receiverType, String receiverAccount, String receiverName, Integer ratio, String reason) {}

    public static AllocPreviewResult from(AllocStrategyContext context, AllocParam param, AllocGroupAllocBo group,
                                          long available, long pendingAlloc, long pendingRefund, long allocated) {
        var order = context.getAllocOrder();
        var result = new AllocPreviewResult();
        result.currency = order.getCurrency();
        result.finishMode = order.getFinishMode();
        result.orderAmount = order.getOrderAmount();
        result.availableAmount = available;
        result.allocatedAmount = allocated;
        result.pendingAllocAmount = pendingAlloc;
        result.pendingRefundAmount = pendingRefund;
        // 可退余额已扣除成功及在途退款，从占用金额中拆出在途部分，仅用于展示。
        result.refundedAmount = Math.max(0L, result.orderAmount - available - allocated - pendingAlloc - pendingRefund);
        result.amount = order.getAmount();
        result.retainedAmount = available - result.amount;

        // 使用未脱敏的实际接收方参与版本计算，避免同尾号账号更换后继续提交。排除每次重新生成的分账单号。
        var snapshot = new StringBuilder();
        append(snapshot, order.getMchNo(), order.getChannelMchNo(), order.getChannelAppId(), order.getProduct(),
                order.getTradeNo(), order.getBizAllocNo(), order.getGroupId(), order.getTitle(), order.getDescription(),
                result.currency, result.finishMode, result.orderAmount, available, allocated, pendingAlloc, pendingRefund);
        for (int i = 0; i < context.getDetails().size(); i++) {
            var item = context.getDetails().get(i);
            Long receiverId = group == null ? param.getReceivers().get(i).getReceiverRefId()
                    : group.getItems().get(i).getReceiverRefId();
            append(snapshot, "item", receiverId, item.getReceiverType(), item.getReceiverAccount(),
                    item.getReceiverName(), item.getAmount(), item.getRatio());
            result.items.add(new Item(item.getReceiverType(), maskAccount(item.getReceiverAccount()),
                    PayeeDesensitizeUtil.maskName(item.getReceiverName()), item.getAmount(), item.getRatio()));
        }
        if (group != null) {
            for (var skipped : group.getSkipped()) {
                var member = skipped.member();
                append(snapshot, "skip", member.getReceiverRefId(), member.getReceiverType(), member.getReceiverAccount(),
                        member.getReceiverName(), member.getRatio(), skipped.reason());
                result.skipped.add(new Skipped(member.getReceiverType(), maskAccount(member.getReceiverAccount()),
                        PayeeDesensitizeUtil.maskName(member.getReceiverName()), member.getRatio(), skipped.reason()));
            }
        }
        result.previewVersion = DigestUtil.sha256Hex(snapshot.toString());
        return result;
    }

    /// 长度前缀区分空值、空串以及字段内的分隔符。
    private static void append(StringBuilder snapshot, Object... fields) {
        for (var field : fields) {
            String value = field == null ? "" : field.toString();
            snapshot.append(field == null ? -1 : value.length()).append(':').append(value);
        }
    }

    private static String maskAccount(String account) {
        return account == null || account.length() <= 4 ? "****" : "****" + account.substring(account.length() - 4);
    }
}
