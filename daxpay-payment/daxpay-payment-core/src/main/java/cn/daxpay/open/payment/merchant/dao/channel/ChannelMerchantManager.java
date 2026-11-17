package cn.daxpay.open.payment.merchant.dao.channel;

import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import cn.daxpay.open.platform.common.mybatisplus.query.generator.QueryGenerator;
import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.annotation.IgnoreTenant;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.payment.merchant.param.channel.ChannelMerchantQuery;
import cn.daxpay.open.payment.merchant.service.config.MchProductAuthService;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/// # 通道商户管理
///
@Slf4j
@Service
@RequiredArgsConstructor
public class ChannelMerchantManager extends BaseManager<ChannelMerchantMapper, ChannelMerchant> {

    private final MchProductAuthService mchProductAuthService;

    /// 保存(商户支付产品授权收口)
    ///
    /// 全部通道创建服务统一经此写通用通道商户表, 在此对商户支付产品授权做统一校验:
    /// 运营端代建同样受限, 防止绕过商户产品授权配置给封禁商户开通通道;
    /// 授权只控「能不能开通」, 存量通道商户不受影响, 也不回收。
    /// 产品编码为空或未知编码不在此拦截, 由通道创建服务自身的参数校验兜底。
    @Override
    public int save(ChannelMerchant entity) {
        String product = entity.getProduct();
        ProductEnum productEnum = ProductEnum.findByCodeOrNull(product);
        if (StrUtil.isNotBlank(product) && productEnum != null) {
            // 产品 -> 通道换算后校验商户支付产品授权
            mchProductAuthService.assertProductEnabled(entity.getMchNo(), productEnum.getChannel(), product);
        }
        return super.save(entity);
    }

    /// 分页
    public Page<ChannelMerchant> page(PageParam pageParam, ChannelMerchantQuery query){
        Page<ChannelMerchant> mpPage = MpUtil.getMpPage(pageParam, ChannelMerchant.class);
        QueryWrapper<ChannelMerchant> generator = QueryGenerator.generator(query);
        return this.page(mpPage,generator);
    }

    /// 判断商户是否拥有该通道商户
    public boolean checkMchHasChannel(String mchNo, String channelMchNo, String product){
        return this.lambdaQuery()
                .eq(ChannelMerchant::getMchNo, mchNo)
                .eq(ChannelMerchant::getChannelMchNo, channelMchNo)
                .eq(ChannelMerchant::getProduct, product)
                .exists();
    }

    /// 根据商户号和支付产品下拉
    public List<ChannelMerchant> findAllByMchNoAndProduct(String mchNo, String product){
        return this.lambdaQuery()
                .eq(ChannelMerchant::getMchNo, mchNo)
                .eq(ChannelMerchant::getProduct, product)
                .list();
    }

    /// 根据商户号查询所有通道商户
    public List<ChannelMerchant> findAllByMchNo(String mchNo){
        return this.lambdaQuery()
                .eq(ChannelMerchant::getMchNo, mchNo)
                .list();
    }

    /// 根据商户号与通道商户号查询唯一通道商户(不存在返回 empty)
    public Optional<ChannelMerchant> findByMchNoAndChannelMchNo(String mchNo, String channelMchNo){
        return this.lambdaQuery()
                .eq(ChannelMerchant::getMchNo, mchNo)
                .eq(ChannelMerchant::getChannelMchNo, channelMchNo)
                .oneOpt();
    }

    /// 根据通道商户号查询唯一通道商户(通道商户号为系统生成号, 全局唯一, 不存在返回 empty)
    public Optional<ChannelMerchant> findByChannelMchNo(String channelMchNo){
        return this.lambdaQuery()
                .eq(ChannelMerchant::getChannelMchNo, channelMchNo)
                .oneOpt();
    }

    /// 根据通道商户号查询唯一通道商户(认证引导场景, 忽略租户隔离)
    ///
    /// 用于 OAuth 回调等无 mchNo 上下文的引导阶段(微信直连/服务商扫码认证),
    /// channelMchNo 为系统生成全局唯一号, 可独立定位行。须经 Spring 注入的 Bean 外部调用
    /// (同类 this 自调用不走 AOP)。配置态/已装载上下文的场景请用 [#findByChannelMchNo]。
    @IgnoreTenant
    public Optional<ChannelMerchant> findByChannelMchNoNotTenant(String channelMchNo) {
        return findByChannelMchNo(channelMchNo);
    }

    /// 通道商户号 → 产品编码；不存在返回 null（配置单条候选/反推用，仅单次路径）
    public String findProductByChannelMchNo(String channelMchNo) {
        if (StrUtil.isBlank(channelMchNo)) {
            return null;
        }
        return findByChannelMchNo(channelMchNo)
                .map(ChannelMerchant::getProduct)
                .orElse(null);
    }

    /// 通道商户号 → 产品编码；空白或不存在抛业务异常（运行时路由用，仅单次路径）
    public String requireProductByChannelMchNo(String channelMchNo) {
        if (StrUtil.isBlank(channelMchNo)) {
            // 路由: 通道商户号不能为空
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "pay.route.error.channelMchNoRequired");
        }
        return findByChannelMchNo(channelMchNo)
                .map(ChannelMerchant::getProduct)
                // 路由: 通道商户不存在
                .orElseThrow(() -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                        "pay.route.error.channelMchNotExist", channelMchNo));
    }

    /// 统计商户下通道商户数(存量总数, 不限启用状态; 运营端商户工作台磁贴计数用, 逻辑删除自动过滤)
    ///
    /// 显式按 mchNo 过滤, 不依赖租户自动拼接: 运营端无商户上下文(租户拦截整体放开)。
    public long countByMchNo(String mchNo) {
        return lambdaQuery()
                .eq(ChannelMerchant::getMchNo, mchNo)
                .count();
    }

    /// 删除前脱敏: 名称替换为已删除标记并强制停用(逻辑删前置动作, 防库内残留)
    public void sanitizeByChannelMchNo(String channelMchNo) {
        lambdaUpdate()
                .set(ChannelMerchant::getChannelMerchantName, "已删除-" + channelMchNo)
                .set(ChannelMerchant::getEnable, false)
                .eq(ChannelMerchant::getChannelMchNo, channelMchNo)
                .update();
    }
}
