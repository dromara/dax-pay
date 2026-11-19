package cn.daxpay.open.plugin.ai.dao;

import cn.daxpay.open.plugin.ai.entity.AiChatMessage;
import com.github.yulichang.base.MPJBaseMapper;
import org.apache.ibatis.annotations.Mapper;

/// # AI 消息 Mapper
///
@Mapper
public interface AiChatMessageMapper extends MPJBaseMapper<AiChatMessage> {
}
