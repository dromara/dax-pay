package cn.daxpay.open.payment.trade.alloc.auto.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 自动分账任务查询参数
///
/// [tradeNo] 模糊匹配, 其余等值筛选; [appId] 不是任务表字段, 由服务层按规则回查换算成规则集合
/// (规则已删除的任务不命中应用号筛选); 商户端由服务层强制登录商户号, 运营端 [mchNo] 可空(跨商户查询)。
@Data
@Accessors(chain = true)
@Schema(title = "自动分账任务查询参数")
public class AllocAutoTaskQuery {

    /// 商户编号(运营端筛选, 商户端由服务层强制覆盖)
    @Schema(description = "商户编号")
    private String mchNo;

    /// 支付交易号(模糊匹配)
    @Schema(description = "支付交易号")
    private String tradeNo;

    /// 任务状态
    /// @see cn.daxpay.open.payment.trade.alloc.auto.enums.AllocAutoTaskStatusEnum
    @Schema(description = "任务状态")
    private String status;

    /// 通道商户号
    @Schema(description = "通道商户号")
    private String channelMchNo;

    /// 应用号(按规则回查换算, 规则已删除的任务不命中)
    @Schema(description = "应用号")
    private String appId;

    /// 页码(前端 pageNo 口径; 未传时取 PageParam.current)
    @Schema(description = "页码")
    private Integer pageNo;

    /// 每页条数(前端 pageSize 口径; 未传时取 PageParam.size)
    @Schema(description = "每页条数")
    private Integer pageSize;
}
