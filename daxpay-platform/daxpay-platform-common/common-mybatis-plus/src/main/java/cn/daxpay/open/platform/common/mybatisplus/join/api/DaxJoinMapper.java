package cn.daxpay.open.platform.common.mybatisplus.join.api;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import cn.daxpay.open.platform.common.mybatisplus.join.constant.DaxJoinConstant;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/// # 多表查询 Mapper 接口
///
/// 由 [cn.daxpay.open.platform.common.mybatisplus.join.injector.DaxJoinSqlInjector] 注入对应的 MappedStatement。
/// 方法名与参数顺序与 MyBatis-Plus-Join 保持一致, 业务侧迁移只需替换接口类型。
///
/// 动态结果类([#selectJoinOne]、[#selectJoinList]、[#selectJoinPage])由
/// [cn.daxpay.open.platform.common.mybatisplus.join.interceptor.DaxJoinResultInterceptor] 在运行时按传入的
/// `clazz` 参数重建 ResultMap; [#selectJoinMap] 系列直接返回 Map。
///
/// @param <T> 主表实体类型
public interface DaxJoinMapper<T> extends BaseMapper<T> {

    /// 连表查询总记录数
    Long selectJoinCount(@Param(Constants.WRAPPER) DaxJoinWrapper wrapper);

    /// 连表查询返回一条记录
    <DTO> DTO selectJoinOne(@Param(DaxJoinConstant.RESULT_TYPE_CLASS) Class<DTO> clazz,
                            @Param(Constants.WRAPPER) DaxJoinWrapper wrapper);

    /// 连表查询返回集合
    <DTO> List<DTO> selectJoinList(@Param(DaxJoinConstant.RESULT_TYPE_CLASS) Class<DTO> clazz,
                                   @Param(Constants.WRAPPER) DaxJoinWrapper wrapper);

    /// 连表查询返回集合并分页
    <DTO, P extends IPage<DTO>> P selectJoinPage(P page,
                                                 @Param(DaxJoinConstant.RESULT_TYPE_CLASS) Class<DTO> clazz,
                                                 @Param(Constants.WRAPPER) DaxJoinWrapper wrapper);

    /// 连表查询返回 Map
    Map<String, Object> selectJoinMap(@Param(Constants.WRAPPER) DaxJoinWrapper wrapper);

    /// 连表查询返回 Map 集合
    List<Map<String, Object>> selectJoinMaps(@Param(Constants.WRAPPER) DaxJoinWrapper wrapper);

    /// 连表查询返回 Map 集合并分页
    <P extends IPage<Map<String, Object>>> P selectJoinMapsPage(P page,
                                                                @Param(Constants.WRAPPER) DaxJoinWrapper wrapper);
}
