package cn.daxpay.open.plugin.ai;

import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

/// # AI 助手插件自动配置
///
/// 提供 AI 对话端点(同步/流式)、会话管理与只读查询工具, 模型配置来自平台加密配置(platform/config/ai)
@AutoConfiguration
@MapperScan(annotationClass = Mapper.class)
@ComponentScan
public class AiPluginApp {
}
