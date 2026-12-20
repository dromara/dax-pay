package cn.daxpay.open.payment.trade.notice.transport;

import cn.daxpay.open.payment.trade.notice.entity.MchNoticeTask;
import cn.daxpay.open.payment.trade.notice.payload.NoticeEnvelope;
import cn.daxpay.open.platform.core.enums.pay.notice.NoticeTransportEnum;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;

/// # HTTP 传输发送器
///
/// 复用全局 [RestClient](Apache HC5 连接池 + OTel traceparent 透传, 超时/池参数见
/// `daxpay.platform.common.spring.rest.*`), 按 [NoticeEnvelope].method 投递 (POST JSON / GET)。
/// ACK 规则: HTTP 2xx 且 body trim 后忽略大小写等于 SUCCESS。
/// system 与 easy_pay 两种报文格式共用本发送器。
///
/// 安全口径: 发送前经 [NotifyUrlGuard] 校验目标地址(允许公网、内网与环回, 仅显式关闭环回放行时拦截;
/// 拒绝 0/8、169.254/16、组播与保留段等危险地址族);
/// 重定向由全局 HttpClient 的 `disableRedirectHandling()` 关闭(见 `RestClientConfiguration#httpClient`),
/// 目标返回 3xx 时即按非 2xx 判失败, 不会跟随到未经校验的地址;
/// 响应体在 exchange 回调里用 [InputStream] 保留前 2048 字节并探测截断，剩余部分随响应关闭丢弃(受响应超时约束),
/// 错误摘要只落状态码, 目标响应原文另存 [NoticeSendResult#responseExcerpt] 供各端按身份域裁剪展示
@Slf4j
@Component
public class HttpTransportSender implements NoticeTransportSender {

    /// 目标响应体最大读取字节数(仅用于排查, 防恶意大响应耗尽内存)
    private static final int MAX_RESPONSE_BYTES = 2048;

    /// 结果中携带的响应体摘要最大字符数
    private static final int RESPONSE_EXCERPT_LENGTH = 300;

    private final RestClient restClient;

    /// 是否放行环回地址(默认放行: 自建部署的通知接收方常与平台同机, 本地联调也走 127.0.0.1;
    /// 显式配置 false 可拦截 127.0.0.0/8 与 ::1)
    private final boolean allowLoopback;

    public HttpTransportSender(RestClient restClient,
                               @Value("${daxpay.notice.allow-loopback:true}") boolean allowLoopback) {
        this.restClient = restClient;
        this.allowLoopback = allowLoopback;
    }

    @Override
    public String transport() {
        return NoticeTransportEnum.HTTP.getCode();
    }

    @Override
    public NoticeSendResult send(MchNoticeTask task, NoticeEnvelope envelope) {
        NoticeSendResult result = new NoticeSendResult();
        result.setRequestDigest(envelope.getRequestDigest());
        // 发送前 SSRF 守卫: 目标地址非法直接判失败, 不再发起请求
        try {
            NotifyUrlGuard.check(envelope.getUrl(), allowLoopback);
        } catch (Exception e) {
            log.warn("HTTP 通知地址未通过安全校验, taskId={}, bizNo={}, url={}, reason={}",
                    task.getId(), task.getBizNo(), task.getUrl(), e.getMessage());
            return result.setSuccess(false).setErrorMsg(e.getMessage());
        }
        try {
            // exchange 手动取状态码与响应体, 非 2xx 不抛异常, 统一交给 ACK 判定;
            // URI.create 显式传完整地址, 跳过 RestClient 的 URI 模板解析(避免回调地址中特殊字符被误展开)
            RestClient.RequestHeadersSpec<?> spec;
            if ("GET".equalsIgnoreCase(envelope.getMethod())) {
                spec = restClient.get().uri(URI.create(envelope.getUrl()));
            } else {
                spec = restClient.post().uri(URI.create(envelope.getUrl())).body(envelope.getBody());
            }
            return spec.exchange((req, resp) -> {
                // 响应由 RestClient 在回调结束后关闭。
                try (InputStream bodyStream = resp.getBody()) {
                    return readResponse(result, resp.getStatusCode().value(), bodyStream);
                }
            });
        } catch (Exception e) {
            log.error("HTTP 通知发送失败, taskId={}, bizNo={}, url={}",
                    task.getId(), task.getBizNo(), task.getUrl(), e);
            return result.setSuccess(false)
                    .setErrorMsg(e.getMessage());
        }
    }

    /// 限读响应体，多探测一个字节，截断后的前缀不能作为成功应答。
    static NoticeSendResult readResponse(NoticeSendResult result, int httpStatus, InputStream stream) throws IOException {
        byte[] bytes = stream == null ? new byte[0] : stream.readNBytes(MAX_RESPONSE_BYTES + 1);
        String body = new String(bytes, 0, Math.min(bytes.length, MAX_RESPONSE_BYTES), StandardCharsets.UTF_8);
        result.setHttpStatus(httpStatus);
        boolean ack = httpStatus >= 200 && httpStatus < 300 && bytes.length <= MAX_RESPONSE_BYTES
                && StrUtil.equalsIgnoreCase(StrUtil.trim(body), "SUCCESS");
        result.setSuccess(ack);
        if (!ack) {
            // 错误摘要只放状态码, 目标响应原文另存 responseExcerpt, 由各端按身份域裁剪展示
            result.setErrorMsg("httpStatus=" + httpStatus + ", 响应体已隐藏");
            result.setResponseExcerpt(StrUtil.sub(body, 0, RESPONSE_EXCERPT_LENGTH));
        }
        return result;
    }
}
