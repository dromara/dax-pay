package cn.daxpay.open.platform.iam.service.user;

import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.exception.BizException;
import cn.daxpay.open.platform.iam.auth.service.IamSecurityConfigService;
import cn.daxpay.open.platform.iam.auth.service.LoginRetryService;
import cn.daxpay.open.platform.iam.auth.service.PasswordDecryptService;
import cn.daxpay.open.platform.iam.auth.service.PasswordPolicyService;
import cn.daxpay.open.platform.iam.auth.service.email.UserEmailService;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.platform.iam.code.UserStatusEnum;
import cn.daxpay.open.platform.iam.convert.user.UserConvert;
import cn.daxpay.open.platform.iam.dao.role.RoleManager;
import cn.daxpay.open.platform.iam.dao.upms.UserRoleManager;
import cn.daxpay.open.platform.iam.dao.user.UserExpandInfoManager;
import cn.daxpay.open.platform.iam.dao.user.UserInfoManager;
import cn.daxpay.open.platform.iam.dao.user.UserPasswordHistoryManager;
import cn.daxpay.open.platform.iam.dao.user.UserPasswordSecurityManager;
import cn.daxpay.open.platform.iam.entity.role.Role;
import cn.daxpay.open.platform.iam.entity.upms.UserRole;
import cn.daxpay.open.platform.iam.entity.user.UserExpandInfo;
import cn.daxpay.open.platform.iam.entity.user.UserInfo;
import cn.daxpay.open.platform.iam.entity.user.UserPasswordSecurity;
import cn.daxpay.open.platform.iam.exception.user.UserInfoNotExistsException;
import cn.daxpay.open.platform.iam.param.user.UserInfoParam;
import cn.daxpay.open.platform.iam.param.user.UserInfoQuery;
import cn.daxpay.open.platform.iam.result.user.UserOptionResult;
import cn.daxpay.open.platform.iam.result.user.UserPasswordResult;
import cn.daxpay.open.platform.iam.result.user.UserWholeInfoResult;
import cn.daxpay.open.platform.iam.service.session.OnlineUserService;
import cn.daxpay.open.platform.capability.auth.authentication.SubjectAdminGuardHook;
import cn.daxpay.open.platform.capability.auth.authentication.UserTerminateHook;
import cn.daxpay.open.platform.common.config.properties.PlatformStarterProperties;
import cn.daxpay.open.platform.core.enums.client.ClientEnum;
import cn.daxpay.open.platform.system.entity.config.platform.security.PlatformPasswordPolicyConfig;
import cn.daxpay.open.platform.iam.dao.passkey.UserPasskeyManager;
import cn.daxpay.open.platform.iam.dao.social.IamUserSocialManager;
import cn.daxpay.open.platform.iam.dao.twofactor.UserTwoFactorManager;
import cn.daxpay.open.platform.iam.entity.passkey.UserPasskey;
import cn.daxpay.open.platform.iam.entity.social.IamUserSocial;
import cn.daxpay.open.platform.iam.entity.twofactor.UserTwoFactor;
import cn.daxpay.open.platform.capability.file.service.PlatformFileService;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.daxpay.open.platform.common.mybatisplus.join.wrapper.DaxLambdaJoinWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import cn.daxpay.open.platform.core.code.CommonCode;

/// # 超级管理员操作类
///
@Slf4j
@Service
@RequiredArgsConstructor
public class UserAdminService {

    private final UserInfoManager userInfoManager;

    private final UserExpandInfoManager userExpandInfoManager;

    private final UserQueryService userQueryService;

    private final PlatformStarterProperties platformStarterProperties;

    private final PasswordPolicyService passwordPolicyService;

    private final UserPasswordSecurityManager passwordSecurityManager;

    private final IamSecurityConfigService iamSecurityConfigService;

    private final LoginRetryService loginRetryService;

    private final PasswordDecryptService passwordDecryptService;

    private final OnlineUserService onlineUserService;

    private final UserEmailService userEmailService;

    /// 主体管理员保护钩子(业务域 SPI, payment 侧提供实现)
    private final List<SubjectAdminGuardHook> subjectAdminGuardHooks;

