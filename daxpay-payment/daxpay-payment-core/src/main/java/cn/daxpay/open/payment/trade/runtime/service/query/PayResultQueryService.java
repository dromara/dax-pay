package cn.daxpay.open.payment.trade.runtime.service.query;

import cn.daxpay.open.payment.common.context.MerchantContextLoader;
import cn.daxpay.open.payment.common.util.PaySignUtil;
import cn.daxpay.open.payment.merchant.dao.info.MerchantInfoManager;
import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.unipay.result.trade.PayResultRedirectResult;
import cn.daxpay.open.payment.unipay.result.trade.PayResultResult;
import cn.daxpay.open.platform.common.config.properties.PlatformConfigProperties;
import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.util.DateTimeUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.URLUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.Objects;
import java.util.regex.Pattern;

/// # 支付结果查询服务
///
/// 供平台 H5 结果页(/pay-result/{tradeNo})的无签名查询接口使用。
/// 凭 tradeNo 跨租户反查资金交易([PayTrade]) → 按 tradeType 反查容器
/// ([NormalPayOrder]/[GatewayPayOrder]), 返回订单状态/摘要;
/// 终态(paid/failed/closed/expired)且有商户 returnUrl 时, 生成带平台签名的跳转地址 redirectUrl。
///
/// ## 两条路径共用
/// - 通道同步回跳(支付宝 return_url → /pay-result/{tradeNo}): 通道回跳作触发, 本接口查权威状态
/// - jsapi 前端轮询(收银台/聚合页终态后): 调本接口拿带签名 redirectUrl 再跳商户 returnUrl
///
/// ## 安全模型
/// - 该接口无商户签名(消费者浏览器调用), 凭 tradeNo 高熵不可猜防枚举
/// - 仅返回该订单的公开状态/摘要, 不泄露敏感配置
/// - 跳商户 returnUrl 的业务参数由平台私钥签名, 商户用平台公钥验签(与异步通知同密钥体系)
@Slf4j
@Service
@RequiredArgsConstructor
public class PayResultQueryService {

    /// 终态状态集合(两种容器共用: paid/failed/closed/expired)
    private static final Set<String> FINAL_STATES = Set.of("paid", "failed", "closed", "expired");

    /// 支付失败状态码
    private static final String STATUS_FAILED = "failed";

    /// 失败原因顾客侧固定文案的 i18n key(不透传通道原始报文)
    private static final String FAIL_REASON_I18N_KEY = "pay.error.result.failReason";

    /// 回跳参数签名算法标识(恒 RSA2, 即 SHA256withRSA)
    private static final String SIGN_TYPE_RSA2 = "RSA2";

    /// 商户 returnUrl 协议白名单: 仅允许 http/https 绝对地址(空串按未传处理)
    private static final Pattern RETURN_URL_PATTERN = Pattern.compile("(?i)^https?://.+$");

    private final PayTradeManager payTradeManager;
    private final NormalPayOrderManager normalPayOrderManager;
    private final GatewayPayOrderManager gatewayPayOrderManager;
    private final MerchantContextLoader merchantContextLoader;
    private final PlatformConfigProperties platformConfigProperties;
    /// 商户资料(结果页展示收款商户简称)
    private final MerchantInfoManager merchantInfoManager;

    /// 凭 tradeNo 查询支付结果
    ///
    /// @param tradeNo 资金交易号(通道回跳/jsapi 轮询均携带)
    public PayResultResult queryByTradeNo(String tradeNo) {
        // 跨租户查资金交易(结果页无商户上下文)
        PayTrade trade = payTradeManager.findByTradeNoNotTenant(tradeNo)
                .orElseThrow(() -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                        "pay.error.payOrderNotExist"));
        // 装载商户上下文: 结果页属顾客侧入口, 不校验商户启用(停用商户的历史已付订单仍须可查)
        merchantContextLoader.bindMchNoForResultPage(trade.getMchNo());

        PayResultResult result = new PayResultResult()
                .setTradeNo(trade.getTradeNo())
                .setAmount(trade.getAmount())
                .setProvider(trade.getProvider());

