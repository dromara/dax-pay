package cn.daxpay.open.platform.iam.service.session;

import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.platform.iam.auth.service.IamSecurityConfigService;
import cn.daxpay.open.platform.iam.code.LoginLockStatusEnum;
import cn.daxpay.open.platform.iam.param.session.LoginLockQuery;
import cn.daxpay.open.platform.iam.param.session.LoginSecurityQuery;
import cn.daxpay.open.platform.iam.param.session.OnlineUserQuery;
import cn.daxpay.open.platform.iam.result.session.LoginLockResult;
import cn.daxpay.open.platform.iam.result.session.LoginSecurityPageResult;
import cn.daxpay.open.platform.iam.result.session.LoginSecurityResult;
import cn.daxpay.open.platform.iam.result.session.OnlineUserResult;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/// # 用户会话服务
///
/// 系统监控"用户会话"页面数据源: 以用户为维度合并在线会话(Redis)与登录安全记录(DB),
/// 一行同时展示在线状态与锁定/计数状态。两侧状态相互独立, 同一账号可同时"在线 + 锁定中"(另一端登录失败)。
@Slf4j
@Service
@RequiredArgsConstructor
public class LoginSecurityService {

    private final OnlineUserService onlineUserService;

    private final LoginLockService loginLockService;

    private final IamSecurityConfigService iamSecurityConfigService;

    /// 分页查询用户会话台账(在线会话与登录安全合并)
    public LoginSecurityPageResult page(PageParam pageParam, LoginSecurityQuery query) {
        OnlineUserQuery onlineQuery = new OnlineUserQuery()
                .setUsername(query.getUsername())
                .setAccount(query.getAccount())
                .setClientCode(query.getClientCode());
        LoginLockQuery lockQuery = new LoginLockQuery()
                .setUsername(query.getUsername())
                .setAccount(query.getAccount())
                .setClientCode(query.getClientCode());

        // 以用户ID归并两侧数据: 先放有安全事件的记录(含离线用户), 再用在线会话补齐在线字段
        Map<String, LoginSecurityResult> merged = new LinkedHashMap<>();
        for (LoginLockResult lock : loginLockService.queryList(lockQuery)) {
            merged.put(lock.getId(), new LoginSecurityResult()
                    .setUserId(lock.getId())
                    .setUsername(lock.getUsername())
                    .setAccount(lock.getAccount())
                    .setClientCode(lock.getClientCode())
                    .setOnline(false)
                    .setAdmin(false)
                    .setStatus(lock.getStatus())
                    .setPasswordErrorCount(lock.getPasswordErrorCount())
                    .setLockTime(lock.getLockTime())
                    .setRemainingMinutes(lock.getRemainingMinutes())
                    .setLastFailureTime(lock.getLastFailureTime()));
        }
        for (OnlineUserResult online : onlineUserService.queryList(onlineQuery)) {
            String userId = String.valueOf(online.getUserId());
            LoginSecurityResult row = merged.get(userId);
            if (row == null) {
                // 仅在线、无安全事件的账号
                row = new LoginSecurityResult()
                        .setUserId(userId)
                        .setUsername(online.getUsername())
                        .setAccount(online.getAccount())
                        .setClientCode(online.getClientCode())
                        .setStatus("normal");
                merged.put(userId, row);
            }
            // 在线字段始终以会话为准
            row.setOnline(true)
                    .setSessionId(online.getSessionId())
                    .setTerminal(online.getTerminal())
                    .setLoginTime(online.getLoginTime())
                    .setAdmin(online.getAdmin());
        }

        // 按状态筛选(合并后统一过滤, 在线/离线与安全状态各自独立)
        List<LoginSecurityResult> results = merged.values().stream()
                .filter(row -> this.matchStatus(row, query.getStatus()))
                .sorted(this.buildComparator())
                .toList();

        // 内存分页
        int total = results.size();
        int start = (pageParam.getCurrent() - 1) * pageParam.getSize();
        int end = Math.min(start + pageParam.getSize(), total);
        List<LoginSecurityResult> pageResults = start < total
                ? new ArrayList<>(results.subList(start, end))
                : new ArrayList<>();

        boolean lockoutEnabled = Boolean.TRUE.equals(iamSecurityConfigService.getLoginSecurity().getLockoutEnabled());
        return new LoginSecurityPageResult()
                .setLockoutEnabled(lockoutEnabled)
                .setPage(new PageResult<LoginSecurityResult>()
                        .setRecords(pageResults)
                        .setCurrent(pageParam.getCurrent())
                        .setSize(pageParam.getSize())
                        .setTotal((long) total));
    }

    /// 强制用户下线(踢该账号全部会话)
    public void kickout(String sessionId) {
        onlineUserService.kickout(sessionId);
    }

    /// 批量强制用户下线
    public void kickoutBatch(List<String> sessionIds) {
        onlineUserService.kickoutBatch(sessionIds);
    }

    /// 解锁用户登录锁定(清除锁定结束时间与失败计数)
    public void unlock(Long userId) {
        loginLockService.unlock(userId);
    }

    /// 状态筛选: online/offline 匹配在线字段, locked/counting/expired 匹配安全状态, 空值不过滤
    private boolean matchStatus(LoginSecurityResult row, String status) {
        if (StrUtil.isBlank(status)) {
            return true;
        }
        return switch (status) {
            case "online" -> Boolean.TRUE.equals(row.getOnline());
            case "offline" -> !Boolean.TRUE.equals(row.getOnline());
            default -> status.equals(row.getStatus());
        };
    }

    /// 排序: 锁定中 > 计数中 > 在线 > 已到期 > 其余; 同组按最近失败/登录时间倒序
    private Comparator<LoginSecurityResult> buildComparator() {
        return Comparator
                .comparingInt(this::statusWeight)
                .thenComparing(LoginSecurityResult::getLastFailureTime,
                        Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(LoginSecurityResult::getLoginTime,
                        Comparator.nullsLast(Comparator.reverseOrder()));
    }

    /// 状态优先级权重(问题账号排前面)
    private int statusWeight(LoginSecurityResult row) {
        if (LoginLockStatusEnum.LOCKED.getCode().equals(row.getStatus())) {
            return 0;
        }
        if (LoginLockStatusEnum.COUNTING.getCode().equals(row.getStatus())) {
            return 1;
        }
        if (Boolean.TRUE.equals(row.getOnline()) && "normal".equals(row.getStatus())) {
            return 2;
        }
        if (LoginLockStatusEnum.EXPIRED.getCode().equals(row.getStatus())) {
            return 3;
        }
        return 4;
    }
}
