package cn.daxpay.open.payment.trade.alloc.group.entity;

import cn.daxpay.open.platform.common.mybatisplus.base.MpBaseEntity;
import cn.daxpay.open.platform.common.mybatisplus.handler.encrypt.DataEncryptTypeHandler;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/// # 分账组成员
///
/// 分账组成员 = 接收方档案引用 + 分账比例(万分比), 与分账组通过 [#groupId] 关联。
/// 接收方档案分散在 6 张通道私有表(微信/支付宝/抖音 直连与服务商 + mock), 无统一主档,
/// 故成员行保存类型/账号/名称/应用号快照, 分账时直接使用; [#receiverRefId] 用于追溯与"是否仍已绑定"校验。
///
/// 子表不参与 mch 行级隔离(继承 [MpBaseEntity]), 租户隔离由主表 [AllocGroup] 承载。
///
/// [#receiverAccount] / [#receiverName] 使用 AES-256-GCM 加密存储(复用 [DataEncryptTypeHandler])。
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName(value = "pay_alloc_group_member", autoResultMap = true)
public class AllocGroupMember extends MpBaseEntity {

    /// 分账组ID(关联 [AllocGroup#getId])
    @TableField(updateStrategy = FieldStrategy.NEVER)
    private Long groupId;

    /// 接收方档案ID(各通道模块私有表主键, 建组后不可变更)
    @TableField(updateStrategy = FieldStrategy.NEVER)
    private Long receiverRefId;

    /// 接收方类型(建组后不可变更)
    /// @see cn.daxpay.open.payment.trade.alloc.enums.AllocReceiverTypeEnum
    @TableField(updateStrategy = FieldStrategy.NEVER)
    private String receiverType;

    /// 接收方账号(AES-256-GCM 加密存储)
    @TableField(typeHandler = DataEncryptTypeHandler.class)
    private String receiverAccount;

    /// 接收方名称(AES-256-GCM 加密存储, 可空)
    @TableField(typeHandler = DataEncryptTypeHandler.class)
    private String receiverName;

    /// 绑定应用AppId(个人类型接收方绑定时的通道应用; 商户类型与无应用维度的通道为空)
    private String channelAppId;

    /// 分账比例(万分比, 0~10000; 0 表示不参与分账)
    private Integer ratio = 0;
}
