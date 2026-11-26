package cn.daxpay.open.platform.common.spring.util;

import cn.hutool.core.util.StrUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.experimental.UtilityClass;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Optional;

/// # web服务器工具类
///
@UtilityClass
public class WebServletUtil {

    /// 获取http请求
    public HttpServletRequest getRequest() {
        return Optional.ofNullable(getRequestAttributes()).map(ServletRequestAttributes::getRequest).orElse(null);
    }

    /// 获取请求类型
    public String getMethod() {
        return Optional.ofNullable(getRequest()).map(HttpServletRequest::getMethod).orElse(null);
    }

    /// 获取请求路径
    public String getPath() {
        return Optional.ofNullable(getRequest()).map(HttpServletRequest::getRequestURI).orElse(null);
    }

    /// 获取参数
    public String getParameter(String name) {
        return Optional.ofNullable(getRequest()).map(o -> o.getParameter(name)).orElse(null);
    }

    /// 获取客户端IP地址
    ///
    /// 只信任自家反向代理追加的那一段: 面板 nginx 模板用 `$remote_addr` 覆盖 `X-Forwarded-For`(新模板),
    /// 或用 `$proxy_add_x_forwarded_for` 在末尾追加(旧模板), 两种形态下**最后一段**都是真实客户端地址;
    /// 请求方自带的前置段可任意伪造, 一律不取(因此不再委托 hutool 取首段)。
    /// 无 X-Forwarded-For 时回落 X-Real-IP, 再回落 remoteAddr。
    /// 非 web 请求线程(如 MQ 消费者/定时任务)返回 null
    public String getClientIp() {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return null;
        }
        String forwarded = request.getHeader("X-Forwarded-For");
        if (StrUtil.isNotBlank(forwarded)) {
            String[] parts = forwarded.split(",");
            // 从后往前取: 最后一段由自家代理写入, 前面的段不可信
            for (int i = parts.length - 1; i >= 0; i--) {
                String ip = parts[i].trim();
                if (StrUtil.isNotBlank(ip) && !"unknown".equalsIgnoreCase(ip)) {
                    return ip;
                }
            }
        }
        String realIp = request.getHeader("X-Real-IP");
        if (StrUtil.isNotBlank(realIp) && !"unknown".equalsIgnoreCase(realIp.trim())) {
            return realIp.trim();
        }
        return request.getRemoteAddr();
    }

    /// 获取http响应
    public HttpServletResponse getResponse() {
        return Optional.ofNullable(getRequestAttributes()).map(ServletRequestAttributes::getResponse).orElse(null);
    }

    /// 获取RequestAttributes
    public ServletRequestAttributes getRequestAttributes() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        return attributes instanceof ServletRequestAttributes servletRequestAttributes
                ? servletRequestAttributes
                : null;
    }

}
