package cn.daxpay.open.payment.common.util;

import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.hutool.core.util.StrUtil;

/// # 通道附加参数(attach)长度口径
///
/// 平台 [cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam#attach] 面向商户允许 500 字符，
/// 但部分通道对 attach 有更严格的限制，且回调需原样返回、超长不可截断，只能在建单前拦下：
/// - 微信 attach 最长 128 字符（直连与服务商同口径）
///
/// 口径：按 [StrUtil#length] 计（UTF-16 字符数，非字节；与子应用微信下单校验一致）。
/// 调用点：通道策略 doBeforePay（建单前拦截，不产生失败单）+ 微信支付服务 pay()（纵深防御，兜底非下单链路）。
public final class PayAttachSupport {

    /// 微信 attach 最长字符数（直连/服务商及子应用下单同口径）
    public static final int WECHAT_ATTACH_MAX = 128;

    private PayAttachSupport() {
    }

    /// 校验微信 attach 长度，超长抛参数校验异常
    ///
    /// @param attach 商户扩展参数(可为空)
    public static void validateWechatAttach(String attach) {
        int length = StrUtil.length(attach);
        if (length > WECHAT_ATTACH_MAX) {
            // 微信: 附加参数(attach)最长128个字符, 当前{0}个字符
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "error.channel.wechat.attachTooLong", length);
        }
    }
}
