package cn.daxpay.open.platform.common.mybatisplus.join.wrapper;

import cn.daxpay.open.platform.common.mybatisplus.base.MpBaseEntity;
import cn.daxpay.open.platform.common.mybatisplus.base.MpCreateEntity;
import cn.daxpay.open.platform.common.mybatisplus.base.MpIdEntity;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import cn.daxpay.open.platform.common.mybatisplus.join.method.SelectJoinList;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.core.toolkit.GlobalConfigUtils;
import lombok.Getter;
import lombok.Setter;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// # 多表查询 Lambda Wrapper 系统调用点镜像测试
///
/// 系统里 6 个 Service 共用 [DaxLambdaJoinWrapper] 构造查询, 本类用镜像实体与结果类逐字复刻它们的 wrapper 构造链,
/// 把渲染出的最终 SQL 与线上真实语句(黄金 SQL)逐字符比对: 薄层行为一旦变化, 这里会先于业务暴露。
///
/// - 真实 Service: UserAdminService / LoginLockService / RoleMenuService / RoleCodeService(平台 iam 域)、
///   MerchantAdminService(运营端)、MerchantUserAdminService(支付域)
/// - 镜像实体的表名、父类、自身字段的名称/类型/声明顺序与真实实体一致, 仅省略 updateStrategy / fill 等语义注解;
///   `MerchantInfo` 的真实父类不在本模块, 其父类字段(mchNo)按原顺序声明在自身字段之后
/// - 真实代码的条件开关为 `StrUtil.isNotBlank(入参)`, 此处入参全部非空, 开关一律取 true
/// - 连表查询语句共用同一 SQL 模板, 统一按主表 Mapper 的 selectJoinList 语句渲染
class DaxLambdaJoinWrapperSystemUsageTest {

    private static final MybatisConfiguration CONFIGURATION = new MybatisConfiguration();

    /// 锁定时间比较基准(真实代码取 OffsetDateTime.now(ZoneOffset.UTC))
    private static final OffsetDateTime NOW = OffsetDateTime.of(2026, 12, 6, 10, 0, 0, 0, ZoneOffset.UTC);

    /// 用户详情查询头: 用户主表全部列 + 扩展信息全部列 + 密码安全三列别名(用户分页与用户详情共用)
    private static final String USER_DETAIL_HEAD = """
            SELECT t.id,t.name,t.client_code,t.account,t.password,t.phone,t.email,t.administrator,t.status,t.deleted,t.last_modifier,t.last_modified_time,t.version,t.creator,t.create_time,t1.id,t1.sex,t1.avatar,t1.birthday,t1.last_login_time,t1.register_time,t1.current_login_time,t1.last_login_ip,t1.login_count,t1.register_source,t1.register_channel,t1.deleted,t1.last_modifier,t1.last_modified_time,t1.version,t1.creator,t1.create_time,t2.password_expire_time AS passwordExpireTime,t2.last_change_password_time AS lastChangePasswordTime,t2.initial_password AS initialPassword FROM iam_user_info t INNER JOIN iam_user_expand_info t1 ON t1.id = t.id AND t1.deleted = false LEFT JOIN iam_user_password_security t2 ON t2.id = t.id AND t2.deleted = false""";

    /// 登录锁定监控查询头: 密码安全主表全部列 + 用户表三列别名 + 用户信息左连接(各锁定状态共用)
    private static final String PASSWORD_SECURITY_HEAD = """
            SELECT t.id,t.password_error_count,t.lock_time,t.password_expire_time,t.last_change_password_time,t.initial_password,t.last_failure_time,t.deleted,t.last_modifier,t.last_modified_time,t.version,t.creator,t.create_time,t1.name AS username,t1.account AS account,t1.client_code AS clientCode FROM iam_user_password_security t LEFT JOIN iam_user_info t1 ON t1.id = t.id AND t1.deleted = false""";

    /// 商户信息查询头: 商户主表全部列(商户分页)
    private static final String MERCHANT_HEAD = """
            SELECT t.id,t.mch_name,t.mch_short_name,t.admin_user_id,t.status,t.subject_type,t.mch_no,t.deleted,t.last_modifier,t.last_modified_time,t.version,t.creator,t.create_time FROM mch_info t""";

