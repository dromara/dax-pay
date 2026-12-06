package cn.daxpay.open.platform.notify.dao.mail;

import cn.daxpay.open.platform.notify.entity.mail.NotifyMailRecord;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// 邮件发送记录
@Mapper
public interface NotifyMailRecordMapper extends DaxJoinMapper<NotifyMailRecord> {

}
