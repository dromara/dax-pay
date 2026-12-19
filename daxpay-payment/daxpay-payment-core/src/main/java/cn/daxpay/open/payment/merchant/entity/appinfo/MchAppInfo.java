package cn.daxpay.open.payment.merchant.entity.appinfo;

import cn.daxpay.open.platform.common.mybatisplus.function.ToResult;
import cn.daxpay.open.payment.common.entity.MchBaseEntity;
import cn.daxpay.open.payment.merchant.convert.appinfo.MchAppInfoConvert;
import cn.daxpay.open.platform.core.enums.merchant.MchAppStatusEnum;
import cn.daxpay.open.payment.merchant.result.appinfo.MchAppInfoResult;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

/// # 商户应用信息
///
@EqualsAndHashCode(callSuper = true)
@Data
@FieldNameConstants
@Accessors(chain = true)
@TableName("mch_app_info")
public class MchAppInfo extends MchBaseEntity implements ToResult<MchAppInfoResult> {

    /// 应用号
    @TableField(updateStrategy = FieldStrategy.NEVER, fill = FieldFill.INSERT)
    private String appId;

    /// 应用名称
    private String appName;

    /// 应用状态
    /// @see MchAppStatusEnum
    private String status;

    /// 是否默认应用(同商户至多一个; 支付未指定 appId 时回落)
    private boolean defaultApp;

    /// 码牌扫码付默认分账(该应用下码牌未单独配置时生效; 产品不支持分账时下单自动降级)
    // 只允许专用 updateAllocation 定向写入，普通编辑或设置默认应用不回写旧值。
    @TableField(updateStrategy = FieldStrategy.NEVER)
    private boolean allocation;

    @Override
    public MchAppInfoResult toResult() {
        return MchAppInfoConvert.CONVERT.toResult(this);
    }
}
