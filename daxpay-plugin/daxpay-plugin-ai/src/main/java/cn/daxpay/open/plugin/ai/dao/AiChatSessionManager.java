package cn.daxpay.open.plugin.ai.dao;

import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.plugin.ai.entity.AiChatSession;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Repository;

/// # AI 会话 Manager
///
@Repository
public class AiChatSessionManager extends BaseManager<AiChatSessionMapper, AiChatSession> {

    /// 用户会话分页(按最后消息时间倒序, 最新会话在前)
    public Page<AiChatSession> page(PageParam pageParam, Long userId) {
        Page<AiChatSession> mpPage = MpUtil.getMpPage(pageParam);
        QueryWrapper<AiChatSession> wrapper = new QueryWrapper<>();
        wrapper.lambda()
                .eq(AiChatSession::getUserId, userId)
                .orderByDesc(AiChatSession::getLastMessageTime)
                .orderByDesc(AiChatSession::getId);
        return this.page(mpPage, wrapper);
    }
}