    // ==================== 镜像实体 ====================

    /// 镜像实体: 用户核心信息(cn.daxpay.open.platform.iam.entity.user.UserInfo)
    @Getter
    @Setter
    @TableName("iam_user_info")
    static class UserInfo extends MpBaseEntity {

        private String name;

        private String clientCode;

        private String account;

        private String password;

        private String phone;

        private String email;

        private boolean administrator;

        private String status;
    }

    /// 镜像实体: 用户扩展信息(cn.daxpay.open.platform.iam.entity.user.UserExpandInfo)
    @Getter
    @Setter
    @TableName("iam_user_expand_info")
    static class UserExpandInfo extends MpBaseEntity {

        private String sex;

        private String avatar;

        private LocalDate birthday;

        private OffsetDateTime lastLoginTime;

        private OffsetDateTime registerTime;

        private OffsetDateTime currentLoginTime;

        private String lastLoginIp;

        private Integer loginCount;

        private String registerSource;

        private String registerChannel;
    }

    /// 镜像实体: 用户密码安全信息(cn.daxpay.open.platform.iam.entity.user.UserPasswordSecurity)
    @Getter
    @Setter
    @TableName("iam_user_password_security")
    static class UserPasswordSecurity extends MpBaseEntity {

        private Integer passwordErrorCount;

        private OffsetDateTime lockTime;

        private OffsetDateTime passwordExpireTime;

        private OffsetDateTime lastChangePasswordTime;

        private Boolean initialPassword;

        private OffsetDateTime lastFailureTime;
    }

    /// 镜像实体: 角色(cn.daxpay.open.platform.iam.entity.role.Role)
    @Getter
    @Setter
    @TableName("iam_role")
    static class Role extends MpBaseEntity {

        private String code;

        private String i18nKey;

        private String clientCode;

        private boolean internal;

        private String remark;
    }

    /// 镜像实体: 角色菜单关联关系(cn.daxpay.open.platform.iam.entity.upms.RoleMenu)
    @Getter
    @Setter
    @TableName("iam_role_menu")
    static class RoleMenu extends MpIdEntity {

        private Long roleId;

        private Long menuId;
    }

    /// 镜像实体: 角色权限码关联关系(cn.daxpay.open.platform.iam.entity.upms.RoleCode)
    @Getter
    @Setter
    @TableName("iam_role_code")
    static class RoleCode extends MpIdEntity {

        private Long roleId;

        private Long codeId;
    }

    /// 镜像实体: 权限配置(cn.daxpay.open.platform.iam.entity.permission.PermMenu)
    @Getter
    @Setter
    @TableName("iam_perm_menu")
    static class PermMenu extends MpBaseEntity {

        private Long pid;

        private String menuCode;

        private String clientCode;

        private String i18nKey;

        private String icon;

        private boolean hidden;

        private boolean hideChildrenMenu;

        private String component;

        private String path;

        private String redirect;

        private Double sortNo;

        private boolean keepAlive;

        private boolean affixTab;

        private boolean querySync;

        private String menuType;

        private String badge;

        private String badgeType;

        private String badgeVariants;

        private String iframeSrc;

        private String link;
    }

    /// 镜像实体: 权限码数据(cn.daxpay.open.platform.iam.entity.permission.PermCodeData)
    @Getter
    @Setter
    @TableName("iam_perm_code")
    static class PermCodeData extends MpBaseEntity {

        private String code;

        private String i18nKey;

        private String menuCode;

        private boolean internal;

        private String remark;
    }

    /// 镜像实体: 商户信息(cn.daxpay.open.payment.merchant.entity.info.MerchantInfo)
    ///
    /// 真实父类 MchBaseEntity 不在本模块, 其 mchNo 字段按原顺序声明在自身字段之后。
    @Getter
    @Setter
    @TableName("mch_info")
    static class MerchantInfo extends MpBaseEntity {

        private String mchName;

        private String mchShortName;

        private Long adminUserId;

        private String status;

        private String subjectType;

        private String mchNo;
    }

    /// 镜像实体: 用户商户关联关系(cn.daxpay.open.payment.merchant.entity.info.MerchantUser)
    @Getter
    @Setter
    @TableName("mch_user")
    static class MerchantUser extends MpCreateEntity {

