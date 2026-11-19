package cn.daxpay.open.channel.wechat.code;

import cn.daxpay.open.channel.wechat.client.resp.WechatCallbackParseResp;
import cn.daxpay.open.channel.wechat.client.resp.WechatTransferCallbackParseResp;
import cn.hutool.core.util.StrUtil;

/// # 微信回调失败文案构建
///
/// 子应用解析回调失败时回传 failType / failMsg / notifyId / eventType,
/// 本工具类按失败类型统一生成可区分原因的中文文案, 供回调记录落库使用(硬编码中文, 不走 i18n)。
/// 失败类型取值与子应用 `WechatCallbackFailType` 的传输码严格一致。
public final class WechatCallbackFailMsg {

    /// 失败类型-验签失败(签名与平台证书/支付公钥不匹配)
    private static final String FAIL_TYPE_SIGN = "SIGN";

    /// 失败类型-验签凭证异常(平台证书下载或 APIv3 密钥错误)
    private static final String FAIL_TYPE_CREDENTIAL = "CREDENTIAL";

    /// 失败类型-验签通过但解密失败(APIv3 密钥不一致)
    private static final String FAIL_TYPE_DECRYPT = "DECRYPT";

    /// 失败类型-报文格式非法(非微信支付回调报文)
    private static final String FAIL_TYPE_PARSE = "PARSE";

    /// 失败类型-通道配置无效(缺少 APIv3 密钥/证书等必填项)
    private static final String FAIL_TYPE_CONFIG = "CONFIG";

    /// 失败原因最大展示长度
    private static final int FAIL_MSG_MAX_LENGTH = 120;

    private WechatCallbackFailMsg() {
    }

    /// 构建支付/退款回调失败文案
    ///
    /// @param bizName 业务名称(如: 微信支付回调)
    /// @param resp    子应用解析响应, 允许为 null(网络异常或解析结果缺失)
    /// @return 可直接落库的失败文案
    public static String build(String bizName, WechatCallbackParseResp resp) {
        if (resp == null) {
            return bizName + "处理失败(异常原因未知)";
        }
        return build(bizName, resp.getFailType(), resp.getFailMsg(), resp.getNotifyId(), resp.getEventType());
    }

    /// 构建转账回调失败文案
    ///
    /// @param bizName 业务名称(如: 微信转账回调)
    /// @param resp    子应用解析响应, 允许为 null(网络异常或解析结果缺失)
    /// @return 可直接落库的失败文案
    public static String build(String bizName, WechatTransferCallbackParseResp resp) {
        if (resp == null) {
            return bizName + "处理失败(异常原因未知)";
        }
        return build(bizName, resp.getFailType(), resp.getFailMsg(), resp.getNotifyId(), resp.getEventType());
    }

    /// 失败类型 → 可读文案, 并追加非空排查线索(原因/通知ID/事件)
    private static String build(String bizName, String failType, String failMsg, String notifyId, String eventType) {
        String prefix = bizName == null ? "" : bizName;
        String text;
        if (FAIL_TYPE_SIGN.equals(failType)) {
            text = prefix + "验签失败(签名与平台证书/支付公钥不匹配)";
        } else if (FAIL_TYPE_CREDENTIAL.equals(failType)) {
            text = prefix + "验签凭证异常(平台证书下载或 APIv3 密钥错误)";
        } else if (FAIL_TYPE_DECRYPT.equals(failType)) {
            text = prefix + "验签通过但解密失败(APIv3 密钥不一致)";
        } else if (FAIL_TYPE_PARSE.equals(failType)) {
            text = prefix + "报文格式非法(非微信支付回调报文)";
        } else if (FAIL_TYPE_CONFIG.equals(failType)) {
            text = prefix + "通道配置无效(缺少 APIv3 密钥/证书等必填项)";
        } else {
            text = prefix + "处理失败(异常原因未知)";
        }
        StringBuilder message = new StringBuilder(text);
        if (StrUtil.isNotBlank(failMsg)) {
            message.append("；原因=").append(truncate(failMsg, FAIL_MSG_MAX_LENGTH));
        }
        if (StrUtil.isNotBlank(notifyId)) {
            message.append("；通知ID=").append(notifyId);
        }
        if (StrUtil.isNotBlank(eventType)) {
            message.append("；事件=").append(eventType);
        }
        return message.toString();
    }

    /// 按长度截断文案(超长截断, 不追加省略号)
    private static String truncate(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength);
    }
}
