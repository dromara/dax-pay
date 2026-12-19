package cn.daxpay.open.payment.douyin.entity.channel;

import cn.daxpay.open.payment.common.entity.MchBaseEntity;
import cn.daxpay.open.payment.douyin.convert.channel.DyChannelAppCapabilityConvert;
import cn.daxpay.open.payment.douyin.result.channel.DyChannelAppCapabilityResult;
import cn.daxpay.open.platform.common.mybatisplus.function.ToResult;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/// # 通道商户抖音应用能力绑定
///
/// 同一通道商户的每项支付能力只绑定一个商户应用。
///
@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
@TableName(value = "dy_channel_app_capability", autoResultMap = true)
public class DyChannelAppCapability extends MchBaseEntity implements ToResult<DyChannelAppCapabilityResult> {

    /// 通道商户号
    @TableField(updateStrategy = FieldStrategy.NEVER)
    private String channelMchNo;

    /// 支付能力编码
    /// @see cn.daxpay.open.platform.core.enums.pay.channel.PayCapabilityEnum
    @TableField(updateStrategy = FieldStrategy.NEVER)
    private String capability;

    /// 抖音商户应用主键（可换绑）
    private Long dyAppRefId;

    /// 转换
    @Override
    public DyChannelAppCapabilityResult toResult() {
        return DyChannelAppCapabilityConvert.CONVERT.toResult(this);
    }
}
