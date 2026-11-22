package cn.daxpay.open.platform.capability.auth.service.impl;

import cn.daxpay.open.platform.capability.auth.exception.NotLoginException;
import cn.daxpay.open.platform.capability.auth.interceptor.ClientCodeGuardInterceptor;
import cn.daxpay.open.platform.capability.auth.service.AccessPolicy;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.code.WebHeaderCode;
import cn.daxpay.open.platform.core.entity.UserDetail;
import cn.hutool.core.util.StrUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

/// # 客户端身份域一致性访问策略
///
/// 已登录请求若携带身份域请求头(`x-client-code`), 必须与登录会话的身份域([UserDetail#getClientCode])一致,
/// 不一致时抛 [NotLoginException] 按登录态失效处理(401, 前端清 token 跳登录页), 与 [ClientCodeGuardInterceptor] 同口径。
///
/// ## 背景
/// 身份域请求头由前端拦截器注入, 客户端可任意伪造; 端点域守卫([ClientCodeGuardInterceptor])与
/// 租户行隔离均以该头为信任源。商户等其他身份域的有效凭证配合伪造的 `admin` 头, 可越过端点域守卫、
/// 命中跨端共享的权限码(如 `trade:order:manage` 同时挂 `/admin` 与 `/mch` 端点),
/// 并使 mch_no 租户隔离被整体跳过, 形成跨端跨租户访问。
/// 本策略把身份域的信任源收敛到登录会话, 斩断该伪造通路。
///
/// ## 边界
/// - 未携带身份域头的请求不拦: SSE(EventSource 无法自定义请求头)、匿名/网关签名链路等,
///   由端点域守卫与租户隔离 fail-closed 兜底。
/// - 只在已登录时执行([cn.daxpay.open.platform.capability.auth.handler.SaRouteHandler] 对已登录用户依次调用本策略),
///   匿名请求天然跳过。
///
/// @see ClientCodeGuardInterceptor
@Component
public class ClientCodeConsistencyCheck implements AccessPolicy {

    @Override
    public void check(HttpServletRequest request, UserDetail userDetail) {
        String clientCode = request.getHeader(WebHeaderCode.X_CLIENT_CODE);
        if (StrUtil.isBlank(clientCode) || clientCode.equals(userDetail.getClientCode())) {
            return;
        }
        // 请求声称的身份域与登录会话不一致: 视为凭证被跨端滥用, 按登录态失效处理
        throw new NotLoginException(CommonErrorCode.AUTHENTICATION_FAIL, "error.auth.clientCodeInconsistent");
    }
}