    /// 用户注销挂靠钩子(业务域 SPI, payment 侧提供实现)
    private final List<UserTerminateHook> userTerminateHooks;

    private final UserRoleManager userRoleManager;

    private final RoleManager roleManager;

    // 用户注销级联清理: 三方绑定/通行密钥/两步验证/密码历史
    private final IamUserSocialManager iamUserSocialManager;
    private final UserPasskeyManager userPasskeyManager;
    private final UserTwoFactorManager userTwoFactorManager;
    private final UserPasswordHistoryManager userPasswordHistoryManager;

    // 头像附件本体删除(注销后 best-effort)
    private final PlatformFileService platformFileService;

    /// 分页查询（按终端过滤）
    public PageResult<UserWholeInfoResult> page(PageParam pageParam, UserInfoQuery query) {

        Page<UserWholeInfoResult> mpPage = MpUtil.getMpPage(pageParam);
        DaxLambdaJoinWrapper<UserInfo> wrapper = new DaxLambdaJoinWrapper<>();
        boolean showAdminInList = platformStarterProperties.getAuth().isEnableAdmin()
                && platformStarterProperties.getAuth().isAdminInList()
                && Objects.equals(ClientEnum.ADMIN.getCode(), query.getClientCode());
        wrapper.innerJoin(UserExpandInfo.class,UserExpandInfo::getId, UserInfo::getId)
                // 密码安全记录: 与用户主键一致, 无记录的历史用户左连接取空
                .leftJoin(UserPasswordSecurity.class, UserPasswordSecurity::getId, UserInfo::getId)
                .selectAll(UserInfo.class)
                .selectAll(UserExpandInfo.class)
                // 子表列显式 selectAs 取名(selectAll 会与本表 id 等重名列冲突)
                .selectAs(UserPasswordSecurity::getPasswordExpireTime, UserWholeInfoResult::getPasswordExpireTime)
                .selectAs(UserPasswordSecurity::getLastChangePasswordTime, UserWholeInfoResult::getLastChangePasswordTime)
                .selectAs(UserPasswordSecurity::getInitialPassword, UserWholeInfoResult::getInitialPassword)
                // 仅 ADMIN 端在内置超管能力开启后，才允许在列表中展示超管账号
                .eq(!showAdminInList, UserInfo::isAdministrator, false)
                // 按终端过滤
                .eq(StrUtil.isNotBlank(query.getClientCode()), UserInfo::getClientCode, query.getClientCode())
                // 按账号状态过滤
                .eq(StrUtil.isNotBlank(query.getStatus()), UserInfo::getStatus, query.getStatus())
                // 按名称模糊查询
                .like(StrUtil.isNotBlank(query.getName()), UserInfo::getName, query.getName())

                // 按账号模糊查询
                .like(StrUtil.isNotBlank(query.getAccount()), UserInfo::getAccount, query.getAccount())
                // 按邮箱模糊查询
                .like(StrUtil.isNotBlank(query.getEmail()), UserInfo::getEmail, query.getEmail());
        Page<UserWholeInfoResult> page = userInfoManager.selectJoinListPage(mpPage, UserWholeInfoResult.class, wrapper);
        // 批量回填角色(单角色模式: user_role→role 两段批量查, 避免逐行 N+1; 内置超管无角色, 回填为空)
        // roleName 存 i18nKey 由前端 $t 渲染, roleCode 兜底缺翻译场景
        List<UserWholeInfoResult> records = page.getRecords();
        if (!records.isEmpty()) {
            List<Long> userIds = records.stream().map(UserWholeInfoResult::getId).toList();
            Map<Long, Long> userRoleIdMap = userRoleManager.findAllByFields(UserRole::getUserId, userIds).stream()
                    .collect(Collectors.toMap(UserRole::getUserId, UserRole::getRoleId, (a, b) -> a));
            if (!userRoleIdMap.isEmpty()) {
                Map<Long, Role> roleMap = roleManager.findAllByIds(new HashSet<>(userRoleIdMap.values())).stream()
                        .collect(Collectors.toMap(Role::getId, r -> r));
                records.forEach(r -> {
                    Role role = roleMap.get(userRoleIdMap.get(r.getId()));
                    if (role != null) {
                        r.setRoleName(role.getI18nKey());
                        r.setRoleCode(role.getCode());
                    }
                });
            }
        }
        return new PageResult<UserWholeInfoResult>()
                .setRecords(page.getRecords())
                .setCurrent(page.getCurrent())
                .setSize(page.getSize())
                .setTotal(page.getTotal());
    }

