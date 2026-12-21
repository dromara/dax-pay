package cn.daxpay.open.payment.trade.alloc.auto.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/// # 自动分账规则批量保存参数
///
/// 入口为支付应用「收款场景设置」的自动分账卡片: 顶层 [appId] 为配置所属应用,
/// [rules] 为该应用下的全部规则行(每行一个通道商户, 行内应用号由服务层用顶层值覆盖)。
///
/// 保存语义为全量覆盖: 提交的 rules 即该应用最终保留的规则集合, 未出现在集合中的通道商户规则
/// 做逻辑删除; [rules] 为 null 或空表示清空该应用的全部规则。
@Data
@Accessors(chain = true)
@Schema(title = "更新应用的自动分账规则参数")
public class AllocAutoRuleBatchParam {

    /// 应用号(必填, 应用与通道商户的归属校验在服务层逐行完成)
    @NotBlank(message = "{validation.field.appId.notBlank}")
    @Size(max = 64, message = "{validation.field.appId.size64}")
    @Schema(description = "应用号")
    private String appId;

    /// 规则行集合(全量覆盖; 为空表示清空该应用全部规则)
    @Schema(description = "提交的规则将替换该应用的全部自动分账规则。省略规则列表或传空列表会清空规则。")
    private List<AllocAutoRuleParam> rules;
}
