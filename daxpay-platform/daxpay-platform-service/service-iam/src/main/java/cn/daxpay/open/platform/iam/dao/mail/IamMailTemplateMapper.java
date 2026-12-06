package cn.daxpay.open.platform.iam.dao.mail;

import cn.daxpay.open.platform.iam.entity.mail.IamMailTemplate;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// 邮件模板自定义
@Mapper
public interface IamMailTemplateMapper extends DaxJoinMapper<IamMailTemplate> {
}
