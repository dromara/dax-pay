package cn.daxpay.open.payment.trade.alloc.group.entity;

import cn.daxpay.open.payment.common.entity.MchBaseEntity;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/// # 分账组
///
/// 一组"接收方 + 比例"的预设, 归属通道商户(与接收方档案同维度), 供按组分账与自动分账引用。
/// 每通道商户至多一个默认组([#defaultGroup]), 由部分唯一索引 uk_pay_alloc_group_default 兜底。
///
/// [#totalRatio] 为成员比例合计(万分比), 成员增删改后由
/// [cn.daxpay.open.payment.trade.alloc.group.service.AllocGroupService] 重算并回写。
///
/// 运营端(admin)不装载商户上下文, insert 时必须显式 [MchBaseEntity#setMchNo]。
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("pay_alloc_group")
public class AllocGroup extends MchBaseEntity {

    /// 通道商户号(关联通用通道商户主表, 建组后不可变更)
    @TableField(updateStrategy = FieldStrategy.NEVER)
    private String channelMchNo;

    /// 分账组编号(平台生成, 全局唯一)
    @TableField(updateStrategy = FieldStrategy.NEVER)
    private String groupNo;

    /// 分账组名称(同通道商户下唯一)
    private String name;

    /// 成员比例合计(万分比, 0~10000)
    private Integer totalRatio = 0;

    /// 是否默认组(每通道商户至多一个)
    private Boolean defaultGroup = false;
}
