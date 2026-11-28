package cn.daxpay.open.payment.trade.complaint.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 投诉凭证图片上传参数
///
@Data
@Accessors(chain = true)
@Schema(title = "投诉凭证图片上传参数")
public class ComplaintUploadImageParam {

    /// 投诉单ID(定位通道/凭证)
    @NotNull(message = "{validation.field.id.notNull}")
    @Schema(description = "投诉单ID")
    private Long complaintId;

    /// 图片文件名(含扩展名)
    @NotBlank(message = "{validation.field.fileName.notBlank}")
    @Schema(description = "图片文件名(含扩展名)")
    private String fileName;

    /// 图片内容(Base64)
    @NotBlank(message = "{validation.field.fileContent.notBlank}")
    @Schema(description = "图片内容(Base64)")
    private String fileBase64;
}
