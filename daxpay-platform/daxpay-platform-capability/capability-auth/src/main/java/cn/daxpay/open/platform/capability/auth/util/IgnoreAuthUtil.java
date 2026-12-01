package cn.daxpay.open.platform.capability.auth.util;

import cn.daxpay.open.platform.core.annotation.IgnoreAuth;
import jakarta.annotation.Nullable;
import lombok.experimental.UtilityClass;
import org.springframework.web.method.HandlerMethod;

import java.util.Objects;

/// # 免鉴权注解解析工具
///
/// 统一 `@IgnoreAuth` 的查找口径: **方法注解优先于类注解**。
/// 路由检查([cn.daxpay.open.platform.capability.auth.service.impl.IgnoreAnnotationRouterCheck])
/// 与访问策略前置判断([cn.daxpay.open.platform.capability.auth.handler.SaRouteHandler])共用,
/// 避免两处规则漂移。
@UtilityClass
public class IgnoreAuthUtil {

    /// 解析 handler 上的免鉴权注解(方法优先, 其次类)
    @Nullable
    public IgnoreAuth findIgnoreAuth(HandlerMethod handlerMethod) {
        IgnoreAuth annotation = handlerMethod.getMethodAnnotation(IgnoreAuth.class);
        if (Objects.nonNull(annotation)) {
            return annotation;
        }
        return handlerMethod.getBeanType().getAnnotation(IgnoreAuth.class);
    }

    /// 是否完全公开端点: 带 [IgnoreAuth] 且不要求登录
    ///
    /// [IgnoreAuth#login] 为 true 的端点仍需登录, 访问策略(身份域一致性/密码状态等)必须继续执行。
    public boolean isPublicEndpoint(HandlerMethod handlerMethod) {
        IgnoreAuth ignoreAuth = findIgnoreAuth(handlerMethod);
        return Objects.nonNull(ignoreAuth) && !ignoreAuth.login();
    }
}
