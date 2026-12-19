package cn.daxpay.open.payment.merchant.service.channel;

import cn.daxpay.open.payment.merchant.dao.channel.UnsettledBusinessMapper;
import cn.daxpay.open.platform.core.annotation.IgnoreTenant;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/// 仅在已校验权限的业务事务中使用。删除范围取自加锁后的原始记录，不接受客户端指定的归属。
@Service
@RequiredArgsConstructor
@IgnoreTenant
@Transactional(propagation = Propagation.MANDATORY)
public class UnsettledBusinessGuard {

    private final UnsettledBusinessMapper mapper;

    public void checkMerchant(String mchNo) {
        check(mchNo, null, null);
    }

    public void checkApp(String mchNo, String appId) {
        requireIdentifier(appId);
        check(mchNo, appId, null);
    }

    public void checkChannel(String mchNo, String channelMchNo) {
        requireIdentifier(channelMchNo);
        check(mchNo, null, channelMchNo);
    }

    private void check(String mchNo, String appId, String channelMchNo) {
        requireIdentifier(mchNo);
        if (mapper.existsPending(mchNo, appId, channelMchNo)) {
            // 存在未结业务，无法注销
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.unsettledBusiness");
        }
    }

    /// 下单前按商户、应用和实际通道复查配置归属，避免在注销等待期间使用过期配置。
    public void lockForCreation(String mchNo, String appId, String channelMchNo) {
        requireIdentifier(mchNo);
        String app = appId == null || appId.isBlank() ? null : appId;
        if (!Boolean.TRUE.equals(mapper.lockForCreation(mchNo, app, channelMchNo))) {
            // 商户、应用或通道商户已注销或不匹配
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.invalidBusinessOwner");
        }
    }

    private void requireIdentifier(String value) {
        if (value == null || value.isBlank()) {
            // 无法确认原配置的归属
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.invalidBusinessOwner");
        }
    }
}
