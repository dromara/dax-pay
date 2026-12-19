package cn.daxpay.open.payment.trade.order.param;

import cn.daxpay.open.platform.core.annotation.QueryParam;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

/// 订单分页与导出共用排序。排序参数不作为业务筛选条件。
@Data
public abstract class OrderListQuery {

    @QueryParam(ignore = true)
    @Schema(description = "按列表字段排序，默认 createTime")
    private String orderSortField;

    @QueryParam(ignore = true)
    @Schema(description = "排序方向，asc 或 desc，默认 desc")
    private String orderSortDirection;

    /// 子类仅声明本订单表可排序的金额、时间列。创建时间所有列表均支持。
    protected Map<String, String> sortColumns() {
        return Map.of("amount", "amount");
    }

    /// 仅使用白名单中的列名和固定方向，未知参数回退创建时间倒序。
    /// PostgreSQL 倒序默认把空值放在最前，因此显式指定 NULLS LAST。
    public <T> QueryWrapper<T> applyOrder(QueryWrapper<T> wrapper) {
        String column = orderSortField == null || "createTime".equals(orderSortField)
                ? "create_time" : sortColumns().get(orderSortField);
        boolean asc = column != null && "asc".equals(orderSortDirection);
        if (column == null || (!asc && !"desc".equals(orderSortDirection))) {
            column = "create_time";
        }
        return wrapper.last("ORDER BY " + column + (asc ? " ASC" : " DESC") + " NULLS LAST, id DESC");
    }
}
