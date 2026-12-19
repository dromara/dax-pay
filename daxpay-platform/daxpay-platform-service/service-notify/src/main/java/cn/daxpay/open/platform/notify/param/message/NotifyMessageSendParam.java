package cn.daxpay.open.platform.notify.param.message;

import cn.daxpay.open.platform.notify.enums.message.NotifyEventEnum;
import cn.daxpay.open.platform.notify.enums.message.NotifyTargetTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/// 站内消息发送参数(业务侧入参)
///
/// 业务侧只描述"发生了什么": 事件码 + 目标主体 + 业务单号 + 文案变量;
/// 文案渲染、收件人展开、幂等与推送全部由通知服务与业务侧收件人解析器完成.
@Data
@Accessors(chain = true)
@Schema(title = "站内消息发送参数")
public class NotifyMessageSendParam {

    @Schema(description = "业务事件(决定默认收件人/级别/文案模板/跳转路径)")
    private NotifyEventEnum event;

    @Schema(description = "收件人类型(为空则取事件默认)")
    private NotifyTargetTypeEnum targetType;

    @Schema(description = "目标主体编号(商户号, 视收件人类型而定)")
    private String targetNo;

    @Schema(description = "指定收件人用户ID列表(收件人类型=USER 时使用)")
    private List<Long> targetUserIds;

    @Schema(description = "运营端权限码(收件人类型=ADMIN_PERM 时使用)")
    private String permCode;

    @Schema(description = "业务单号(幂等与反查用, 聚合事件可为空)")
    private String bizNo;

    /// 普通事件的独立去重标识，如留言记录 ID。仅用于幂等，不替换查询和跳转用的业务单号。
    private String dedupReference;

    @Schema(description = "业务主键ID")
    private Long bizId;

    @Schema(description = "文案变量(命名占位符 {xxx} 的取值)")
    private Map<String, Object> vars = new HashMap<>();

    @Schema(description = "跳转路径覆盖(为空则取事件按端的默认路径)")
    private String linkOverride;

    @Schema(description = "标题覆盖(为空则用事件模板渲染; 用于调用方已自行组织文案的场景)")
    private String titleOverride;

    @Schema(description = "正文覆盖(为空则用事件模板渲染)")
    private String contentOverride;

    @Schema(description = "级别覆盖(为空则取事件默认; 手工发送时用)")
    private String levelOverride;

    @Schema(description = "业务类型覆盖(为空时: 有事件取事件码, 无事件取 manual)")
    private String bizTypeOverride;

    @Schema(description = "发送人用户ID(为空表示系统自动事件; 手工发送时由端服务注入登录态)")
    private Long senderId;

    @Schema(description = "发送人端编码(admin运营; 为空表示系统自动)")
    private String senderClient;

    /// 创建指定事件的发送参数
    public static NotifyMessageSendParam of(NotifyEventEnum event) {
        return new NotifyMessageSendParam().setEvent(event);
    }

    /// 指定收件人主体
    public NotifyMessageSendParam target(NotifyTargetTypeEnum targetType, String targetNo) {
        this.targetType = targetType;
        this.targetNo = targetNo;
        return this;
    }

    /// 指定业务单
    public NotifyMessageSendParam biz(String bizNo, Long bizId) {
        this.bizNo = bizNo;
        this.bizId = bizId;
        return this;
    }

    /// 追加一个文案变量(值为空时按空串渲染, 不保留占位符)
    public NotifyMessageSendParam var(String key, Object value) {
        this.vars.put(key, value);
        return this;
    }

    /// 实际生效的收件人类型(未显式指定时取事件默认值; 手工发送无事件时返回 null 由调用方校验)
    public NotifyTargetTypeEnum resolveTargetType() {
        if (targetType != null) {
            return targetType;
        }
        return event == null ? null : event.getTargetType();
    }
}
