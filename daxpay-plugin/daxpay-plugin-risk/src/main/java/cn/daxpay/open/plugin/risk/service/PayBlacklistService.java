package cn.daxpay.open.plugin.risk.service;

import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.code.PayErrorCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.plugin.risk.convert.PayBlacklistConvert;
import cn.daxpay.open.plugin.risk.dao.PayBlacklistManager;
import cn.daxpay.open.plugin.risk.entity.PayBlacklist;
import cn.daxpay.open.plugin.risk.enums.PayBlacklistStatusEnum;
import cn.daxpay.open.plugin.risk.enums.PayBlacklistTypeEnum;
import cn.daxpay.open.plugin.risk.param.PayBlacklistParam;
import cn.daxpay.open.plugin.risk.param.PayBlacklistQuery;
import cn.daxpay.open.plugin.risk.result.PayBlacklistResult;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/// # 黑名单服务
///
@Service
@RequiredArgsConstructor
public class PayBlacklistService {

    private final PayBlacklistManager payBlacklistManager;

    /// 分页
    public PageResult<PayBlacklistResult> page(PageParam pageParam, PayBlacklistQuery query) {
        return MpUtil.toPageResult(payBlacklistManager.page(pageParam, query));
    }

    /// 详情
    public PayBlacklistResult findById(Long id) {
        return getEntity(id).toResult();
    }

    /// 新增
    @Transactional(rollbackFor = Exception.class)
    public PayBlacklistResult add(PayBlacklistParam param) {
        validateType(param.getType());
        if (StrUtil.isNotBlank(param.getStatus())) {
            validateStatus(param.getStatus());
        }
        normalizeScope(param);
        if (payBlacklistManager.existsDuplicate(param.getType(), param.getValue(), param.getWxAppId(), null)) {
            // 黑名单已存在
            throw new BizInfoException(PayErrorCode.OPERATION_FAIL, "pay.error.risk.blacklistDuplicate");
        }
        PayBlacklist entity = PayBlacklistConvert.CONVERT.toEntity(param);
        if (StrUtil.isBlank(entity.getStatus())) {
            entity.setStatus(PayBlacklistStatusEnum.ENABLE.getCode());
        }
        payBlacklistManager.save(entity);
        return entity.toResult();
    }

    /// 修改（type/value 不可变）
    @Transactional(rollbackFor = Exception.class)
    public void update(PayBlacklistParam param) {
        PayBlacklist entity = getEntity(param.getId());
        String originType = entity.getType();
        String originValue = entity.getValue();
        param.setType(originType);
        normalizeScope(param);
        PayBlacklistConvert.CONVERT.copy(param, entity);
        entity.setType(originType);
        entity.setValue(originValue);
        // MapStruct IGNORE 不会清空 null
        if (!PayBlacklistTypeEnum.WECHAT_OPENID.getCode().equals(originType)) {
            entity.setWxAppId(null);
        } else {
            entity.setWxAppId(StrUtil.trimToNull(param.getWxAppId()));
        }
        if (StrUtil.isNotBlank(param.getStatus())) {
            validateStatus(param.getStatus());
        }
        if (payBlacklistManager.existsDuplicate(entity.getType(), entity.getValue(),
                entity.getWxAppId(), entity.getId())) {
            throw new BizInfoException(PayErrorCode.OPERATION_FAIL, "pay.error.risk.blacklistDuplicate");
        }
        payBlacklistManager.updateById(entity);
    }

    /// 删除
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        getEntity(id);
        payBlacklistManager.deleteById(id);
    }

    /// 查找有效名单行
    public Optional<PayBlacklist> findActive(String type, String value, String wxAppId) {
        return payBlacklistManager.findActiveHit(type, value, wxAppId);
    }

    /// 规范化作用域：微信必须 wxAppId；其它类型强制清空
    private void normalizeScope(PayBlacklistParam param) {
        String type = param.getType();
        if (PayBlacklistTypeEnum.WECHAT_OPENID.getCode().equals(type)) {
            String wxAppId = StrUtil.trimToNull(param.getWxAppId());
            if (StrUtil.isBlank(wxAppId)) {
                throw new BizInfoException(PayErrorCode.OPERATION_FAIL, "pay.error.risk.blacklistWechatAppRequired");
            }
            param.setWxAppId(wxAppId);
            return;
        }
        if (PayBlacklistTypeEnum.IP.getCode().equals(type)
                || PayBlacklistTypeEnum.ALIPAY_USER.getCode().equals(type)
                || PayBlacklistTypeEnum.PROVINCE.getCode().equals(type)
                || PayBlacklistTypeEnum.CITY.getCode().equals(type)) {
            param.setWxAppId(null);
            return;
        }
        throw new BizInfoException(PayErrorCode.OPERATION_FAIL, "pay.error.risk.blacklistTypeInvalid");
    }

    private PayBlacklist getEntity(Long id) {
        return payBlacklistManager.findById(id)
                // 黑名单不存在
                .orElseThrow(() -> new DataNotExistException("pay.error.risk.blacklistNotFound"));
    }

    private void validateType(String type) {
        if (PayBlacklistTypeEnum.findByCode(type).isEmpty()) {
            throw new BizInfoException(PayErrorCode.OPERATION_FAIL, "pay.error.risk.blacklistTypeInvalid");
        }
    }

    private void validateStatus(String status) {
        if (PayBlacklistStatusEnum.findByCode(status).isEmpty()) {
            throw new BizInfoException(PayErrorCode.OPERATION_FAIL, "pay.error.risk.blacklistStatusInvalid");
        }
    }
}
