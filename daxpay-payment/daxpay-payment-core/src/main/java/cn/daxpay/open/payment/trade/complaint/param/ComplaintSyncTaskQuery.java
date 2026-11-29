package cn.daxpay.open.payment.trade.complaint.param;

import cn.daxpay.open.platform.core.annotation.QueryParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 投诉同步任务查询参数(管理)
///
/// 字段名即查询列(QueryGenerator 按下划线转换生成条件), 必须与实体
/// [cn.daxpay.open.payment.trade.complaint.entity.PayComplaintSyncTask] 字段同名。
@Data
@Accessors(chain = true)
@Schema(title = "投诉同步任务查询参数")
public class ComplaintSyncTaskQuery {

    /// 触发方式
    @QueryParam(type = QueryParam.CompareTypeEnum.EQ)
    @Schema(description = "触发方式")
    private String triggerType;

    /// 任务状态
    @QueryParam(type = QueryParam.CompareTypeEnum.EQ)
    @Schema(description = "任务状态")
    private String status;
}
