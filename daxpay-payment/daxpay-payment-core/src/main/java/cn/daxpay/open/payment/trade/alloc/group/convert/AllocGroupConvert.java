package cn.daxpay.open.payment.trade.alloc.group.convert;

import cn.daxpay.open.payment.trade.alloc.group.entity.AllocGroup;
import cn.daxpay.open.payment.trade.alloc.group.entity.AllocGroupMember;
import cn.daxpay.open.payment.trade.alloc.group.result.AllocGroupDetailResult;
import cn.daxpay.open.payment.trade.alloc.group.result.AllocGroupMemberResult;
import cn.daxpay.open.payment.trade.alloc.group.result.AllocGroupOptionResult;
import cn.daxpay.open.payment.trade.alloc.group.result.AllocGroupResult;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

/// # 分账组转换器
///
/// 仅做同名字段映射; 更新时间口径为实体 `lastModifiedTime` → 结果 `updateTime`;
/// 成员数、成员绑定状态等聚合字段由服务层补充。
@Mapper
public interface AllocGroupConvert {

    AllocGroupConvert CONVERT = Mappers.getMapper(AllocGroupConvert.class);

    /// AllocGroup → 列表结果
    @Mapping(target = "updateTime", source = "lastModifiedTime")
    AllocGroupResult toResult(AllocGroup entity);

    /// AllocGroup → 详情结果(成员列表由服务层装配)
    @Mapping(target = "updateTime", source = "lastModifiedTime")
    AllocGroupDetailResult toDetailResult(AllocGroup entity);

    /// AllocGroup → 下拉选项
    AllocGroupOptionResult toOptionResult(AllocGroup entity);

    /// AllocGroupMember → 成员结果(绑定状态由服务层补充)
    AllocGroupMemberResult toMemberResult(AllocGroupMember entity);
}
