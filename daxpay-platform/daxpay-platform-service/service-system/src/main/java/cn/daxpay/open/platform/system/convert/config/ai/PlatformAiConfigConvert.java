package cn.daxpay.open.platform.system.convert.config.ai;

import cn.daxpay.open.platform.system.entity.config.platform.ai.PlatformAiConfig;
import cn.daxpay.open.platform.system.param.config.ai.PlatformAiConfigParam;
import cn.daxpay.open.platform.system.result.config.ai.PlatformAiConfigResult;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/// # 平台AI模型配置转换
///
@Mapper
public interface PlatformAiConfigConvert {
    PlatformAiConfigConvert CONVERT = Mappers.getMapper(PlatformAiConfigConvert.class);

    PlatformAiConfigResult toResult(PlatformAiConfig data);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void copy(PlatformAiConfigParam param, @MappingTarget PlatformAiConfig data);
}
