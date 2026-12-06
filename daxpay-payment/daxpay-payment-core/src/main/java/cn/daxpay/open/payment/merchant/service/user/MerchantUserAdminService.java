package cn.daxpay.open.payment.merchant.service.user;

import cn.daxpay.open.platform.capability.auth.util.SecurityUtil;
import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.enums.client.ClientEnum;
import cn.daxpay.open.platform.core.enums.role.RoleCodeEnum;
import cn.daxpay.open.platform.core.exception.BizException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.platform.core.exception.config.ConfigNotExistException;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.platform.iam.auth.service.IamSecurityConfigService;
import cn.daxpay.open.platform.iam.auth.service.PasswordDecryptService;
import cn.daxpay.open.platform.iam.auth.service.PasswordPolicyService;
import cn.daxpay.open.platform.iam.auth.service.email.UserEmailService;
import cn.daxpay.open.platform.system.entity.config.platform.security.PlatformPasswordPolicyConfig;
import cn.daxpay.open.platform.iam.code.UserStatusEnum;
import cn.daxpay.open.platform.iam.dao.role.RoleManager;
import cn.daxpay.open.platform.iam.dao.upms.UserRoleManager;
import cn.daxpay.open.platform.iam.dao.user.UserExpandInfoManager;
import cn.daxpay.open.platform.iam.dao.user.UserInfoManager;
import cn.daxpay.open.platform.iam.dao.user.UserPasswordSecurityManager;
import cn.daxpay.open.platform.iam.entity.role.Role;
import cn.daxpay.open.platform.iam.entity.upms.UserRole;
import cn.daxpay.open.platform.iam.entity.user.UserExpandInfo;
import cn.daxpay.open.platform.iam.entity.user.UserInfo;
import cn.daxpay.open.platform.iam.exception.user.UserInfoNotExistsException;
import cn.daxpay.open.platform.iam.result.role.RoleResult;
import cn.daxpay.open.platform.iam.result.user.UserInfoResult;
import cn.daxpay.open.platform.iam.result.user.UserPasswordResult;
import cn.daxpay.open.platform.iam.service.client.ClientCodeService;
import cn.daxpay.open.platform.iam.service.upms.UserRoleService;
import cn.daxpay.open.platform.iam.service.user.UserAdminService;
import cn.daxpay.open.platform.iam.service.user.UserQueryService;
import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.merchant.convert.info.MerchantUserConvert;
import cn.daxpay.open.payment.merchant.dao.info.MerchantInfoManager;
import cn.daxpay.open.payment.merchant.dao.info.MerchantUserManager;
import cn.daxpay.open.payment.merchant.entity.info.MerchantInfo;
import cn.daxpay.open.payment.merchant.entity.info.MerchantUser;
import cn.daxpay.open.payment.merchant.param.info.MerchantUserParam;
import cn.daxpay.open.payment.merchant.param.info.MerchantUserQuery;
import cn.daxpay.open.payment.merchant.result.info.MerchantUserDetailResult;
import cn.daxpay.open.payment.merchant.result.info.MerchantUserResult;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.daxpay.open.platform.common.mybatisplus.join.wrapper.DaxLambdaJoinWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/// # 商户用户管理服务
///
@Slf4j
@Service
@RequiredArgsConstructor
public class MerchantUserAdminService {

    private final UserInfoManager userInfoManager;
    private final UserExpandInfoManager userExpandInfoManager;
    private final MerchantUserManager merchantUserManager;
    private final MerchantInfoManager merchantInfoManager;
    private final RoleManager roleManager;
    private final PasswordDecryptService passwordDecryptService;
    private final PasswordPolicyService passwordPolicyService;
    private final UserPasswordSecurityManager passwordSecurityManager;
    private final UserRoleService userRoleService;

    private final UserRoleManager userRoleManager;
    private final UserQueryService userQueryService;
    private final UserAdminService userAdminService;
    private final IamSecurityConfigService iamSecurityConfigService;
    private final UserEmailService userEmailService;
    private final PaymentContext paymentContext;
    private final ClientCodeService clientCodeService;

