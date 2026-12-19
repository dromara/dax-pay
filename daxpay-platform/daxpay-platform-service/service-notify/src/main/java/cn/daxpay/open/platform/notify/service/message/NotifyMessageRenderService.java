package cn.daxpay.open.platform.notify.service.message;

import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.daxpay.open.platform.notify.enums.NotifySeverityEnum;
import cn.daxpay.open.platform.notify.enums.message.NotifyEventEnum;
import cn.daxpay.open.platform.notify.param.message.NotifyMessagePayload;
import cn.daxpay.open.platform.notify.param.message.NotifyMessageSendParam;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/// 站内消息渲染服务(事件 + 变量 -> 标题/正文/跳转)
///
/// 变量占位符为命名形式 `{xxx}`: 变量缺失时保留原占位符并记告警, 不抛异常,
/// 避免因为业务侧少传一个变量就让整条通知丢失(通知不该反压业务主链路).
@Slf4j
@Service
public class NotifyMessageRenderService {

    /// 命名占位符: {mchName} / {reason} 等
    private static final Pattern PLACEHOLDER = Pattern.compile("\\{([a-zA-Z0-9_]+)}");

    /// 标题字段长度上限(与 notify_message.title 列宽一致)
    private static final int MAX_TITLE_LENGTH = 128;

    /// 正文字段长度上限(留出余量, 列宽 1024)
    private static final int MAX_CONTENT_LENGTH = 1000;

    /// 手工发送的业务类型标记(通知中心"手工通知"分类与用户通知列表按此过滤)
    private static final String BIZ_TYPE_MANUAL = "manual";

    /// 手工发送的来源标记(与事件驱动的 payment/device 等来源区分)
    private static final String SOURCE_MANUAL = "manual";

    /// 渲染投递载荷
    ///
    /// 两种来源共用同一渲染入口: ①事件驱动(event 非空, 文案/级别/跳转取自事件目录)
    /// ②手工发送(event 为空, 文案全部来自 titleOverride/contentOverride, 级别取 levelOverride).
    /// 手工发送不做幂等(dedupBase 为空): 同一个人可以被连发两条相同内容, 这是操作语义而非重放.
    /// @param param 业务侧发送参数
    /// @param clientCode 收件人端编码(决定跳转路径)
    /// @param mchNo 归属商户号(可为空)
    public NotifyMessagePayload render(NotifyMessageSendParam param, String clientCode, String mchNo) {
        NotifyEventEnum event = param.getEvent();
        Map<String, Object> vars = param.getVars();
        String title = StrUtil.isNotBlank(param.getTitleOverride())
            ? param.getTitleOverride()
            : fill(this.resolveTemplate(event == null ? null : event.getTitleI18nKey(),
                event == null ? null : event.getTitleTemplate()), vars);
        String content = StrUtil.isNotBlank(param.getContentOverride())
            ? param.getContentOverride()
            : fill(this.resolveTemplate(event == null ? null : event.getContentI18nKey(),
                event == null ? null : event.getContentTemplate()), vars);
        String link = StrUtil.isNotBlank(param.getLinkOverride())
            ? param.getLinkOverride()
            : (event == null ? null : event.selectLink(clientCode));
        return new NotifyMessagePayload()
            .setBizType(resolveBizType(event, param))
            .setBizNo(param.getBizNo())
            .setBizId(param.getBizId())
            .setTitle(StrUtil.subPre(title, MAX_TITLE_LENGTH))
            .setContent(StrUtil.subPre(content, MAX_CONTENT_LENGTH))
            .setLink(link)
            .setLevel(resolveLevel(event, param))
            .setSource(event == null ? SOURCE_MANUAL : event.getSource())
            .setClientCode(clientCode)
            .setMchNo(mchNo)
            .setDedupBase(event == null ? null : buildDedupBase(event, param, mchNo))
            .setAggregate(event != null && event.getAggregateMinutes() > 0)
            .setSenderId(param.getSenderId())
            .setSenderClient(param.getSenderClient());
    }

    /// 解析文案模板: 事件声明了国际化 key 时按当前语言取模板, 缺词条回退事件中文模板
    ///
    /// 模板内保留命名占位符 `{xxx}`, 由 [#fill] 替换; 故取词条时用原文读取(不经 MessageFormat).
    private String resolveTemplate(String i18nKey, String fallbackTemplate) {
        if (StrUtil.isNotBlank(i18nKey)) {
            String message = I18nUtil.getRaw(i18nKey);
            if (StrUtil.isNotBlank(message) && !message.equals(i18nKey)) {
                return message;
            }
        }
        return fallbackTemplate;
    }

    /// 业务类型: 事件码优先, 无事件时取覆盖值, 兜底手工标记
    private String resolveBizType(NotifyEventEnum event, NotifyMessageSendParam param) {
        if (event != null) {
            return event.getCode();
        }
        return StrUtil.blankToDefault(param.getBizTypeOverride(), BIZ_TYPE_MANUAL);
    }

    /// 消息级别: 事件默认优先, 无事件时取覆盖值, 兜底普通
    private String resolveLevel(NotifyEventEnum event, NotifyMessageSendParam param) {
        if (event != null) {
            return event.getSeverity().getCode();
        }
        return StrUtil.blankToDefault(param.getLevelOverride(), NotifySeverityEnum.normal.getCode());
    }

    /// 替换模板中的命名占位符
    ///
    /// 变量值为空时按空串渲染(避免段落里露出 {reason} 这类痕迹), 变量整体缺失时保留占位符并告警.
    private String fill(String template, Map<String, Object> vars) {
        if (StrUtil.isBlank(template)) {
            return "";
        }
        if (vars == null || vars.isEmpty()) {
            return template;
        }
        Matcher matcher = PLACEHOLDER.matcher(template);
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            String key = matcher.group(1);
            if (!vars.containsKey(key)) {
                log.warn("通知模板变量缺失, 保留占位符: key={}", key);
                matcher.appendReplacement(sb, Matcher.quoteReplacement(matcher.group(0)));
                continue;
            }
            Object value = vars.get(key);
            String text = value == null ? "" : String.valueOf(value);
            matcher.appendReplacement(sb, Matcher.quoteReplacement(text));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    /// 构造幂等键前缀
    ///
    /// 普通事件按独立记录标识或业务单号幂等: 同一单据重复触发只投一次(通道回调重放/逐单同步重跑/定时任务重跑).
    /// 聚合事件按"主体 + 时间窗"幂等: 每个命中单号都不同的高频事件不能按单号去重,
    /// 否则等于没去重; 时间窗内落一行并累加 biz_count.
    private String buildDedupBase(NotifyEventEnum event, NotifyMessageSendParam param, String mchNo) {
        if (event.getAggregateMinutes() > 0) {
            String scope = StrUtil.blankToDefault(mchNo, "all");
            long window = System.currentTimeMillis() / (event.getAggregateMinutes() * 60_000L);
            return event.getCode() + ":" + scope + ":" + window;
        }
        // 记录 ID 已全局唯一，不再叠加最长 128 位业务单号，给 191 位幂等键保留收件人 ID 空间。
        String bizNo = StrUtil.blankToDefault(param.getDedupReference(), param.getBizNo());
        if (StrUtil.isBlank(bizNo)) {
            return null;
        }
        return event.getCode() + ":" + bizNo;
    }
}
