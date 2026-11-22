package cn.daxpay.open.platform.system.convert.config.infra;

import cn.daxpay.open.platform.system.entity.config.platform.infra.PlatformDevDebugConfig;
import cn.daxpay.open.platform.system.result.config.infra.PlatformDevDebugConfigResult;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/// # 开发调试配置转换
///
@Mapper
public interface PlatformDevDebugConfigConvert {
    PlatformDevDebugConfigConvert CONVERT = Mappers.getMapper(PlatformDevDebugConfigConvert.class);

    PlatformDevDebugConfigResult toResult(PlatformDevDebugConfig data);
}
