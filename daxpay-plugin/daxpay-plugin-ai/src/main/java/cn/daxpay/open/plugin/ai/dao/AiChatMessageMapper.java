package cn.daxpay.open.plugin.ai.dao;

import cn.daxpay.open.plugin.ai.entity.AiChatMessage;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # AI 消息 Mapper
///
@Mapper
public interface AiChatMessageMapper extends DaxJoinMapper<AiChatMessage> {
}
