package cn.daxpay.open.payment.trade.alloc.group.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

/// # 分账组详情结果(含成员列表)
///
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Schema(title = "分账组详情结果")
public class AllocGroupDetailResult extends AllocGroupResult {

    /// 成员列表
    @Schema(description = "成员列表")
    private List<AllocGroupMemberResult> members = new ArrayList<>();
}
