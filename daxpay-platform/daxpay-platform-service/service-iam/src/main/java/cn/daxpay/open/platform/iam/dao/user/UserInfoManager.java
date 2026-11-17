package cn.daxpay.open.platform.iam.dao.user;

import cn.daxpay.open.platform.common.mybatisplus.base.MpIdEntity;
import cn.daxpay.open.platform.common.mybatisplus.base.MpRealDelEntity;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import cn.daxpay.open.platform.common.mybatisplus.query.generator.QueryGenerator;
import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.iam.code.UserStatusEnum;
import cn.daxpay.open.platform.iam.entity.user.UserInfo;
import cn.daxpay.open.platform.iam.param.user.UserInfoQuery;
import cn.daxpay.open.platform.capability.auth.util.SecurityUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Objects;

/// # 用户信息
///
@Repository
@RequiredArgsConstructor
public class UserInfoManager extends BaseManager<UserInfoMapper, UserInfo> {

    public boolean existsByAccount(String account) {
        return existedByField(UserInfo::getAccount, account);
    }

    public boolean existsByAccount(String account, Long id) {
        return existedByField(UserInfo::getAccount, account, id);
    }

    /// 按终端+账号校验是否存在（终端维度唯一性）
    public boolean existsByClientCodeAndAccount(String clientCode, String account) {
        return lambdaQuery()
                .eq(UserInfo::getClientCode, clientCode)
                .eq(UserInfo::getAccount, account)
                .exists();
    }

    /// 按终端+账号校验是否存在，排除指定用户ID（编辑时防重）
    public boolean existsByClientCodeAndAccount(String clientCode, String account, Long excludeId) {
        return lambdaQuery()
                .eq(UserInfo::getClientCode, clientCode)
                .eq(UserInfo::getAccount, account)
                .ne(MpIdEntity::getId, excludeId)
                .exists();
    }

    public boolean existsByEmail(String email) {
        return existedByField(UserInfo::getEmail, email);
    }

    public boolean existsByEmail(String email, Long id) {
        return existedByField(UserInfo::getEmail, email, id);
    }

    /// 按终端+邮箱校验是否存在（终端维度唯一性）
    public boolean existsByClientCodeAndEmail(String clientCode, String email) {
        if (Objects.isNull(email) || email.isBlank()) {
            return false;
        }
        return lambdaQuery()
                .eq(UserInfo::getClientCode, clientCode)
                .eq(UserInfo::getEmail, email)
                .exists();
    }

    /// 按终端+邮箱校验是否存在，排除指定用户ID（编辑时防重）
    public boolean existsByClientCodeAndEmail(String clientCode, String email, Long excludeId) {
        if (Objects.isNull(email) || email.isBlank()) {
            return false;
        }
        return lambdaQuery()
                .eq(UserInfo::getClientCode, clientCode)
                .eq(UserInfo::getEmail, email)
                .ne(MpIdEntity::getId, excludeId)
                .exists();
    }

    public Optional<UserInfo> findByAccount(String account) {
        return findByField(UserInfo::getAccount, account);
    }

    /// 按终端+账号查询用户（登录认证用）
    public Optional<UserInfo> findByClientCodeAndAccount(String clientCode, String account) {
        return lambdaQuery()
                .eq(UserInfo::getClientCode, clientCode)
                .eq(UserInfo::getAccount, account)
                .oneOpt();
    }

    public Optional<UserInfo> findByEmail(String email) {
        return findByField(UserInfo::getEmail, email);
    }

    /// 按终端+邮箱查询用户（找回密码用, 按端内唯一性至多一条）
    public Optional<UserInfo> findByClientCodeAndEmail(String clientCode, String email) {
        return lambdaQuery()
                .eq(UserInfo::getClientCode, clientCode)
                .eq(UserInfo::getEmail, email)
                .oneOpt();
    }

    /// 管理员用户不显示
    public Page<UserInfo> page(PageParam pageParam, UserInfoQuery query) {
        Page<UserInfo> mpPage = MpUtil.getMpPage(pageParam);
        QueryWrapper<UserInfo> generator = QueryGenerator.generator(query);
        generator.eq(MpUtil.getColumnName(UserInfo::isAdministrator), false);
        return this.page(mpPage, generator);
    }

    public void setUpStatus(Long userId, String status) {
        lambdaUpdate()
                .eq(MpIdEntity::getId, userId)
                .set(UserInfo::getStatus, status)
                .setIncrBy(MpRealDelEntity::getVersion, 1)
                .update();
    }

    /// 批量更新用户状态
    public void setUpStatusBatch(List<Long> userIds, String status) {
        lambdaUpdate()
                .in(MpIdEntity::getId, userIds)
                .set(UserInfo::getStatus, status)
                .set(UserInfo::getLastModifiedTime, OffsetDateTime.now(ZoneOffset.UTC))
                .set(UserInfo::getLastModifier, SecurityUtil.getUserIdOrDefaultId())
                .setIncrBy(MpRealDelEntity::getVersion, 1)
                .update();
    }

    /// 过滤出状态正常的用户ID(站内消息收件人解析用)
    ///
    /// 绑定关系表(商户员工)本身不体现用户停用状态, 投递前需回用户表确认。
    /// @param userIds 待过滤的用户ID(为空返回空列表)
    public List<Long> listEnabledIdsByIds(Collection<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return List.of();
        }
        return lambdaQuery()
                .in(MpIdEntity::getId, userIds)
                .eq(UserInfo::getStatus, UserStatusEnum.NORMAL.getCode())
                .list()
                .stream()
                .map(UserInfo::getId)
                .toList();
    }

    /// 查询指定端全部可用的非超管用户ID(运营端群发通知/告警用)
    ///
    /// 排除内置超管: 超管是运维账号, 业务事件通知不应打扰。
    /// @param clientCode 端编码(admin/merchant)
    public List<Long> listEnabledNonAdminIdsByClientCode(String clientCode) {
        return lambdaQuery()
                .eq(UserInfo::getClientCode, clientCode)
                .eq(UserInfo::isAdministrator, false)
                .eq(UserInfo::getStatus, UserStatusEnum.NORMAL.getCode())
                .list()
                .stream()
                .map(UserInfo::getId)
                .toList();
    }

    /// 查询单个可用用户(显式指定收件人时确认其端编码)
    public Optional<UserInfo> findEnabledById(Long id) {
        return lambdaQuery()
                .eq(MpIdEntity::getId, id)
                .eq(UserInfo::getStatus, UserStatusEnum.NORMAL.getCode())
                .oneOpt();
    }

}