        private Long userId;

        private String mchNo;

        private boolean administrator;
    }

    // ==================== 镜像结果类 ====================

    /// 镜像结果类: 用户完整信息(cn.daxpay.open.platform.iam.result.user.UserWholeInfoResult)
    @Getter
    @Setter
    static class UserWholeInfoResult {

        private OffsetDateTime passwordExpireTime;

        private OffsetDateTime lastChangePasswordTime;

        private Boolean initialPassword;
    }

    /// 镜像结果类: 登录锁定信息(cn.daxpay.open.platform.iam.result.session.LoginLockResult)
    @Getter
    @Setter
    static class LoginLockResult {

        private String username;

        private String account;

        private String clientCode;
    }

    /// 镜像枚举: 登录锁定状态(cn.daxpay.open.platform.iam.code.LoginLockStatusEnum)
    enum LockStatus {

        LOCKED("locked"),

        EXPIRED("expired"),

        COUNTING("counting");

        private final String code;

        LockStatus(String code) {
            this.code = code;
        }

        /// 解析状态编码, 不匹配返回 null(复刻 LoginLockService#parseStatus)
        static LockStatus parse(String status) {
            if (status == null || status.isBlank()) {
                return null;
            }
            for (LockStatus lockStatus : values()) {
                if (lockStatus.code.equals(status)) {
                    return lockStatus;
                }
            }
            return null;
        }
    }

    // ==================== 镜像 Mapper 与语句 ====================

    interface UserInfoMapper extends DaxJoinMapper<UserInfo> {
    }

    interface RoleMapper extends DaxJoinMapper<Role> {
    }

    interface UserPasswordSecurityMapper extends DaxJoinMapper<UserPasswordSecurity> {
    }

    interface MerchantInfoMapper extends DaxJoinMapper<MerchantInfo> {
    }

    /// 仅作 join 子表的镜像实体(解析子表列名与逻辑删除前需初始化表信息)
    private static final List<Class<?>> JOIN_TABLE_CLASSES = List.of(
            UserExpandInfo.class, RoleMenu.class, RoleCode.class, PermMenu.class, PermCodeData.class,
            MerchantUser.class);

    /// 用户主表语句
    private static MappedStatement userInfoList;

    /// 角色主表语句
    private static MappedStatement roleList;

    /// 密码安全主表语句
    private static MappedStatement passwordSecurityList;

    /// 商户主表语句
    private static MappedStatement merchantInfoList;

    @BeforeAll
    static void initStatements() {
        // 与项目 application.yml 的逻辑删除取值保持一致
        GlobalConfig globalConfig = GlobalConfigUtils.getGlobalConfig(CONFIGURATION);
        globalConfig.getDbConfig().setLogicDeleteValue("true");
        globalConfig.getDbConfig().setLogicNotDeleteValue("false");
        for (Class<?> joinClass : JOIN_TABLE_CLASSES) {
            TableInfoHelper.initTableInfo(assistantFor(UserInfoMapper.class), joinClass);
        }
        userInfoList = injectSelectJoinList(UserInfoMapper.class, UserInfo.class);
        roleList = injectSelectJoinList(RoleMapper.class, Role.class);
        passwordSecurityList = injectSelectJoinList(UserPasswordSecurityMapper.class, UserPasswordSecurity.class);
        merchantInfoList = injectSelectJoinList(MerchantInfoMapper.class, MerchantInfo.class);
    }

    /// 以 Mapper 类名为命名空间创建 assistant
    private static MapperBuilderAssistant assistantFor(Class<?> mapperClass) {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(CONFIGURATION, mapperClass.getName());
        assistant.setCurrentNamespace(mapperClass.getName());
        return assistant;
    }

    /// 注册并取回主表 Mapper 的 selectJoinList 语句
    private static MappedStatement injectSelectJoinList(Class<?> mapperClass, Class<?> entityClass) {
        MapperBuilderAssistant assistant = assistantFor(mapperClass);
        TableInfo tableInfo = TableInfoHelper.initTableInfo(assistant, entityClass);
        new SelectJoinList().inject(assistant, mapperClass, entityClass, tableInfo);
        return CONFIGURATION.getMappedStatement(mapperClass.getName() + "." + SelectJoinList.METHOD_NAME);
    }