    /// 用户下拉选项(远程搜索 / 按id回显)
    ///
    /// 供统一用户选择器使用: 关键字同时匹配名称/登录账号, 只查识别所需列, 密码/手机号/邮箱等敏感列不出库。
    /// ids 非空时按主键批量精确查询(忽略 keyword 与 clientCode, 不受 limit 限制, 最多 50 个), 供前端回显已选用户;
    /// 否则按身份域/状态过滤 + keyword 模糊 + limit(夹紧 1~50) 查询。
    /// 内置超管的可见性沿用与 [#page] 一致的超管能力开关口径, 但不限定身份域(见 [#showAdminInOptions])。
    /// 按主键倒序, 保证同批次内排序稳定; 返回 total 供前端展示匹配总数。
    public PageResult<UserOptionResult> options(String keyword, String clientCode, Boolean includeDisabled,
                                                List<String> ids, Integer limit) {
        LambdaQueryWrapper<UserInfo> wrapper = new LambdaQueryWrapper<>();
        // 只查识别所需列, 密码/手机号/邮箱等敏感列不出库
        wrapper.select(UserInfo::getId, UserInfo::getName, UserInfo::getAccount,
                UserInfo::getClientCode, UserInfo::getStatus);
        List<Long> idList = this.parseOptionIds(ids);
        if (!idList.isEmpty()) {
            wrapper.in(UserInfo::getId, idList)
                    .orderByDesc(UserInfo::getId);
            List<UserOptionResult> records = userInfoManager.findAll(wrapper).stream()
                    .map(this::toOption)
                    .toList();
            return new PageResult<UserOptionResult>()
                    .setRecords(records)
                    .setTotal(records.size())
                    .setSize(records.size())
                    .setCurrent(1);
        }
        // 关键字路径: 内置超管排除由超管能力开关决定(不限定身份域)
        wrapper.eq(!this.showAdminInOptions(), UserInfo::isAdministrator, false);
        wrapper.eq(StrUtil.isNotBlank(clientCode), UserInfo::getClientCode, clientCode)
                .eq(!Boolean.TRUE.equals(includeDisabled), UserInfo::getStatus, UserStatusEnum.NORMAL.getCode());
        String kw = StrUtil.trimToNull(keyword);
        if (kw != null) {
            wrapper.and(w -> w.like(UserInfo::getName, kw)
                    .or().like(UserInfo::getAccount, kw));
        }
        wrapper.orderByDesc(UserInfo::getId);
        int size = limit == null ? 20 : Math.min(Math.max(limit, 1), 50);
        Page<UserInfo> page = new Page<>(1, size);
        page.setSearchCount(true);
        userInfoManager.page(page, wrapper);
        List<UserOptionResult> records = page.getRecords().stream()
                .map(this::toOption)
                .toList();
        return new PageResult<UserOptionResult>()
                .setRecords(records)
                .setTotal(page.getTotal())
                .setSize(size)
                .setCurrent(1);
    }

    /// 内置超管是否可在下拉选项中出现(仅看超管能力两个开关, 不限定身份域)
    private boolean showAdminInOptions() {
        return platformStarterProperties.getAuth().isEnableAdmin()
                && platformStarterProperties.getAuth().isAdminInList();
    }

    /// 解析回显用主键列表: 空白/非数字项丢弃, 去重后最多保留 50 个
    private List<Long> parseOptionIds(List<String> ids) {
        if (CollUtil.isEmpty(ids)) {
            return List.of();
        }
        return ids.stream()
                .filter(id -> StrUtil.isNotBlank(id) && NumberUtil.isLong(id.trim()))
                .map(id -> Long.valueOf(id.trim()))
                .distinct()
                .limit(50)
                .toList();
    }

