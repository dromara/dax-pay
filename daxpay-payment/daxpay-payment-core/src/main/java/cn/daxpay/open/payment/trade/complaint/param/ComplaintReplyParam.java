package cn.daxpay.open.payment.trade.complaint.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/// # 投诉回复参数
///
@Data
@Accessors(chain = true)
@Schema(title = "投诉回复参数")
public class ComplaintReplyParam {

    /// 投诉单ID
    @NotNull(message = "{validation.field.id.notNull}")
    @Schema(description = "投诉单ID")
    private Long id;

    /// 回复内容
    @NotBlank(message = "{validation.field.content.notBlank}")
    @Schema(description = "回复内容")
    private String content;

    /// 凭证图片凭证列表(通道自定义编码, 经上传接口取得, 可空)
    @Schema(description = "凭证图片凭证列表")
    private List<String> imageTokens;
}
