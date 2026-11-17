package cn.daxpay.open.payment.merchant.entity.config;

import cn.daxpay.open.platform.common.mybatisplus.base.MpBaseEntity;
import cn.daxpay.open.platform.common.mybatisplus.function.ToResult;
import cn.daxpay.open.payment.merchant.convert.config.MchProductConfigConvert;
import cn.daxpay.open.payment.merchant.result.config.MchProductConfigResult;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/// # 商户支付产品授权配置
///
/// 平台对单个商户的显式覆盖: 有行且 enable=true 为平台开通, enable=false 为平台封禁;
/// 无行则默认放行(仅受平台产品总闸约束)。
///
/// 刻意不继承 [cn.daxpay.open.payment.common.entity.MchBaseEntity]: 本表由运营端写入,
/// 不纳入 mch_no 租户隔离([MchNoTenantLineHandler] 按实体类型拦截),
/// 避免各端交叉读写时被租户插件意外过滤; 所有查询按 mchNo 显式过滤。
/// @see cn.daxpay.open.payment.merchant.service.config.MchProductAuthService
@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
@TableName("mch_product_config")
public class MchProductConfig extends MpBaseEntity implements ToResult<MchProductConfigResult> {

    /// 商户号
    @TableField(updateStrategy = FieldStrategy.NEVER)
    private String mchNo;

    /// 产品编码
    /// @see cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum
    private String product;

    /// 通道编码
    /// @see cn.daxpay.open.platform.core.enums.pay.channel.ChannelEnum
    private String channel;

    /// 是否可用(true=平台开通, false=平台封禁, 优先于默认放行)
    private boolean enable;

    /// 转换
    @Override
    public MchProductConfigResult toResult() {
        return MchProductConfigConvert.CONVERT.toResult(this);
    }
}
