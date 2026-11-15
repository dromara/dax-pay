package cn.daxpay.open.payment.common.check.app;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 应用支付配置检查结果(B1 场景: 路由/网关聚合/收银台三卡)
///
/// 按应用号检查三块前置配置的完整性, 供运营端与商户端工作台/应用详情渲染配置进度卡。
/// 各块独立判定, 互不影响。
@Data
@Accessors(chain = true)
@Schema(title = "应用支付配置检查结果")
public class AppPayConfigCheckResult {

    /// 支付路由(策略存在且模式下映射明细非空)
    @Schema(description = "支付路由检查块")
    private CheckBlock payRoute;

    /// 网关聚合支付配置(配置存在且客户端环境明细非空; AUTO 深度子表可空)
    @Schema(description = "网关聚合支付配置检查块")
    private CheckBlock gatewayPayConfig;

    /// 收银台支付项(至少配置一项)
    @Schema(description = "收银台支付项检查块")
    private CheckBlock cashier;
}
