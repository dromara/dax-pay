package cn.daxpay.open.payment.trade.alloc.auto.convert;

import cn.daxpay.open.payment.trade.alloc.auto.entity.AllocAutoTask;
import cn.daxpay.open.payment.trade.alloc.auto.result.AllocAutoTaskResult;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

/// # 自动分账任务转换器
///
/// 仅做同名字段映射; 更新时间口径为实体 `lastModifiedTime` → 结果 `updateTime`;
/// 应用号与状态名由服务层装配(规则已删除/未知状态为空)。
@Mapper
public interface AllocAutoTaskConvert {

    AllocAutoTaskConvert CONVERT = Mappers.getMapper(AllocAutoTaskConvert.class);

    /// AllocAutoTask → 任务结果
    @Mapping(target = "updateTime", source = "lastModifiedTime")
    AllocAutoTaskResult toResult(AllocAutoTask entity);
}
