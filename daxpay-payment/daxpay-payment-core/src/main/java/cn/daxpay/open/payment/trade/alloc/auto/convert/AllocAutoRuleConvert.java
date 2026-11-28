package cn.daxpay.open.payment.trade.alloc.auto.convert;

import cn.daxpay.open.payment.trade.alloc.auto.entity.AllocAutoRule;
import cn.daxpay.open.payment.trade.alloc.auto.result.AllocAutoRuleResult;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

/// # 自动分账规则转换器
///
/// 仅做同名字段映射; 更新时间口径为实体 `lastModifiedTime` → 结果 `updateTime`;
/// 应用名/组编号/组名等关联字段由服务层批量补充。
@Mapper
public interface AllocAutoRuleConvert {

    AllocAutoRuleConvert CONVERT = Mappers.getMapper(AllocAutoRuleConvert.class);

    /// AllocAutoRule → 规则结果
    @Mapping(target = "updateTime", source = "lastModifiedTime")
    AllocAutoRuleResult toResult(AllocAutoRule entity);
}