    /// 分页查询商户用户
    public PageResult<MerchantUserResult> page(PageParam pageParam, MerchantUserQuery query) {
        // 商户端强制以上下文 mchNo 覆盖入参, 防止不传或篡改 mchNo 导致跨商户查询
        String contextMchNo = this.getMerchantContextMchNo();
        if (Objects.nonNull(contextMchNo)) {
            query.setMchNo(contextMchNo);
        }
        Page<MerchantUserResult> mpPage = MpUtil.getMpPage(pageParam);
        DaxLambdaJoinWrapper<UserInfo> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.innerJoin(MerchantUser.class, MerchantUser::getUserId, UserInfo::getId)
                .innerJoin(MerchantInfo.class, MerchantInfo::getMchNo, MerchantUser::getMchNo)
                .selectAll(UserInfo.class)
                .select(MerchantUser::isAdministrator)
                .select(MerchantInfo::getMchNo)
                .select(MerchantInfo::getMchName)
                .eq(StrUtil.isNotBlank(query.getMchNo()), MerchantInfo::getMchNo, query.getMchNo())
                .eq(StrUtil.isNotBlank(query.getStatus()), UserInfo::getStatus, query.getStatus())
                .like(StrUtil.isNotBlank(query.getName()), UserInfo::getName, query.getName())
                .like(StrUtil.isNotBlank(query.getAccount()), UserInfo::getAccount, query.getAccount());
        Page<MerchantUserResult> page = userInfoManager.selectJoinListPage(mpPage, MerchantUserResult.class, wrapper);
        // 回填主体管理员标识: join 查询中 mch_user.administrator 与 iam_user_info.administrator(内置超管标志) 同名,
        // 同名列会被用户表的值(商户用户恒 false)遮蔽, 按关联表批量回填真实标识供前端"管理员"tag与操作禁用使用
        List<Long> userIds = page.getRecords().stream().map(MerchantUserResult::getId).toList();
        if (!userIds.isEmpty()) {
            Map<Long, Boolean> adminMap = merchantUserManager.findAllByFields(MerchantUser::getUserId, userIds).stream()
                    .collect(Collectors.toMap(MerchantUser::getUserId, MerchantUser::isAdministrator, (a, b) -> a));
            page.getRecords().forEach(r -> r.setAdministrator(adminMap.getOrDefault(r.getId(), false)));
            // 回填角色名称(单角色模型): 批量查用户-角色关联与角色, 供前端"身份"列展示
            Map<Long, Long> userRoleIdMap = userRoleManager.findAllByFields(UserRole::getUserId, userIds).stream()
                    .collect(Collectors.toMap(UserRole::getUserId, UserRole::getRoleId, (a, b) -> a));
            if (!userRoleIdMap.isEmpty()) {
                Map<Long, Role> roleMap = roleManager.findAllByIds(new HashSet<>(userRoleIdMap.values())).stream()
                        .collect(Collectors.toMap(Role::getId, r -> r));
                page.getRecords().forEach(r -> {
                    Role role = roleMap.get(userRoleIdMap.get(r.getId()));
                    if (role != null) {
                        r.setRoleName(role.getI18nKey());
                        r.setRoleCode(role.getCode());
                    }
                });
            }
        }
        return MpUtil.toPageResult(page);
    }

    /// 根据用户ID查询用户详情
    public UserInfoResult findById(Long id) {
        this.checkMerchantUser(id);
        return userInfoManager.findById(id)
                .map(UserInfo::toResult)
                .orElseThrow(DataNotExistException::new);
    }

    /// 查询用户详情(含角色与登录/密码安全信息)
    ///
    /// 委托 iam 侧 [UserAdminService#findDetail] 联查 UserInfo + UserExpandInfo + UserPasswordSecurity,
    /// 再补充归属商户与单角色信息; 不直接暴露 iam 详情端点是为了把权限码挂在本域菜单下。
    public MerchantUserDetailResult findDetail(Long userId) {
        MerchantUser merchantUser = this.findMerchantUser(userId);
        MerchantUserDetailResult result = new MerchantUserDetailResult();
        BeanUtil.copyProperties(userAdminService.findDetail(userId), result);
        // 主体管理员标识以商户用户关联表为准: iam_user_info.administrator 是内置超管标志, 商户用户恒 false
        result.setAdministrator(merchantUser.isAdministrator());
        // 归属商户(运营端跨商户排查时用于定位, 商户端与上下文一致)
        result.setMchNo(merchantUser.getMchNo());
        merchantInfoManager.findByMchNo(merchantUser.getMchNo())
                .ifPresent(merchantInfo -> result.setMchName(merchantInfo.getMchName()));
        // 单角色模型: 回填角色名称与编码
        RoleResult role = userRoleService.findRolesByUser(userId);
        if (role != null) {
            result.setRoleName(role.getI18nKey()).setRoleCode(role.getCode());
        }
        return result;
    }

