package cn.daxpay.open.payment.trade.alloc.group.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 分账组查询参数
///
/// [#keyword] 同时匹配分账组名称与分账组编号(OR LIKE);
/// 商户端由服务层强制登录商户号, 运营端 [#mchNo] 可空(跨商户查询)。
@Data
@Accessors(chain = true)
@Schema(title = "分账组查询参数")
public class AllocGroupQuery {

    /// 商户编号(运营端筛选, 商户端忽略)
    @Schema(description = "商户编号")
    private String mchNo;

    /// 通道商户号(通道商户工作台带参跳入)
    @Schema(description = "通道商户号")
    private String channelMchNo;

    /// 关键字(分账组名称/编号)
    @Schema(description = "关键字")
    private String keyword;

    /// 页码(前端 pageNo 口径; 未传时取 PageParam.current)
    @Schema(description = "页码")
    private Integer pageNo;

    /// 每页条数(前端 pageSize 口径; 未传时取 PageParam.size)
    @Schema(description = "每页条数")
    private Integer pageSize;
}
