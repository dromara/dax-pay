package cn.daxpay.open.platform.capability.auth.service.impl;

import cn.daxpay.open.platform.core.annotation.IgnoreAuth;
import cn.daxpay.open.platform.capability.auth.service.RouterCheck;
import cn.daxpay.open.platform.capability.auth.util.IgnoreAuthUtil;
import cn.daxpay.open.platform.capability.auth.util.SecurityUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;

import java.util.Objects;

/// # 注解方式过滤
///
@Component
public class IgnoreAnnotationRouterCheck implements RouterCheck {

    @Override
    public int sortNo() {
        return Integer.MIN_VALUE;
    }

    @Override
    public boolean check(Object handler) {
        if (handler instanceof HandlerMethod handlerMethod) {
            // 免鉴权注解解析统一由 IgnoreAuthUtil 提供(方法优先, 其次类)
            return this.ignoreAuth(IgnoreAuthUtil.findIgnoreAuth(handlerMethod));
        }
        return false;
    }

    /// 忽略鉴权注解处理
    private boolean ignoreAuth(IgnoreAuth ignoreAuth) {
        if (Objects.isNull(ignoreAuth)) {
            return false;
        }
        // 只校验登录状态
        if (ignoreAuth.login()) {
            return SecurityUtil.getCurrentUser().isPresent();
        }
        return true;
    }

}
