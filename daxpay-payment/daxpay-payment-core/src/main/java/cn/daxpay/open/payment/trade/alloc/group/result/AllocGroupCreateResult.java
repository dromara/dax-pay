package cn.daxpay.open.payment.trade.alloc.group.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 分账组创建结果
///
/// 新建(可带成员)后只返回组的定位标识, 供前端跳转详情或继续维护成员。
@Data
@Accessors(chain = true)
@Schema(title = "分账组创建结果")
public class AllocGroupCreateResult {

    /// 主键
    @Schema(description = "主键")
    private Long id;

    /// 分账组编号
    @Schema(description = "分账组编号")
    private String groupNo;
}