    /// 按主表语句渲染最终 SQL(空白折叠), 并校验 ? 占位与参数一一对应
    private static String renderSql(MappedStatement statement, DaxLambdaJoinWrapper<?> wrapper) {
        BoundSql boundSql = statement.getBoundSql(Map.of("ew", wrapper));
        String sql = boundSql.getSql();
        // 占位数 = 参数映射数 = wrapper 登记的参数数, 保证黄金 SQL 里每个 ? 都是 wrapper 显式登记的参数
        assertEquals(wrapper.getParamNameValuePairs().size(), boundSql.getParameterMappings().size());
        assertEquals(boundSql.getParameterMappings().size(),
                sql.chars().filter(ch -> ch == '?').count());
        return sql.replaceAll("\\s+", " ").trim();
    }

    /// 条件开关: 入参非空白(对应真实代码的 StrUtil.isNotBlank)
    private static boolean notBlank(String value) {
        return value != null && !value.isBlank();
    }

    /// 登录锁定监控在「全部筛选条件开启」下的 where + 排序, statusCondition 为锁定状态追加的条件
    private static String lockAllFiltersWhere(String statusCondition) {
        return " WHERE t.deleted = false AND (t.lock_time IS NOT NULL OR t.password_error_count > ?)"
                + " AND t1.name LIKE ? AND t1.account LIKE ? AND t1.client_code = ? " + statusCondition
                + " ORDER BY t.last_failure_time DESC";
    }

    /// 复刻 LoginLockService#buildWrapper: 三个筛选开关与锁定状态由用例传入
    private static DaxLambdaJoinWrapper<UserPasswordSecurity> buildLoginLockWrapper(
            boolean hasUsername, String username, boolean hasAccount, String account,
            boolean hasClientCode, String clientCode, String status, OffsetDateTime now) {
        DaxLambdaJoinWrapper<UserPasswordSecurity> wrapper = new DaxLambdaJoinWrapper<UserPasswordSecurity>()
                .selectAll(UserPasswordSecurity.class)
                .selectAs(UserInfo::getName, LoginLockResult::getUsername)
                .selectAs(UserInfo::getAccount, LoginLockResult::getAccount)
                .selectAs(UserInfo::getClientCode, LoginLockResult::getClientCode)
                // 用户主体信息仅作展示, 逻辑删除的历史用户仍保留安全记录
                .leftJoin(UserInfo.class, UserInfo::getId, UserPasswordSecurity::getId)
                // 仅展示有安全事件的记录: 锁定中/已到期未清理/失败计数中
                .and(w -> w.isNotNull(UserPasswordSecurity::getLockTime)
                        .or().gt(UserPasswordSecurity::getPasswordErrorCount, 0))
                // 按名称模糊查询
                .like(hasUsername, UserInfo::getName, username)
                // 按账号模糊查询
                .like(hasAccount, UserInfo::getAccount, account)
                // 按终端过滤
                .eq(hasClientCode, UserInfo::getClientCode, clientCode)
                // 最近失败的排前面, 监控视角优先看到活跃事件
                .orderByDesc(UserPasswordSecurity::getLastFailureTime);
        // 按锁定状态筛选(条件之间 AND, 直接拼主链)
        applyLockStatusFilter(wrapper, status, now);
        return wrapper;
    }

    /// 复刻 LoginLockService#applyStatusFilter(非法状态值忽略不抛异常)
    private static void applyLockStatusFilter(DaxLambdaJoinWrapper<UserPasswordSecurity> wrapper, String status,
                                              OffsetDateTime now) {
        LockStatus lockStatus = LockStatus.parse(status);
        if (lockStatus == null) {
            return;
        }
        switch (lockStatus) {
            case LOCKED -> wrapper.isNotNull(UserPasswordSecurity::getLockTime)
                    .gt(UserPasswordSecurity::getLockTime, now);
            case EXPIRED -> wrapper.isNotNull(UserPasswordSecurity::getLockTime)
                    .le(UserPasswordSecurity::getLockTime, now);
            case COUNTING -> wrapper.isNull(UserPasswordSecurity::getLockTime)
                    .gt(UserPasswordSecurity::getPasswordErrorCount, 0);
        }
    }