    /// 用户实体转下拉选项(id 转字符串防 JS 精度丢失)
    private UserOptionResult toOption(UserInfo user) {
        return new UserOptionResult()
                .setId(String.valueOf(user.getId()))
                .setName(user.getName())
                .setAccount(user.getAccount())
                .setClientCode(user.getClientCode())
                .setStatus(user.getStatus());
    }

    /// 查询用户详情(管理端展示用)
    ///
    /// 与 [UserQueryService#findById] 的差异: 额外带出登录信息与密码状态(到期时间/上次改密/是否初始密码),
    /// 供运营端详情抽屉展示; 登录与认证链路仍走轻量的用户查询, 不在热路径上增加子表读取。
    /// @param id 用户ID
    /// @return 用户完整信息
    public UserWholeInfoResult findDetail(Long id) {
        DaxLambdaJoinWrapper<UserInfo> wrapper = new DaxLambdaJoinWrapper<UserInfo>()
                .innerJoin(UserExpandInfo.class, UserExpandInfo::getId, UserInfo::getId)
                .leftJoin(UserPasswordSecurity.class, UserPasswordSecurity::getId, UserInfo::getId)
                .selectAll(UserInfo.class)
                .selectAll(UserExpandInfo.class)
                .selectAs(UserPasswordSecurity::getPasswordExpireTime, UserWholeInfoResult::getPasswordExpireTime)
                .selectAs(UserPasswordSecurity::getLastChangePasswordTime, UserWholeInfoResult::getLastChangePasswordTime)
                .selectAs(UserPasswordSecurity::getInitialPassword, UserWholeInfoResult::getInitialPassword)
                .eq(UserInfo::getId, id);
        UserWholeInfoResult result = userInfoManager.selectJoinOne(UserWholeInfoResult.class, wrapper);
        if (Objects.isNull(result)) {
            throw new UserInfoNotExistsException();
        }
        // 回填角色(单角色模型, 与分页同口径): roleName 存 i18nKey 由前端翻译, roleCode 兜底;
        // 内置超管无 user_role 记录, 两项保持为空
        UserRole userRole = userRoleManager.findOneByUser(id);
        if (Objects.nonNull(userRole)) {
            roleManager.findById(userRole.getRoleId()).ifPresent(role -> {
                result.setRoleName(role.getI18nKey());
                result.setRoleCode(role.getCode());
            });
        }
        return result;
    }

    /// 封禁用户
    ///
    /// 主体管理员(商户)不可封禁: 封禁会导致主体失管且其角色无法换绑他人, 统一在此拦截;
    /// 内置超管不可封禁: 登录链对超管跳过状态检查, 封禁不产生实际拦截、只会造成"显示封禁却能登录"的矛盾态;
    /// 封禁同时踢全部在线会话, 已有 token 立即失效, 不等会话自然过期
    @Transactional(rollbackFor = Exception.class)
    public void ban(Long userId) {
        this.checkNotSubjectAdmin(userId);
        this.checkNotAdministrator(userId, "error.iam.user.administratorBanDenied");
        userInfoManager.setUpStatus(userId, UserStatusEnum.BAN.getCode());
        this.kickoutAfterCommit(List.of(userId));
    }

    /// 批量封禁用户
    ///
    /// 语义同 [#ban]: 校验全部通过后才落库, 踢线同样覆盖全部目标用户
    @Transactional(rollbackFor = Exception.class)
    public void banBatch(List<Long> userIds) {
        userIds.forEach(userId -> {
            this.checkNotSubjectAdmin(userId);
            this.checkNotAdministrator(userId, "error.iam.user.administratorBanDenied");
        });
        userInfoManager.setUpStatusBatch(userIds, UserStatusEnum.BAN.getCode());
        this.kickoutAfterCommit(userIds);
    }

    /// 锁定用户
    ///
    /// 与封禁同口径: 主体管理员/内置超管不可锁定;
    /// 锁定同时踢全部在线会话, 解锁后用户重新登录
    @Transactional(rollbackFor = Exception.class)
    public void lock(Long userId) {
        this.checkNotSubjectAdmin(userId);
        this.checkNotAdministrator(userId, "error.iam.user.administratorLockDenied");
        userInfoManager.setUpStatus(userId, UserStatusEnum.LOCK.getCode());
        this.kickoutAfterCommit(List.of(userId));
    }

