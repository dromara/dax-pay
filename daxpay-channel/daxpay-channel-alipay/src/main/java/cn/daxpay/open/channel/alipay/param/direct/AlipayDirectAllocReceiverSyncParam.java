package cn.daxpay.open.channel.alipay.param.direct;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Set;

/// # 确认同步支付宝直连分账接收方
@Data
@Accessors(chain = true)
public class AlipayDirectAllocReceiverSyncParam {

    /// 商户端以登录商户覆盖
    private String mchNo;

    /// 通道商户号
    @NotBlank(message = "{validation.field.channelMerchantNo.notBlank}")
    private String channelMchNo;

    /// 当前通道商户的支付宝应用引用
    @NotNull(message = "{validation.field.appRefId.notNull}")
    private Long appRefId;

    /// 只提交勾选的差异标识，账号、状态等数据以重新查询结果为准
    private Set<String> keys;
}