    /// 复刻 MerchantAdminService#page 的 wrapper 构造: 开关 = 入参非空白
    private static DaxLambdaJoinWrapper<MerchantInfo> buildMerchantAdminWrapper(
            String mchNo, String mchName, String subjectType, String status) {
        DaxLambdaJoinWrapper<MerchantInfo> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.selectAll(MerchantInfo.class)
                .eq(notBlank(mchNo), MerchantInfo::getMchNo, mchNo)
                .like(notBlank(mchName), MerchantInfo::getMchName, mchName)
                .eq(notBlank(subjectType), MerchantInfo::getSubjectType, subjectType)
                .eq(notBlank(status), MerchantInfo::getStatus, status);
        return wrapper;
    }

    // ==================== UserAdminService ====================

    @Test
    @DisplayName("镜像 UserAdminService#page: 用户分页, 全部筛选条件开启")
    void userAdminPage_allFilters() {
        // 取 false: 真实逻辑为「仅 ADMIN 端且内置超管能力开启」才展示超管, 此处使「排除内置超管」条件生效
        boolean showAdminInList = false;
        String clientCode = "admin";
        String status = "normal";
        String name = "张";
        String account = "bootx";
        String email = "example.com";
        DaxLambdaJoinWrapper<UserInfo> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.innerJoin(UserExpandInfo.class, UserExpandInfo::getId, UserInfo::getId)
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
                .eq(true, UserInfo::getClientCode, clientCode)
                // 按账号状态过滤
                .eq(true, UserInfo::getStatus, status)
                // 按名称模糊查询
                .like(true, UserInfo::getName, name)
                // 按账号模糊查询
                .like(true, UserInfo::getAccount, account)
                // 按邮箱模糊查询
                .like(true, UserInfo::getEmail, email);

        assertEquals(USER_DETAIL_HEAD
                        + " WHERE t.deleted = false AND t.administrator = ? AND t.client_code = ? AND t.status = ?"
                        + " AND t.name LIKE ? AND t.account LIKE ? AND t.email LIKE ?",
                renderSql(userInfoList, wrapper));
    }

    @Test
    @DisplayName("镜像 UserAdminService#findDetail: 用户详情, 与分页共用连表与列清单")
    void userAdminFindById() {
        Long id = 1L;
        DaxLambdaJoinWrapper<UserInfo> wrapper = new DaxLambdaJoinWrapper<UserInfo>()
                .innerJoin(UserExpandInfo.class, UserExpandInfo::getId, UserInfo::getId)
                .leftJoin(UserPasswordSecurity.class, UserPasswordSecurity::getId, UserInfo::getId)
                .selectAll(UserInfo.class)
                .selectAll(UserExpandInfo.class)
                .selectAs(UserPasswordSecurity::getPasswordExpireTime, UserWholeInfoResult::getPasswordExpireTime)
                .selectAs(UserPasswordSecurity::getLastChangePasswordTime, UserWholeInfoResult::getLastChangePasswordTime)
                .selectAs(UserPasswordSecurity::getInitialPassword, UserWholeInfoResult::getInitialPassword)
                .eq(UserInfo::getId, id);

        assertEquals(USER_DETAIL_HEAD + " WHERE t.deleted = false AND t.id = ?", renderSql(userInfoList, wrapper));
    }

    // ==================== RoleMenuService / RoleCodeService ====================

