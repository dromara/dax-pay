package cn.daxpay.open.payment.app.admin.service.merchant.info;

import cn.daxpay.open.payment.admin.service.merchant.info.MerchantAdminService;
import cn.daxpay.open.payment.merchant.param.info.MerchantInfoParam;
import cn.daxpay.open.payment.merchant.param.info.MerchantInfoQuery;
import cn.daxpay.open.payment.merchant.param.info.MerchantRegisterParam;
import cn.daxpay.open.payment.merchant.result.info.MerchantInfoResult;
import cn.daxpay.open.payment.merchant.result.info.MerchantOptionResult;
import cn.daxpay.open.platform.core.rest.dto.LabelValue;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.platform.iam.result.user.UserPasswordResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/// # 运营移动端-商户服务
///
/// 转发至 [MerchantAdminService]
@Service
@RequiredArgsConstructor
public class AppAdminMerchantService {

    private final MerchantAdminService merchantAdminService;

    /// 新增商户
    public UserPasswordResult add(MerchantRegisterParam param) {
        return merchantAdminService.add(param);
    }

    /// 修改商户
    public void update(MerchantInfoParam param) {
        merchantAdminService.update(param);
    }

    /// 商户分页
    public PageResult<MerchantInfoResult> page(PageParam pageParam, MerchantInfoQuery param) {
        return merchantAdminService.page(pageParam, param);
    }

    /// 商户下拉选项(远程搜索)
    ///
    /// 直接委托 [MerchantAdminService#options], 与 Web 端同源同口径;
    /// 开源版无代理商维度, 方法仅三参。
    public PageResult<MerchantOptionResult> options(String keyword, boolean includeDisabled, Integer limit) {
        return merchantAdminService.options(keyword, includeDisabled, limit);
    }

    /// 根据 id 查询
    public MerchantInfoResult findById(Long id) {
        return merchantAdminService.findById(id);
    }

    /// 根据商户号查询
    public MerchantInfoResult findByMchNo(String mchNo) {
        return merchantAdminService.findByMchNo(mchNo);
    }

    /// 删除商户
    public void delete(Long id) {
        merchantAdminService.delete(id);
    }

    /// 启用商户
    public void enable(Long id) {
        merchantAdminService.enable(id);
    }

    /// 禁用商户
    public void disable(Long id) {
        merchantAdminService.disable(id);
    }

    /// 商户下拉
    public List<LabelValue> dropdown(boolean includeDisabled) {
        return merchantAdminService.dropdown(includeDisabled);
    }
}
