package cn.daxpay.open.platform.iam.service.social.scan;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

/// # 公众号扫码绑定票据存储
///
/// PC 扫码跨设备绑定的票据生命周期管理, 与
/// [cn.daxpay.open.platform.iam.auth.service.email.EmailCodeService] 同模式:
/// ticket 持有绑定上下文(待绑定用户/身份域/平台), 供 PC 轮询绑定结果;
/// state 为 OAuth2 回调换取 ticket 的一次性映射(读取即删除, 防重放).
/// 票据与映射均为 UUID 随机值, 全流程 5 分钟过期.
@Service
@RequiredArgsConstructor
public class SocialBindScanStore {

    /// 票据上下文前缀(键为 ticket)
    public static final String TICKET_PREFIX = "iam:social:bind:scan:";

    /// state 到 ticket 的一次性映射前缀(键为 OAuth2 state)
    public static final String STATE_PREFIX = "iam:social:bind:scan:state:";

    /// 票据/映射过期时间(覆盖 PC 生成二维码到手机完成授权的全流程)
    private static final Duration EXPIRE = Duration.ofMinutes(5);

    /// 等待扫码授权
    public static final String STATUS_WAITING = "waiting";

    /// 已扫码(手机端打开 H5 发起页, 尚未确认授权), PC 端凭此展示"扫码成功待操作"中间态
    public static final String STATUS_SCANNED = "scanned";

    /// 授权并绑定完成
    public static final String STATUS_SUCCESS = "success";

    /// 手机端用户在确认页点击取消, 拒绝本次绑定
    public static final String STATUS_CANCELLED = "cancelled";

    /// 内部提交阶段，原子取得绑定资格后才可落库；对外仍显示已扫码
    public static final String STATUS_BINDING = "binding";

    public static final String STATUS_FAILED = "failed";

    /// 仅允许指定前态变更，防止迟到的扫码、取消或授权响应覆盖终态或复活过期票据。
    /// Lua 只读取状态，原样写入 Java 序列化的 JSON，避免大整数用户 ID 丢精度。
    private static final DefaultRedisScript<Long> TRANSITION = new DefaultRedisScript<>("""
        local raw = redis.call('GET', KEYS[1])
        if not raw then return 0 end
        local status = cjson.decode(raw).status
        if status ~= ARGV[1] and status ~= ARGV[2] then return 0 end
        redis.call('SET', KEYS[1], ARGV[3], 'EX', ARGV[4])
        return 1
        """, Long.class);

    private final StringRedisTemplate stringRedisTemplate;

    /// 票据上下文(userId 待绑定用户 / clientCode 身份域 / source 平台 / status 绑定状态)
    @Data
    @Accessors(chain = true)
    public static class BindScanContext {

        private Long userId;

        private String clientCode;

        private String source;

        private String status;

        /// 仅保存可公开展示的消息键，轮询时按 PC 端语言翻译
        private String failReasonKey;
    }

    /// 新建 waiting 状态票据(5 分钟过期)
    public void saveWaiting(String ticket, Long userId, String clientCode, String source) {
        BindScanContext context = new BindScanContext()
            .setUserId(userId)
            .setClientCode(clientCode)
            .setSource(source)
            .setStatus(STATUS_WAITING);
        stringRedisTemplate.opsForValue().set(TICKET_PREFIX + ticket, JSONUtil.toJsonStr(context), EXPIRE);
    }

    /// 查询票据上下文(不存在或过期返回 null)
    public BindScanContext get(String ticket) {
        if (StrUtil.isBlank(ticket)) {
            return null;
        }
        String json = stringRedisTemplate.opsForValue().get(TICKET_PREFIX + ticket);
        return Objects.isNull(json) ? null : JSONUtil.toBean(json, BindScanContext.class);
    }

    /// 标记已扫码(手机端打开 H5 发起页, 仅 waiting 状态迁入, 终态不回退;
    /// TTL 重置 5 分钟, 用户已扫码后不应在确认操作中途过期)
    public void markScanned(String ticket, BindScanContext context) {
        transition(ticket, context, STATUS_WAITING, STATUS_WAITING, STATUS_SCANNED);
    }

    /// 授权返回后再次确认未被取消、未过期，多个授权回调仅允许一个执行绑定
    public boolean beginBinding(String ticket, BindScanContext context) {
        return transition(ticket, context, STATUS_WAITING, STATUS_SCANNED, STATUS_BINDING);
    }

    /// 失败仅能结束当前阶段；其他并行授权不能覆盖已经开始落库的请求
    public void markFailed(String ticket, BindScanContext context, String reasonKey) {
        context.setFailReasonKey(reasonKey);
        if (STATUS_BINDING.equals(context.getStatus())) {
            transition(ticket, context, STATUS_BINDING, STATUS_BINDING, STATUS_FAILED);
        } else {
            transition(ticket, context, STATUS_WAITING, STATUS_SCANNED, STATUS_FAILED);
        }
    }

    /// 标记绑定成功(TTL 重置 5 分钟, 保留 PC 轮询读取窗口)
    public void markSuccess(String ticket, BindScanContext context) {
        transition(ticket, context, STATUS_BINDING, STATUS_BINDING, STATUS_SUCCESS);
    }

    /// 标记已取消(手机端确认页拒绝本次绑定, PC 轮询到该状态后停止轮询)
    public void markCancelled(String ticket, BindScanContext context) {
        transition(ticket, context, STATUS_WAITING, STATUS_SCANNED, STATUS_CANCELLED);
    }

    private boolean transition(String ticket, BindScanContext context, String from, String alternative, String next) {
        String previous = context.getStatus();
        context.setStatus(next);
        Long changed = stringRedisTemplate.execute(TRANSITION, List.of(TICKET_PREFIX + ticket),
                from, alternative, JSONUtil.toJsonStr(context), Long.toString(EXPIRE.toSeconds()));
        if (!Long.valueOf(1).equals(changed)) {
            context.setStatus(previous);
            return false;
        }
        return true;
    }

    /// 保存 state 到 ticket 的一次性映射(5 分钟过期)
    public void saveState(String state, String ticket) {
        stringRedisTemplate.opsForValue().set(STATE_PREFIX + state, ticket, EXPIRE);
    }

    /// 消费 state 映射换取 ticket(读取即删除, 一次性使用防重放)
    public String consumeTicketByState(String state) {
        if (StrUtil.isBlank(state)) {
            return null;
        }
        return stringRedisTemplate.opsForValue().getAndDelete(STATE_PREFIX + state);
    }
}