    @Test
    @DisplayName("镜像 RoleMenuService#findAllByRoleAndClient: 角色菜单联查")
    void roleMenuFindAllByRoleAndClient() {
        Long roleId = 1L;
        String clientCode = "admin";
        DaxLambdaJoinWrapper<Role> wrapper = new DaxLambdaJoinWrapper<Role>()
                .selectAll(PermMenu.class)
                // 菜单关联
                .innerJoin(RoleMenu.class, RoleMenu::getRoleId, Role::getId)
                .innerJoin(PermMenu.class, PermMenu::getId, RoleMenu::getMenuId)
                // 角色关联
                .eq(Role::getId, roleId)
                .eq(Role::getClientCode, clientCode)
                .eq(PermMenu::getClientCode, clientCode)
                .eq(RoleMenu::getRoleId, Role::getId)
                .orderByAsc(PermMenu::getId);
        String sql = renderSql(roleList, wrapper);

        // 菜单表列多, 选择列只比对开头; FROM 起逐字符比对
        assertTrue(sql.startsWith("SELECT t2.id,t2.pid,t2.menu_code,t2.client_code,t2.i18n_key"), sql);
        int fromIndex = sql.indexOf(" FROM ");
        assertTrue(fromIndex > 0, sql);
        assertEquals("""
                FROM iam_role t INNER JOIN iam_role_menu t1 ON t1.role_id = t.id INNER JOIN iam_perm_menu t2 ON t2.id = t1.menu_id AND t2.deleted = false WHERE t.deleted = false AND t.id = ? AND t.client_code = ? AND t2.client_code = ? AND t1.role_id = t.id ORDER BY t2.id ASC""",
                sql.substring(fromIndex + 1));
    }

    @Test
    @DisplayName("镜像 RoleCodeService#findAllByRole: 角色权限码联查, 输出权限码全部列")
    void roleCodeFindAllByRole() {
        Long roleId = 1L;
        DaxLambdaJoinWrapper<Role> wrapper = new DaxLambdaJoinWrapper<Role>()
                .selectAll(PermCodeData.class)
                // 角色权限码关联
                .innerJoin(RoleCode.class, RoleCode::getRoleId, Role::getId)
                // 权限码信息
                .innerJoin(PermCodeData.class, PermCodeData::getId, RoleCode::getCodeId)
                .eq(RoleCode::getRoleId, roleId);

        assertEquals("""
                SELECT t2.id,t2.code,t2.i18n_key,t2.menu_code,t2.internal,t2.remark,t2.deleted,t2.last_modifier,t2.last_modified_time,t2.version,t2.creator,t2.create_time FROM iam_role t INNER JOIN iam_role_code t1 ON t1.role_id = t.id INNER JOIN iam_perm_code t2 ON t2.id = t1.code_id AND t2.deleted = false WHERE t.deleted = false AND t1.role_id = ?""",
                renderSql(roleList, wrapper));
    }

    @Test
    @DisplayName("镜像 RoleCodeService#findCodesByRole: 角色权限码联查, 只输出权限码列")
    void roleCodeFindCodesByRole() {
        Long roleId = 1L;
        DaxLambdaJoinWrapper<Role> wrapper = new DaxLambdaJoinWrapper<Role>()
                .select(PermCodeData::getCode)
                // 角色权限码关联
                .innerJoin(RoleCode.class, RoleCode::getRoleId, Role::getId)
                // 权限码信息
                .innerJoin(PermCodeData.class, PermCodeData::getId, RoleCode::getCodeId)
                .eq(RoleCode::getRoleId, roleId);

        assertEquals("""
                SELECT t2.code FROM iam_role t INNER JOIN iam_role_code t1 ON t1.role_id = t.id INNER JOIN iam_perm_code t2 ON t2.id = t1.code_id AND t2.deleted = false WHERE t.deleted = false AND t1.role_id = ?""",
                renderSql(roleList, wrapper));
    }

    // ==================== LoginLockService ====================

    @Test
    @DisplayName("镜像 LoginLockService#buildWrapper: 无筛选条件, 无锁定状态")
    void loginLockPage_noFilter() {
        DaxLambdaJoinWrapper<UserPasswordSecurity> wrapper =
                buildLoginLockWrapper(false, null, false, null, false, null, null, NOW);

        assertEquals(PASSWORD_SECURITY_HEAD
                        + " WHERE t.deleted = false AND (t.lock_time IS NOT NULL OR t.password_error_count > ?)"
                        + " ORDER BY t.last_failure_time DESC",
                renderSql(passwordSecurityList, wrapper));
    }

    @Test
    @DisplayName("镜像 LoginLockService#buildWrapper + applyStatusFilter: 全部筛选条件开启, 锁定中")
    void loginLockPage_allFiltersLocked() {
        DaxLambdaJoinWrapper<UserPasswordSecurity> wrapper = buildLoginLockWrapper(
                true, "张", true, "bootx", true, "admin", LockStatus.LOCKED.code, NOW);

        assertEquals(PASSWORD_SECURITY_HEAD
                        + lockAllFiltersWhere("AND t.lock_time IS NOT NULL AND t.lock_time > ?"),
                renderSql(passwordSecurityList, wrapper));
    }