    /// 批量锁定用户
    ///
    /// 语义同 [#lock]: 校验全部通过后才落库, 踢线同样覆盖全部目标用户
    @Transactional(rollbackFor = Exception.class)
    public void lockBatch(List<Long> userIds) {
        userIds.forEach(userId -> {
            this.checkNotSubjectAdmin(userId);
            this.checkNotAdministrator(userId, "error.iam.user.administratorLockDenied");
        });
        userInfoManager.setUpStatusBatch(userIds, UserStatusEnum.LOCK.getCode());
        this.kickoutAfterCommit(userIds);
    }

    /// 校验目标用户不是内置超管, 是则拒绝
    ///
    /// 内置超管是装机种子账号, 仅保留重置密码一个运营操作(忘记密码的自救通道), 其余变更走 DB
    private void checkNotAdministrator(Long userId, String errorKey) {
        userInfoManager.findById(userId)
                .filter(UserInfo::isAdministrator)
                .ifPresent(user -> {
                    throw new BizException(CommonCode.FAIL_CODE, errorKey);
                });
    }

    /// 校验目标用户不是主体管理员, 是则拒绝(商户管理员固定不可封禁/锁定)
    private void checkNotSubjectAdmin(Long userId) {
        subjectAdminGuardHooks.forEach(hook -> {
            String subject = hook.findSubjectAdmin(userId);
            if (subject != null) {
                // 权限: 主体管理员不可封禁/锁定
                throw new BizException(CommonCode.FAIL_CODE, "error.iam.user.subjectAdminBanDenied", subject);
            }
        });
    }

