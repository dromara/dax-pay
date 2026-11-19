package cn.daxpay.open.plugin.ai.convert;

import cn.daxpay.open.plugin.ai.entity.AiChatSession;
import cn.daxpay.open.plugin.ai.result.AiChatSessionResult;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/// # AI 会话转换
///
@Mapper
public interface AiChatSessionConvert {
    AiChatSessionConvert CONVERT = Mappers.getMapper(AiChatSessionConvert.class);

    AiChatSessionResult toResult(AiChatSession entity);
}