    @Test
    @DisplayName("镜像 LoginLockService#buildWrapper + applyStatusFilter: 全部筛选条件开启, 已到期")
    void loginLockPage_statusExpired() {
        DaxLambdaJoinWrapper<UserPasswordSecurity> wrapper = buildLoginLockWrapper(
                true, "张", true, "bootx", true, "admin", LockStatus.EXPIRED.code, NOW);

        assertEquals(PASSWORD_SECURITY_HEAD
                        + lockAllFiltersWhere("AND t.lock_time IS NOT NULL AND t.lock_time <= ?"),
                renderSql(passwordSecurityList, wrapper));
    }

    @Test
    @DisplayName("镜像 LoginLockService#buildWrapper + applyStatusFilter: 全部筛选条件开启, 计数中")
    void loginLockPage_statusCounting() {
        DaxLambdaJoinWrapper<UserPasswordSecurity> wrapper = buildLoginLockWrapper(
                true, "张", true, "bootx", true, "admin", LockStatus.COUNTING.code, NOW);

        assertEquals(PASSWORD_SECURITY_HEAD
                        + lockAllFiltersWhere("AND t.lock_time IS NULL AND t.password_error_count > ?"),
                renderSql(passwordSecurityList, wrapper));
    }

    // ==================== 商户 ====================

    @Test
    @DisplayName("镜像 MerchantAdminService#page: 商户分页, 全部筛选条件开启")
    void merchantAdminPage_allFilters() {
        DaxLambdaJoinWrapper<MerchantInfo> wrapper = buildMerchantAdminWrapper(
                "M0001", "商户", "ENTERPRISE", "ENABLE");

        assertEquals(MERCHANT_HEAD
                        + " WHERE t.deleted = false AND t.mch_no = ? AND t.mch_name LIKE ? AND t.subject_type = ?"
                        + " AND t.status = ?",
                renderSql(merchantInfoList, wrapper));
    }

    @Test
    @DisplayName("镜像 MerchantAdminService#page: 商户分页, 仅名称筛选")
    void merchantAdminPage_nameOnly() {
        DaxLambdaJoinWrapper<MerchantInfo> wrapper = buildMerchantAdminWrapper(null, "商户", null, null);

        assertEquals(MERCHANT_HEAD + " WHERE t.deleted = false AND t.mch_name LIKE ?",
                renderSql(merchantInfoList, wrapper));
    }

    @Test
    @DisplayName("镜像 MerchantUserAdminService#page: 商户用户分页, 全部筛选条件开启")
    void merchantUserAdminPage_allFilters() {
        String mchNo = "M0001";
        String status = "normal";
        String name = "张";
        String account = "bootx";
        DaxLambdaJoinWrapper<UserInfo> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.innerJoin(MerchantUser.class, MerchantUser::getUserId, UserInfo::getId)
                .innerJoin(MerchantInfo.class, MerchantInfo::getMchNo, MerchantUser::getMchNo)
                .selectAll(UserInfo.class)
                .select(MerchantUser::isAdministrator)
                .select(MerchantInfo::getMchNo)
                .select(MerchantInfo::getMchName)
                .eq(true, MerchantInfo::getMchNo, mchNo)
                .eq(true, UserInfo::getStatus, status)
                .like(true, UserInfo::getName, name)
                .like(true, UserInfo::getAccount, account);

        assertEquals("""
                SELECT t.id,t.name,t.client_code,t.account,t.password,t.phone,t.email,t.administrator,t.status,t.deleted,t.last_modifier,t.last_modified_time,t.version,t.creator,t.create_time,t1.administrator,t2.mch_no,t2.mch_name FROM iam_user_info t INNER JOIN mch_user t1 ON t1.user_id = t.id INNER JOIN mch_info t2 ON t2.mch_no = t1.mch_no AND t2.deleted = false WHERE t.deleted = false AND t2.mch_no = ? AND t.status = ? AND t.name LIKE ? AND t.account LIKE ?""",
                renderSql(userInfoList, wrapper));
    }
}
