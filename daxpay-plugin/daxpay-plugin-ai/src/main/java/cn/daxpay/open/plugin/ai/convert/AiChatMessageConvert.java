package cn.daxpay.open.plugin.ai.convert;

import cn.daxpay.open.plugin.ai.entity.AiChatMessage;
import cn.daxpay.open.plugin.ai.result.AiChatMessageResult;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/// # AI 消息转换
///
@Mapper
public interface AiChatMessageConvert {
    AiChatMessageConvert CONVERT = Mappers.getMapper(AiChatMessageConvert.class);

    AiChatMessageResult toResult(AiChatMessage entity);
}
