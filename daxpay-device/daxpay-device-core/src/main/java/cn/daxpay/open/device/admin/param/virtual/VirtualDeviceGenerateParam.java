package cn.daxpay.open.device.admin.param.virtual;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 虚拟设备生成参数
///
/// 原子生成: 产号(VD+日期+随机段, 台账查重) + 批量入库一个事务完成,
/// 消除"先产号再提交"两步间的并发生成同号缝隙。
/// 可选归属: 传商户号时生成即绑定该商户(应用/门店可选), 为空入平台库存。
@Data
@Accessors(chain = true)
@Schema(title = "虚拟设备生成参数")
public class VirtualDeviceGenerateParam {

    @Schema(description = "批次号(唯一)")
    @NotBlank(message = "{validation.field.batchNo.notBlank}")
    @Size(max = 64, message = "{validation.field.batchNo.size}")
    private String batchNo;

    @Schema(description = "生成数量")
    @NotNull(message = "{validation.field.count.notNull}")
    private Integer count;

    @Schema(description = "绑定商户号(空=平台库存)")
    @Size(max = 64, message = "{validation.field.mchNo.size64}")
    private String mchNo;

    @Schema(description = "关联应用号(仅绑定商户时有效, 空=全部应用)")
    @Size(max = 64, message = "{validation.field.appId.size64}")
    private String appId;

    @Schema(description = "使用门店号(仅绑定商户时有效, 空=商户通用)")
    @Size(max = 64, message = "{validation.field.storeNo.size}")
    private String storeNo;
}