        // 按 tradeType 反查容器, 取业务字段
        String tradeType = trade.getTradeType();
        if (PayTradeTypeEnum.NORMAL.getCode().equals(tradeType)) {
            fillFromNormal(result, trade);
        } else if (PayTradeTypeEnum.GATEWAY.getCode().equals(tradeType)) {
            fillFromGateway(result, trade);
        } else {
            // 其余形态(authorize/capture/recurring/combine_sub)暂不支持结果页查询
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "pay.error.payOrderNotExist");
        }

        // 终态判断
        boolean finalState = FINAL_STATES.contains(result.getStatus());
        result.setFinalState(finalState);

        // 终态 + 有 returnUrl 时, 生成带签名的跳转地址(支付结果由 status 表达, 不区分成功/失败)
        // 非终态或无 returnUrl 时 redirectUrl 为空, 前端继续轮询或展示结束页
        if (finalState && StrUtil.isNotBlank(result.getReturnUrl())) {
            result.setRedirectUrl(buildSignedRedirectUrl(result));
        }
        return result;
    }

    /// 从普通支付容器填充业务字段
    private void fillFromNormal(PayResultResult result, PayTrade trade) {
        NormalPayOrder order = normalPayOrderManager.findByIdNotTenant(trade.getContainerId())
                .orElseThrow(() -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                        "pay.error.payOrderNotExist"));
        result.setOrderNo(order.getOrderNo())
                .setBizOrderNo(order.getBizOrderNo())
                .setMchNo(order.getMchNo())
                .setStatus(order.getStatus())
                .setTitle(order.getTitle())
                .setPayTime(order.getPayTime())
                .setMchShortName(this.resolveMchShortName(order.getMchNo()))
                // 失败原因: 仅失败态给顾客侧固定文案, 其余状态留空
                .setFailReason(this.resolveFailReason(order.getStatus()))
                .setCurrency(order.getCurrency())
                // 服务端二次校验: 非 http/https 的 returnUrl 置空, 结果页不得把伪协议地址交给浏览器
                .setReturnUrl(this.sanitizeReturnUrl(order.getReturnUrl()));
        // 容器金额权威
        if (Objects.nonNull(order.getAmount())) {
            result.setAmount(order.getAmount());
        }
    }

    /// 从网关支付容器填充业务字段
    private void fillFromGateway(PayResultResult result, PayTrade trade) {
        GatewayPayOrder order = gatewayPayOrderManager.findByIdNotTenant(trade.getContainerId())
                .orElseThrow(() -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                        "pay.error.payOrderNotExist"));
        result.setOrderNo(order.getOrderNo())
                .setBizOrderNo(order.getBizOrderNo())
                .setMchNo(order.getMchNo())
                .setStatus(order.getStatus())
                .setTitle(order.getTitle())
                .setPayTime(order.getPayTime())
                .setMchShortName(this.resolveMchShortName(order.getMchNo()))
                // 失败原因: 仅失败态给顾客侧固定文案, 其余状态留空
                .setFailReason(this.resolveFailReason(order.getStatus()))
                .setCurrency(order.getCurrency())
                // 服务端二次校验: 非 http/https 的 returnUrl 置空, 结果页不得把伪协议地址交给浏览器
                .setReturnUrl(this.sanitizeReturnUrl(order.getReturnUrl()));
        if (Objects.nonNull(order.getAmount())) {
            result.setAmount(order.getAmount());
        }
    }

    /// 收款商户简称(顾客侧展示; 简称空回退商户全称, 查不到留空)
    ///
    /// 结果页每 2 秒轮询一次, 商户资料按唯一索引单条查询, 后续可加缓存。
    private String resolveMchShortName(String mchNo) {
        if (StrUtil.isBlank(mchNo)) {
            return null;
        }
        return merchantInfoManager.findByMchNoNotTenant(mchNo)
                .map(merchant -> StrUtil.blankToDefault(merchant.getMchShortName(), merchant.getMchName()))
                .orElse(null);
    }

    /// 失败原因(仅失败态返回顾客侧固定文案, 其余状态留空)
    ///
    /// 文案走 i18n key, 按请求语言解析, 不透传通道原始报文。
    private String resolveFailReason(String status) {
        return STATUS_FAILED.equals(status) ? I18nUtil.get(FAIL_REASON_I18N_KEY) : null;
    }

    /// 商户 returnUrl 协议校验: 仅放行 http/https 绝对地址, 其余(空值/`javascript:` 等伪协议)一律置空
    ///
    /// 结果页 H5 拿到 returnUrl(及由其拼装的 redirectUrl)后直接赋给 `location.href`,
    /// 非 http(s) 协议会在收银台域执行站外脚本; 前端虽有兜底校验, 服务端仍须独立校验一次。
    private String sanitizeReturnUrl(String returnUrl) {
        String trimmed = StrUtil.trim(returnUrl);
        if (StrUtil.isBlank(trimmed) || !RETURN_URL_PATTERN.matcher(trimmed).matches()) {
            return null;
        }
        return trimmed;
    }

    /// 构建带平台签名的商户跳转地址
    ///
    /// 复用 OAuth 回调签名范式(OpenAuthService): 组装业务参数 → 平台私钥签名 → 拼 query string。
    /// 商户用平台公钥验签, 规则与异步通知/支付接口一致。
    /// 任意终态均签名(支付结果由 status 表达), 商户按同一套逻辑验签/分支处理。
    private String buildSignedRedirectUrl(PayResultResult result) {
        PayResultRedirectResult redirect = new PayResultRedirectResult()
                .setCode(CommonCode.SUCCESS_CODE)
                .setMsg(CommonCode.SUCCESS_MSG)
                .setTradeNo(result.getTradeNo())
                .setOrderNo(result.getOrderNo())
                .setBizOrderNo(result.getBizOrderNo())
                .setMchNo(result.getMchNo())
                .setStatus(result.getStatus())
                .setAmount(result.getAmount())
                // 时间统一按东八区 yyyy-MM-dd HH:mm:ss 字符串签名, 避免商户侧因时间序列化差异验签失败
                .setPayTime(Objects.isNull(result.getPayTime())
                        ? null
                        : DateTimeUtil.formatByZone(result.getPayTime(), DateTimeUtil.ZONE_CST))
                .setSignType(SIGN_TYPE_RSA2);
        // 平台私钥签名
        String privateKey = platformConfigProperties.getKeyConfig().getPrivateKey();
        redirect.setSign(PaySignUtil.sign(redirect, privateKey));
        return appendQueryParams(result.getReturnUrl(), redirect);
    }

    /// 将跳转参数拼接为 query string 追加到商户 returnUrl
    ///
    /// 参数必须拼在 fragment(`#` 之后)之前, 否则浏览器不会随请求发送到服务端;
    /// returnUrl 已带 query 时用 `&` 衔接, 否则用 `?` 起头。
    ///
    /// ## 编码口径
    /// query 值必须用 [URLUtil#encodeAll] 全量编码: [URLUtil#encode] 会保留 `/+=` 等保留字符,
    /// 而 Base64 签名含 `+`, 商户按标准 query 解析会把 `+` 还原成空格导致验签失败。
    /// 全量编码后标准解码可还原原值, 验签串仍以签名时的原文参与。
    private String appendQueryParams(String baseUrl, PayResultRedirectResult redirect) {
        // 分离 fragment: 如 https://m.example.com/#/result 的 #/result 部分
        int fragmentIndex = baseUrl.indexOf('#');
        String path = fragmentIndex >= 0 ? baseUrl.substring(0, fragmentIndex) : baseUrl;
        String fragment = fragmentIndex >= 0 ? baseUrl.substring(fragmentIndex) : "";
        StringBuilder sb = new StringBuilder(path);
        // 已有 query 用 & 衔接; 以 ? 或 & 结尾时不再重复追加分隔符
        if (!path.contains("?")) {
            sb.append('?');
        } else if (!path.endsWith("?") && !path.endsWith("&")) {
            sb.append('&');
        }
        sb.append("code=").append(redirect.getCode());
        sb.append("&msg=").append(URLUtil.encodeAll(redirect.getMsg()));
        if (StrUtil.isNotBlank(redirect.getTradeNo())) {
            sb.append("&tradeNo=").append(URLUtil.encodeAll(redirect.getTradeNo()));
        }
        if (StrUtil.isNotBlank(redirect.getOrderNo())) {
            sb.append("&orderNo=").append(URLUtil.encodeAll(redirect.getOrderNo()));
        }
        if (StrUtil.isNotBlank(redirect.getBizOrderNo())) {
            sb.append("&bizOrderNo=").append(URLUtil.encodeAll(redirect.getBizOrderNo()));
        }
        if (StrUtil.isNotBlank(redirect.getMchNo())) {
            sb.append("&mchNo=").append(URLUtil.encodeAll(redirect.getMchNo()));
        }
        sb.append("&status=").append(URLUtil.encodeAll(redirect.getStatus()));
        if (Objects.nonNull(redirect.getAmount())) {
            sb.append("&amount=").append(redirect.getAmount());
        }
        if (StrUtil.isNotBlank(redirect.getPayTime())) {
            sb.append("&payTime=").append(URLUtil.encodeAll(redirect.getPayTime()));
        }
        if (StrUtil.isNotBlank(redirect.getSignType())) {
            sb.append("&signType=").append(URLUtil.encodeAll(redirect.getSignType()));
        }
        sb.append("&sign=").append(URLUtil.encodeAll(redirect.getSign()));
        sb.append(fragment);
        return sb.toString();
    }
}
