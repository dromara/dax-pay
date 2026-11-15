package cn.daxpay.open.platform.capability.auth.interceptor;

import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.code.WebAttributeCode;
import cn.daxpay.open.platform.core.code.WebHeaderCode;
import cn.daxpay.open.platform.core.entity.UserDetail;
import cn.daxpay.open.platform.core.enums.client.ClientEnum;
import cn.daxpay.open.platform.capability.auth.exception.NotLoginException;
import cn.daxpay.open.platform.capability.auth.util.SecurityUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Objects;

/// # 客户端身份域守卫拦截器
///
/// 两道校验: ① 请求头 `x-client-code` 与端点所属身份域一致; ② 会话 [UserDetail#getClientCode]
/// 与端点所属身份域一致。任一不过抛 [NotLoginException] 返回 401,
/// 前端统一按"登录态失效"处理(清 token + 跳转登录页)。
///
/// ② 的信任锚是 `iam_user_info.client_code`(登录时落会话, 不可伪造); 请求头客户端可控不可作为
/// 信任锚——否则其他域的有效凭证(如商户账号)伪造 `x-client-code: admin` 即可混入运营端,
/// 并使 mch_no 租户隔离被整体跳过。双重校验通过后向 request attribute 写入
/// [WebAttributeCode#VERIFIED_CLIENT_CODE], 作为下游判断"本请求身份域已被服务端核实"的唯一可信依据。
///
/// ## 背景
/// Sa-Token 鉴权只校验登录态、不校验身份域, 其他端(如运营端)的有效凭证访问商户端专属端点
/// (`/app-mch/**`、`/mch/**`)时会被放行, 随后商户上下文(`MchContextLocalFilter`)因身份域不符
/// 不装载商户号, 业务层抛出"数据错误, 未发现商户号"(HTTP 200 业务错), 前端无法感知登录态问题,
/// 既不踢下线也不跳登录页。
///
/// ## 用法
/// 由各业务模块在 WebMvcConfigurer 中注册并声明端点前缀:
/// ```
/// registry.addInterceptor(new ClientCodeGuardInterceptor(ClientEnum.MERCHANT))
///         .addPathPatterns("/app-mch/**")
///         .order(1);  // 晚于 Sa-Token 鉴权(未登录优先报"用户未登录")
/// ```
public class ClientCodeGuardInterceptor implements HandlerInterceptor {

    private final ClientEnum expectClient;

    /// 身份域不匹配时的提示文案 key(各端可指定更贴切的文案, 默认商户端通用文案)
    private final String messageKey;

    public ClientCodeGuardInterceptor(ClientEnum expectClient) {
        this(expectClient, "error.auth.clientCodeMismatch");
    }

    public ClientCodeGuardInterceptor(ClientEnum expectClient, String messageKey) {
        this.expectClient = expectClient;
        this.messageKey = messageKey;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 第一道: 请求头声明的身份域须与端点一致(契约校验; 请求头客户端可控, 不作为信任锚)
        String clientCode = request.getHeader(WebHeaderCode.X_CLIENT_CODE);
        if (!expectClient.getCode().equals(clientCode)) {
            // 返回 401 触发前端"登录态失效"处理(清 token + 跳转登录页)
            throw new NotLoginException(CommonErrorCode.AUTHENTICATION_FAIL, messageKey);
        }
        // 第二道: 会话身份域须与端点一致, 阻断其他域有效凭证伪造请求头混入
        // (会话值来源 iam_user_info.client_code, 登录时落会话, 不可伪造)
        UserDetail user = SecurityUtil.getCurrentUser().orElse(null);
        if (Objects.isNull(user) || !expectClient.getCode().equals(user.getClientCode())) {
            throw new NotLoginException(CommonErrorCode.AUTHENTICATION_FAIL, messageKey);
        }
        // 双重校验通过后写入服务端信任标记(request attribute 无法由请求头伪造),
        // 下游 mch_no 租户隔离的跳过判定只认此标记
        request.setAttribute(WebAttributeCode.VERIFIED_CLIENT_CODE, expectClient.getCode());
        return true;
    }
}
