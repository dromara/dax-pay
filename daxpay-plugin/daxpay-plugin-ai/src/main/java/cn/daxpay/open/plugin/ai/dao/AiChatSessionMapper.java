package cn.daxpay.open.plugin.ai.dao;

import cn.daxpay.open.plugin.ai.entity.AiChatSession;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # AI 会话 Mapper
///
@Mapper
public interface AiChatSessionMapper extends DaxJoinMapper<AiChatSession> {
}