    /// 添加商户用户
    /// @return 含初始密码明文的结果(未传密码时由系统生成随机密码)
    @Transactional(rollbackFor = Exception.class)
    public UserPasswordResult add(MerchantUserParam param) {
        // 商户端只能为当前商户创建子账号, mchNo 以上下文为准不信任入参
        String contextMchNo = this.getMerchantContextMchNo();
        if (Objects.nonNull(contextMchNo)) {
            param.setMchNo(contextMchNo);
        }
        String mchNo = param.getMchNo();
        MerchantInfo merchantInfo = merchantInfoManager.findByMchNo(mchNo)
                // 商户: 商户不存在
                .orElseThrow(() -> new BizException(CommonCode.FAIL_CODE, "error.payment.merchant.merchantNotExist"));

        // 校验账号唯一性（商户终端）
        String clientCode = ClientEnum.MERCHANT.getCode();
        if (userQueryService.existsAccountByClientCode(clientCode, param.getAccount())) {
            // 商户: 该账号已存在
            throw new BizException(CommonCode.FAIL_CODE, "error.payment.merchant.accountExists");
        }

        // 密码可选: 未传时生成随机密码, 传入时按 RSA 密文解密(兼容存量调用方)
        String password = StrUtil.isBlank(param.getPassword())
                ? passwordPolicyService.generateSecurePassword()
                : passwordDecryptService.decryptPassword(param.getPassword());
        passwordPolicyService.validatePassword(password);

        // 创建用户
        UserInfo userInfo = MerchantUserConvert.CONVERT.toEntity(param);
        userInfo.setClientCode(clientCode)
                .setAdministrator(false)
                .setStatus(UserStatusEnum.NORMAL.getCode());
        String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt());
        userInfo.setPassword(passwordHash);
        userInfoManager.save(userInfo);

        // 保存密码历史记录
        passwordPolicyService.savePasswordHistory(userInfo.getId(), passwordHash);

        // 创建用户扩展信息
        OffsetDateTime passwordExpireTime = this.calculatePasswordExpireTime();
        passwordSecurityManager.initPasswordSecurity(userInfo.getId(), passwordExpireTime);

        UserExpandInfo userExpandInfo = new UserExpandInfo()
                .setRegisterTime(OffsetDateTime.now(ZoneOffset.UTC));
        userExpandInfo.setId(userInfo.getId());
        userExpandInfoManager.save(userExpandInfo);

        // 绑定角色: 指定用指定角色, 未指定默认内置商户普通用户(merchant_user);
        // 创建即有角色, 防止出现无角色裸用户(登录后菜单为空跳转404)
        Role role;
        if (Objects.nonNull(param.getRoleId())) {
            role = roleManager.findById(param.getRoleId())
                    // 商户: 指定的角色不存在
                    .orElseThrow(() -> new BizException(CommonCode.FAIL_CODE, "error.payment.merchant.roleNotExist"));
        } else {
            role = roleManager.findByCode(RoleCodeEnum.MERCHANT_USER.getCode())
                    .orElseThrow(ConfigNotExistException::new);
        }
        // 时序: 先绑角色后存挂靠关联(主体管理员保护按挂靠判定, 子用户挂靠 administrator=false 本不触发,
        // 统一时序防未来调整时误伤; 终端一致性由 saveAssign 校验, 不可跨终端指定角色)
        userRoleService.saveAssign(userInfo.getId(), role.getId(), true);

        // 创建商户用户关联
        MerchantUser merchantUser = new MerchantUser(userInfo.getId(), mchNo, false);
        merchantUserManager.save(merchantUser);

