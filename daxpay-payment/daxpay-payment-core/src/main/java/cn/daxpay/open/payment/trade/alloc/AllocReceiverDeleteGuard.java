package cn.daxpay.open.payment.trade.alloc;

import cn.daxpay.open.payment.trade.alloc.group.dao.AllocGroupMemberManager;
import cn.daxpay.open.payment.trade.alloc.group.entity.AllocGroupMember;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/// 分账接收方删除前检查。通道服务先校验档案归属和绑定状态，此处只判断是否被引用，不暴露分组信息。
@Service
@RequiredArgsConstructor
public class AllocReceiverDeleteGuard {

    private final AllocGroupMemberManager memberManager;

    public void checkNotReferenced(Long receiverId) {
        // 接收方主键为全局雪花 ID。停用分账组仍持有成员，删除组时成员会一并逻辑删除。
        if (memberManager.existedByField(AllocGroupMember::getReceiverRefId, receiverId)) {
            // 该接收方仍在分账组中，请先从分账组移除。
            throw new BizInfoException(CommonErrorCode.UN_SUPPORTED_OPERATE, "error.channel.allocReceiverInGroup");
        }
    }
}
