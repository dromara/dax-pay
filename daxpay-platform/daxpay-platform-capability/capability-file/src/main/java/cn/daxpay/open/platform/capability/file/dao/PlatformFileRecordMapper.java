package cn.daxpay.open.platform.capability.file.dao;

import cn.daxpay.open.platform.capability.file.entity.PlatformFileRecord;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 平台文件记录Mapper
///
@Mapper
public interface PlatformFileRecordMapper extends DaxJoinMapper<PlatformFileRecord> {

}