        // 返回账号与初始密码明文, 供管理员一次性复制转告用户
        return new UserPasswordResult()
                .setUserId(userInfo.getId())
                .setAccount(userInfo.getAccount())
                .setName(userInfo.getName())
                .setPassword(password);
    }

    /// 编辑商户用户
    @Transactional(rollbackFor = Exception.class)
    public void update(MerchantUserParam param) {
        UserInfo userInfo = userInfoManager.findById(param.getId())
                .orElseThrow(UserInfoNotExistsException::new);

        MerchantUser merchantUser = merchantUserManager.findByUserId(param.getId())
                // 商户: 商户用户关联关系不存在
                .orElseThrow(() -> new BizException(CommonCode.FAIL_CODE, "error.payment.merchant.mchUserRelationNotExist"));
        // 商户端校验目标用户归属当前商户, 防止跨商户篡改
        this.checkBelongCurrentMerchant(merchantUser);

        param.setPassword(null);
        param.setAccount(null);
        MerchantUserConvert.CONVERT.copy(param, userInfo);
        userInfoManager.updateById(userInfo);
    }

    /// 强制解绑商户用户邮箱
    /// 用户邮箱本体失效、无法走本人解绑流程(密码+旧邮箱验证码)时的管理员代管通道;
    /// 仅清空邮箱, 不可指定新邮箱, 新邮箱只能由用户本人走绑定验证流程获得
    @Transactional(rollbackFor = Exception.class)
    public void unbindEmail(Long userId) {
        this.checkMerchantUser(userId);
        userEmailService.adminUnbind(userId);
    }

    /// 分配角色
    ///
    /// 商户管理员(主体侧操作者)可给子用户分配本终端任意角色: ignoreScopes=true 放行"操作者须持有该角色"的范围校验
    /// (单角色模式下商户管理员仅持有 merchant_admin, 不放行则永远无法分配其他内置/自建角色);
    /// 跨终端角色仍被 saveAssign 的终端一致性校验拦截, 目标为商户管理员的改角色被主体管理员保护拦截
    @Transactional(rollbackFor = Exception.class)
    public void assignRole(Long userId, Long roleId) {
        this.checkMerchantUser(userId);
        userRoleService.saveAssign(userId, roleId, true);
    }

    /// 查询用户可分配的角色列表(按目标用户终端), 商户端校验归属防止跨商户探测
    public List<RoleResult> findAssignableRolesByUser(Long userId) {
        this.checkMerchantUser(userId);
        return userRoleService.findAssignableRolesByUser(userId);
    }

    /// 查询用户已分配的角色ID集合(单角色模式), 商户端校验归属防止跨商户探测
    public List<Long> findRoleIdsByUser(Long userId) {
        this.checkMerchantUser(userId);
        return userRoleService.findRoleIdsByUser(userId);
    }

    /// 封禁商户用户
    public void ban(Long userId) {
        this.checkMerchantUser(userId);
        userAdminService.ban(userId);
    }

    /// 批量封禁商户用户
    public void banBatch(List<Long> userIds) {
        this.checkMerchantUser(userIds);
        userAdminService.banBatch(userIds);
    }

    /// 解锁商户用户
    public void unlock(Long userId) {
        this.checkMerchantUser(userId);
        userAdminService.unlock(userId);
    }

    /// 批量解锁商户用户
    public void unlockBatch(List<Long> userIds) {
        this.checkMerchantUser(userIds);
        userAdminService.unlockBatch(userIds);
    }

    /// 重置密码
    /// 密码统一由系统按密码策略随机生成, 不接受调用方指定
    /// @return 含初始密码明文的结果
    @Transactional(rollbackFor = Exception.class)
    public UserPasswordResult restartPassword(Long userId) {
        this.checkMerchantUser(userId);
        return userAdminService.restartPassword(userId);
    }

    /// 批量重置密码
    /// @return 每个用户独立的初始密码结果
    @Transactional(rollbackFor = Exception.class)
    public List<UserPasswordResult> restartPasswordBatch(List<Long> userIds) {
        this.checkMerchantUser(userIds);
        return userAdminService.restartPasswordBatch(userIds);
    }

    /// 删除商户用户(注销: 删挂靠行 + 委托 iam 侧注销)
    ///
    /// 主管理员护栏: 主管理员(administrator 标记)与商户主体绑定, 任何入口均不可单独注销,
    /// 防止主体上的 admin_user_id 悬空与主体失管; 商户注销时走 [#deleteByMchNo] 级联;
    /// 先删除 [MerchantUser] 挂靠行再调 [UserAdminService#delete](iam 侧挂靠钩子校验依赖行已删)。
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long userId) {
        MerchantUser merchantUser = merchantUserManager.findByUserId(userId)
                // 商户: 商户用户关联信息不存在
                .orElseThrow(() -> new BizException(CommonCode.FAIL_CODE, "error.payment.merchant.mchUserRelationNotExist"));
        // 商户端校验目标用户归属当前商户, 防跨商户篡改
        this.checkBelongCurrentMerchant(merchantUser);
        // 任何人不能删除自己: 注销会脱敏改写账号并踢掉全部会话, 属不可逆的自伤操作;
        // 运营端代删时操作人与目标分属不同身份域, 不会命中
        if (Objects.equals(userId, SecurityUtil.getUserId())) {
            // 商户: 不能删除当前登录账号
            throw new BizException(CommonCode.FAIL_CODE, "error.payment.merchant.deleteSelfDenied");
        }
        // 主管理员护栏: 主管理员与商户主体绑定(建商户时一并生成并回写 mch_info.admin_user_id),
        // 不允许单独注销, 否则主体上的 admin_user_id 将悬空; 商户注销时由 deleteByMchNo 级联删除
        if (merchantUser.isAdministrator()) {
            // 商户: 商户主管理员不可删除, 如需移除请注销商户
            throw new BizException(CommonCode.FAIL_CODE, "error.payment.merchant.administratorCannotDelete");
        }
        merchantUserManager.deleteByField(MerchantUser::getUserId, userId);
        userAdminService.delete(userId);
    }

    /// 按商户号注销名下全部用户(商户删除的级联专用入口)
    ///
    /// 与单删 [#delete] 的差异: 不做主管理员护栏(主体即将注销, 主管理员须随之注销);
    /// 逐用户先删挂靠行再委托 iam 注销, 全程复用外层事务。
    /// 跨主体护栏: 删本商户挂靠行后仍存在挂靠记录的用户仅解绑不注销,
    /// 防止 iam 挂靠钩子拦截导致整个商户删除事务失败; 与 mch_user 的 user_id 唯一索引构成双保险
    /// (开源版无代理商域, 跨主体仅商户一处, 护栏主要防唯一索引落地前的存量重复挂靠)。
    @Transactional(rollbackFor = Exception.class)
    public void deleteByMchNo(String mchNo) {
        List<MerchantUser> users = merchantUserManager.findAllByField(MerchantUser::getMchNo, mchNo);
        for (MerchantUser user : users) {
            merchantUserManager.deleteByField(MerchantUser::getUserId, user.getUserId());
            boolean stillAffiliated = merchantUserManager.findByUserId(user.getUserId()).isPresent();
            if (stillAffiliated) {
                log.info("跨主体用户仅解绑不注销: userId={}, mchNo={}", user.getUserId(), mchNo);
                continue;
            }
            userAdminService.delete(user.getUserId());
        }
    }

    /// 按平台密码策略计算过期时间(UTC); 未启用轮换则 null
    private OffsetDateTime calculatePasswordExpireTime() {
        PlatformPasswordPolicyConfig config = iamSecurityConfigService.getPasswordPolicy();
        Integer rotationDays = config.getRotationDays();
        if (Objects.isNull(rotationDays) || rotationDays <= 0) {
            return null;
        }
        return OffsetDateTime.now(ZoneOffset.UTC).plusDays(rotationDays);
    }

    /// 获取商户端上下文中的商户号
    /// 仅 [ClientEnum#MERCHANT] 终端返回上下文 mchNo(由 MchContextLocalFilter 装载);
    /// 运营端返回 null 表示不介入(运营是平台管理员, 无行级隔离);
    /// 商户端上下文缺失时 fail-closed 拒绝操作
    private String getMerchantContextMchNo() {
        if (!ClientEnum.MERCHANT.getCode().equals(clientCodeService.getClientCode())) {
            return null;
        }
        String mchNo = paymentContext.getMchNo();
        if (StrUtil.isBlank(mchNo)) {
            // 支付: 商户上下文未装载
            throw new BizException(CommonCode.FAIL_CODE, "pay.error.assist.mchContextMissing");
        }
        return mchNo;
    }

    /// 校验商户用户归属当前商户(仅商户端生效), 防止跨商户横向越权
    private void checkBelongCurrentMerchant(MerchantUser merchantUser) {
        String contextMchNo = this.getMerchantContextMchNo();
        if (Objects.nonNull(contextMchNo) && !contextMchNo.equals(merchantUser.getMchNo())) {
            // 商户: 商户用户不属于当前商户
            throw new BizException(CommonCode.FAIL_CODE, "error.payment.merchant.mchUserNotBelongCurrent");
        }
    }

    /// 查询商户用户关联(不存在或不属于当前商户时抛异常)
    private MerchantUser findMerchantUser(Long userId) {
        MerchantUser merchantUser = merchantUserManager.findByUserId(userId)
                // 商户: 商户用户关联关系不存在
                .orElseThrow(() -> new BizException(CommonCode.FAIL_CODE, "error.payment.merchant.mchUserRelationNotExist"));
        this.checkBelongCurrentMerchant(merchantUser);
        return merchantUser;
    }

    /// 校验用户是否属于商户, 商户端同时校验归属当前商户
    private void checkMerchantUser(Long userId) {
        this.findMerchantUser(userId);
    }

    /// 批量校验用户是否属于商户, 商户端同时校验归属当前商户
    private void checkMerchantUser(List<Long> userIds) {
        // findAllByFields 走 in 查询; findAllByField 是单值 eq, 传 List 会触发 PG TypeException
        List<MerchantUser> users = merchantUserManager.findAllByFields(MerchantUser::getUserId, userIds);
        if (users.size() != userIds.size()) {
            // 商户: 商户用户关联关系不存在
            throw new BizException(CommonCode.FAIL_CODE, "error.payment.merchant.mchUserRelationNotExist");
        }
        users.forEach(this::checkBelongCurrentMerchant);
    }
}