    /// 注册事务提交后批量踢线回调
    ///
    /// 封禁/锁定共用: 状态落库与踢线同批生效, 已有 token 立即失效;
    /// 注册在 afterCommit 而非事务内执行, 避免事务回滚时误踢(与重置密码/注销同纪律)。
    private void kickoutAfterCommit(List<Long> userIds) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                userIds.forEach(onlineUserService::kickoutAllSessions);
            }
        });
    }

    /// 解锁用户
    ///
    /// 双清: 同时清除账号状态锁([UserInfo#getStatus] 置 NORMAL)与登录重试锁定
    /// (iam_user_password_security 的 lock_time/password_error_count, 见 [LoginRetryService#unlockAccount]),
    /// 管理员视角"解锁=全部解锁", 无需分辨两种锁; 商户端解锁委托本方法同样受益。
    @Transactional(rollbackFor = Exception.class)
    public void unlock(Long userId) {
        userInfoManager.setUpStatus(userId, UserStatusEnum.NORMAL.getCode());
        loginRetryService.unlockAccount(userId);
    }

    /// 批量解锁用户: 语义同 [#unlock], 双清两种锁
    ///
    /// 显式开事务: 自调用 [#unlock] 不经代理, 其方法上的 @Transactional 不生效,
    /// 外层无事务时整批部分失败会留下半解锁状态; 外层开事务后内层两步 UPDATE 原子生效。
    @Transactional(rollbackFor = Exception.class)
    public void unlockBatch(List<Long> userIds) {
        for (Long userId : userIds) {
            this.unlock(userId);
        }
    }

    /// 添加新用户（按身份域校验账号唯一性）
    ///
    @Transactional(rollbackFor = Exception.class)
    public UserPasswordResult add(UserInfoParam userInfoParam) {
        // 使用传入的身份域编码，未指定时默认为 admin
        String clientCode = StrUtil.isNotBlank(userInfoParam.getClientCode())
                ? userInfoParam.getClientCode()
                : ClientEnum.ADMIN.getCode();
        userInfoParam.setClientCode(clientCode);
        // 按终端校验账号唯一性
        if (userQueryService.existsAccountByClientCode(clientCode, userInfoParam.getAccount())) {
            // 权限: 该终端下账号已存在
            throw new BizException(CommonCode.FAIL_CODE, "error.iam.user.accountExistsInClient");
        }
        // 密码可选: 未传时生成随机密码, 传入时按 RSA 密文解密(兼容存量调用方)
        String password = StrUtil.isBlank(userInfoParam.getPassword())
                ? passwordPolicyService.generateSecurePassword()
                : passwordDecryptService.decryptPassword(userInfoParam.getPassword());
        passwordPolicyService.validatePassword(password);
        UserInfo userInfo = UserInfo.init(userInfoParam);
        userInfo.setAdministrator(false)
                .setStatus(UserStatusEnum.NORMAL.getCode());
        String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt());
        userInfo.setPassword(passwordHash);
        userInfoManager.save(userInfo);
        // 保存密码历史记录
        passwordPolicyService.savePasswordHistory(userInfo.getId(), passwordHash);
        // 初始化密码安全信息（设置初始密码标记和密码过期时间）
        OffsetDateTime passwordExpireTime = this.calculatePasswordExpireTime();
        passwordSecurityManager.initPasswordSecurity(userInfo.getId(), passwordExpireTime);
        // 扩展信息
        UserExpandInfo userExpandInfo = new UserExpandInfo()
                .setRegisterTime(OffsetDateTime.now(ZoneOffset.UTC));
        userExpandInfo.setId(userInfo.getId());
        userExpandInfoManager.save(userExpandInfo);
        // 返回账号与初始密码明文, 供管理员一次性复制转告用户
        return new UserPasswordResult()
                .setUserId(userInfo.getId())
                .setAccount(userInfo.getAccount())
                .setName(userInfo.getName())
                .setPassword(password);
    }

    /// 计算密码过期时间 (UTC)
    private OffsetDateTime calculatePasswordExpireTime() {
        PlatformPasswordPolicyConfig config = iamSecurityConfigService.getPasswordPolicy();
        Integer rotationDays = config.getRotationDays();
        if (Objects.isNull(rotationDays) || rotationDays <= 0) {
            return null;
        }
        return OffsetDateTime.now(ZoneOffset.UTC).plusDays(rotationDays);
    }

    /// 重置密码
    /// 密码统一由系统按密码策略随机生成, 不接受调用方指定, 响应中一次性返回明文供管理员转告用户
    /// @param userId 用户ID
    /// @return 含初始密码明文的结果, 供管理员一次性复制转告用户
    @Transactional(rollbackFor = Exception.class)
    public UserPasswordResult restartPassword(Long userId) {
        // 重置密码不支持指定, 恒走系统随机生成
        String plainPassword = passwordPolicyService.generateSecurePassword();
        // 验证密码历史
        passwordPolicyService.validatePasswordHistory(userId, plainPassword);
        passwordPolicyService.validatePassword(plainPassword);

        UserInfo userInfo = userInfoManager.findById(userId).orElseThrow(UserInfoNotExistsException::new);
        // 新密码进行加密
        String passwordHash = BCrypt.hashpw(plainPassword, BCrypt.gensalt());
        userInfo.setPassword(passwordHash);
        userInfoManager.updateById(userInfo);
        // 保存密码历史记录
        passwordPolicyService.savePasswordHistory(userId, passwordHash);
        // 更新密码过期时间, 重置后的密码视为初始密码(强制用户首次登录自行改密)
        OffsetDateTime passwordExpireTime = this.calculatePasswordExpireTime();
        passwordSecurityManager.updatePasswordExpireTimeOnReset(userId, passwordExpireTime);
        // 重置密码成功后, 强制该用户全部会话下线(管理员操作, 不保留任何会话)
        // 注册事务提交后回调, 避免事务回滚时误踢下线
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                onlineUserService.kickoutAllSessions(userId);
            }
        });
        return new UserPasswordResult()
                .setUserId(userInfo.getId())
                .setAccount(userInfo.getAccount())
                .setName(userInfo.getName())
                .setPassword(plainPassword);
    }

    /// 批量重置密码
    /// @param userIds 用户ID列表
    /// @return 每个用户独立的初始密码结果, 避免批量共用同一密码
    @Transactional(rollbackFor = Exception.class)
    public List<UserPasswordResult> restartPasswordBatch(List<Long> userIds){
        // 逐用户复用单条重置逻辑: 每人独立密码 + 独立校验 + 独立踢会话回调
        // 注意 BCrypt 为故意慢的哈希, 批量耗时随人数线性增长, 管理端批量重置场景可接受
        List<UserPasswordResult> results = new ArrayList<>(userIds.size());
        for (Long userId : userIds) {
            results.add(this.restartPassword(userId));
        }
        return results;
    }

    /// 编辑用户信息（禁止修改终端归属）
    /// 只允许编辑运营端(admin)用户
    public void update(UserInfoParam userInfoParam) {
        UserInfo userInfo = userInfoManager.findById(userInfoParam.getId())
                .orElseThrow(UserInfoNotExistsException::new);
        // 禁止编辑非运营端用户
        if (!ClientEnum.ADMIN.getCode().equals(userInfo.getClientCode())) {
            // 权限: 不能编辑非运营端用户
            throw new BizException(CommonCode.FAIL_CODE, "error.iam.user.cannotEditNonAdmin");
        }
        // 禁止编辑内置超管(装机种子账号, 名称/账号变更走 DB; 重置密码入口保留)
        if (userInfo.isAdministrator()) {
            // 权限: 内置超管不允许编辑
            throw new BizException(CommonCode.FAIL_CODE, "error.iam.user.administratorEditDenied");
        }
        // 禁止修改终端归属
        userInfoParam.setClientCode(userInfo.getClientCode());
        userInfoParam.setPassword(null);
        // 账号变更时按终端校验唯一性（排除自身）：改成已存在的账号会造出重复登录账号，
        // 登录按 client_code+account 查单条会抛多结果异常，导致新旧账号一并不可用
        if (StrUtil.isNotBlank(userInfoParam.getAccount())
                && !userInfoParam.getAccount().equals(userInfo.getAccount())
                && userQueryService.existsAccountByClientCode(
                        userInfo.getClientCode(), userInfoParam.getAccount(), userInfo.getId())) {
            // 权限: 该终端下账号已存在
            throw new BizException(CommonCode.FAIL_CODE, "error.iam.user.accountExistsInClient");
        }
        UserConvert.CONVERT.copy(userInfoParam, userInfo);
        userInfoManager.updateById(userInfo);
    }

    /// 强制解绑用户邮箱
    /// 用户邮箱本体失效、无法走本人解绑流程(密码+旧邮箱验证码)时的管理员代管通道;
    /// 仅清空邮箱, 不可指定新邮箱, 新邮箱只能由用户本人走绑定验证流程获得
    public void unbindEmail(Long userId) {
        UserInfo userInfo = userInfoManager.findById(userId)
                .orElseThrow(UserInfoNotExistsException::new);
        // 禁止操作非运营端用户(与编辑用户同口径)
        if (!ClientEnum.ADMIN.getCode().equals(userInfo.getClientCode())) {
            // 权限: 不能编辑非运营端用户
            throw new BizException(CommonCode.FAIL_CODE, "error.iam.user.cannotEditNonAdmin");
        }
        // 内置超管的安全凭证不可由运营端代管, 与删除/编辑/封禁同口径(账号变更走 DB);
        // 超管本人走 /user/auth/email 自助换绑不受此限
        if (userInfo.isAdministrator()) {
            // 权限: 内置超管不允许解绑邮箱
            throw new BizException(CommonCode.FAIL_CODE, "error.iam.user.administratorUnbindEmailDenied");
        }
        userEmailService.adminUnbind(userId);
    }

    /// 删除用户(注销: 级联清理 + 脱敏 + 逻辑删 + 踢线)
    ///
    /// 主体注销体系的统一原子操作, 两个消费方: iam 运营端用户管理入口、
    /// 商户用户管理(主体侧先删挂靠行再调本方法)与商户删除时的批量级联。
    /// 序列: 内置超管拒删 → 挂靠拒删(走 [UserTerminateHook] 钩子, 引导去主体侧) →
    /// 级联逻辑删安全资产(角色绑定/三方绑定/通行密钥/两步验证/密码历史/密码安全) →
    /// 脱敏改写(骨架保留 id/clientCode/时间戳, PII 抹除) → 置 BAN + 逻辑删 →
    /// 事务提交后踢全部会话并 best-effort 删除头像附件本体。
    /// 账号唯一索引为 partial(deleted=false), account 改占位后原账号即可重新注册;
    /// 密码换随机 hash, 防残留 hash 被离线字典爆破还原原密码。
    /// 审计纪律: 日志只记 id 与终端, 不写原名/账号明文。
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long userId) {
        UserInfo userInfo = userInfoManager.findById(userId)
                .orElseThrow(UserInfoNotExistsException::new);
        // 内置超管不可删除
        if (userInfo.isAdministrator()) {
            // 权限: 内置超管不允许删除
            throw new BizException(CommonCode.FAIL_CODE, "error.iam.user.administratorDeleteDenied");
        }
        // 挂靠主体的用户须走主体侧入口(有关联上下文确认), 通用入口拒删;
        // 主体侧调用前已删除挂靠行, 此处钩子查询为空即放行
        List<String> affiliations = userTerminateHooks.stream()
                .flatMap(hook -> hook.findAffiliations(userId).stream())
                .distinct()
                .toList();
        if (!affiliations.isEmpty()) {
            // 权限: 该用户仍挂靠{0}, 请先在对应主体的用户管理中删除
            throw new BizException(CommonCode.FAIL_CODE, "error.iam.user.stillAffiliated",
                    String.join("、", affiliations));
        }
        // 级联清理: 安全资产与绑定(逻辑删); 密码安全记录主键即 userId(与用户主键一致)
        userRoleManager.deleteByField(UserRole::getUserId, userId);
        iamUserSocialManager.deleteByField(IamUserSocial::getUserId, userId);
        userPasskeyManager.deleteByField(UserPasskey::getUserId, userId);
        userTwoFactorManager.deleteByField(UserTwoFactor::getUserId, userId);
        userPasswordHistoryManager.deleteByUserId(userId);
        passwordSecurityManager.deleteByField(UserPasswordSecurity::getId, userId);
        // 先置 BAN 落库(updateById 会回写内存旧值, 脱敏必须放在其后覆盖)
        userInfo.setStatus(UserStatusEnum.BAN.getCode());
        userInfoManager.updateById(userInfo);
        // 头像文件名置空前收集(提交后删对象存储本体)
        String avatarFilename = userExpandInfoManager.findById(userId)
                .map(UserExpandInfo::getAvatar)
                .filter(StrUtil::isNotBlank)
                .orElse(null);
        // 脱敏改写: 名称/账号占位(带 id 保唯一), 密码随机化, 强 PII 置空
        String randomHash = BCrypt.hashpw(passwordPolicyService.generateSecurePassword(), BCrypt.gensalt());
        userInfoManager.lambdaUpdate()
                .set(UserInfo::getName, "已删除用户-" + userId)
                .set(UserInfo::getAccount, "deleted-" + userId)
                .set(UserInfo::getPassword, randomHash)
                .set(UserInfo::getPhone, null)
                .set(UserInfo::getEmail, null)
                .eq(UserInfo::getId, userId)
                .update();
        userExpandInfoManager.lambdaUpdate()
                .set(UserExpandInfo::getSex, null)
                .set(UserExpandInfo::getAvatar, null)
                .set(UserExpandInfo::getBirthday, null)
                .set(UserExpandInfo::getLastLoginIp, null)
                .eq(UserExpandInfo::getId, userId)
                .update();
        // 逻辑删(行即被 @TableLogic 从一切业务查询隐去)
        userInfoManager.deleteById(userId);
        // 注销成功后强制该用户全部会话下线(事务提交后回调, 避免回滚误踢); 头像本体一并 best-effort 删除
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                onlineUserService.kickoutAllSessions(userId);
                if (avatarFilename != null) {
                    try {
                        platformFileService.deleteByFilename(avatarFilename);
                    }
                    catch (Exception e) {
                        log.warn("头像本体删除失败(不重试): filename={}", avatarFilename, e);
                    }
                }
            }
        });
        // 审计: 只记 id 与终端
        log.info("用户注销: userId={}, clientCode={}", userId, userInfo.getClientCode());
    }
}

