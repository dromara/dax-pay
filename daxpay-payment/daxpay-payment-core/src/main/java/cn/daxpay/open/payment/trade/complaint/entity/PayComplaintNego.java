package cn.daxpay.open.payment.trade.complaint.entity;

import cn.daxpay.open.payment.common.entity.MchBaseEntity;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintNegoDirectionEnum;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// # 投诉协商记录
///
/// 投诉单下的协商时间线: 用户留言与商家回复统一落库,
/// 同步记录(source=sync)带 channelNegoId 幂等, 本地回复(source=local)记录操作人。
/// 与 [PayComplaint] 一对多。
@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
@TableName("pay_complaint_nego")
public class PayComplaintNego extends MchBaseEntity {

    /// 投诉单主表ID(pay_complaint.id)
    @TableField(updateStrategy = FieldStrategy.NEVER)
    private Long complaintId;

    /// 协商方向
    /// @see ComplaintNegoDirectionEnum
    private String direction;

    /// 留言内容
    private String content;

    /// 图片凭证 ID 列表(JSON 数组字符串, 通道 media_id/image_id)
    private String imageIds;

    /// 记录来源: SYNC-通道同步 / LOCAL-本地回复
    private String source;

    /// 渠道协商记录ID(同步记录来自通道, 本地回复为空)
    @TableField(updateStrategy = FieldStrategy.NEVER)
    private String channelNegoId;

    /// 处理人ID(本地回复时记录)
    private Long operatorId;

    /// 处理人名称(本地回复时记录)
    private String operatorName;

    /// 协商发生时间(渠道侧时间, 本地回复为操作时间)
    private OffsetDateTime negoTime;
}
