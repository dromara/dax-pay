package cn.daxpay.open.platform.capability.auth.handler;

import cn.daxpay.open.platform.common.spring.util.WebServletUtil;
import cn.daxpay.open.platform.capability.auth.exception.RouterCheckException;
import cn.daxpay.open.platform.capability.auth.service.AccessPolicy;
import cn.daxpay.open.platform.capability.auth.service.RouterCheck;
import cn.daxpay.open.platform.capability.auth.util.IgnoreAuthUtil;
import cn.daxpay.open.platform.capability.auth.util.SecurityUtil;
import cn.dev33.satoken.fun.SaFunction;
import cn.dev33.satoken.router.SaRouter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;

import java.util.Comparator;
import java.util.List;

/// # 路由鉴权统一分发
///
/// 规则: **任一 [RouterCheck] 通过就放行; 全都不通过再拒绝**。
/// - 启动时按 sortNo 升序收集全部 RouterCheck 实现。
/// - 请求进入时:
///   1. 公开端点([IgnoreAuth] 且 login=false, 如登录/登出/登录页配置)跳过访问策略, 不受残留凭证影响;
///   2. 其他已登录用户依次执行 [AccessPolicy](如身份域一致性/密码过期强制改密), 不通过即抛异常阻断;
///   3. 再遍历 RouterCheck, 任意一个返回 true 即调用 SaRouter.stop() 放行。
/// - 全部未命中:
///   - 未登录 → SecurityUtil.getUserId() 抛 NotLoginException
///   - 已登录 → 记 WARN 并抛 RouterCheckException(403 无权限)
/// - 非 [HandlerMethod] 的处理器(静态资源、未映射路径)直接放行, 交由 MVC 返回 404, 不参与鉴权。
///
/// SaRouter.stop() 只结束 Sa-Token 鉴权阶段, 不终止整个过滤器链。
///
/// @see cn.daxpay.open.platform.capability.auth.service.RouterCheck
/// @see cn.daxpay.open.platform.capability.auth.service.AccessPolicy
@Slf4j
@Component
@RequiredArgsConstructor
public class SaRouteHandler implements InitializingBean {

    private final List<RouterCheck> routerChecks;

    private final List<AccessPolicy> accessPolicies;

    @Override
    public void afterPropertiesSet() {
        // 排序
        routerChecks.sort(Comparator.comparing(RouterCheck::sortNo));
    }

    /// 路由检查处理方法
    ///
    /// @param handler Sa-Token 传入的路由处理上下文
    public SaFunction check(Object handler) {
        return () -> {
            // 非控制器处理器(静态资源/未映射路径由 ResourceHttpRequestHandler 兜底)不参与注解鉴权,
            // 否则任何不存在的路径都会被判成"已登录无权限"(403), 掩盖真实的 404
            if (!(handler instanceof HandlerMethod handlerMethod)) {
                return;
            }
            String path = WebServletUtil.getPath();
            // 公开端点(免鉴权且不要求登录)不执行访问策略:
            // 登录页/登录/登出等匿名端点不能被请求里残留的其他身份域凭证阻断
            // (同一 host 下不同端口写入的 Accesstoken Cookie 对匿名端点同样可见,
            //  被识别为"已登录"后与端点声明的身份域冲突会抛 10401, 导致登录链路自锁)
            if (!IgnoreAuthUtil.isPublicEndpoint(handlerMethod)) {
                // 已登录用户: 执行访问策略(如身份域一致性/密码过期强制改密), 不通过则抛异常阻断
                SecurityUtil.getCurrentUser().ifPresent(user -> {
                    for (AccessPolicy policy : accessPolicies) {
                        policy.check(WebServletUtil.getRequest(), user);
                    }
                });
            }
            // 遍历所有 RouterCheck，命中即放行（按 sortNo 顺序执行）
            for (RouterCheck routerCheck : routerChecks) {
                if (routerCheck.check(handler)) {
                    log.debug("路由鉴权命中: {} -> {}", path, routerCheck.getClass().getSimpleName());
                    SaRouter.stop();
                    return;
                }
            }
            // 全部未命中：判断未登录 vs 无权限
            if (SecurityUtil.notLogin()) {
                log.debug("路由鉴权未命中（未登录）: {}", path);
                SecurityUtil.getUserId(); // 触发 NotLoginException
            }
            // 已登录但无权限
            log.warn("路由鉴权未命中（已登录无权限）: {}，已检查 {} 个 RouterCheck", path, routerChecks.size());
            throw new RouterCheckException();
        };
    }
}
