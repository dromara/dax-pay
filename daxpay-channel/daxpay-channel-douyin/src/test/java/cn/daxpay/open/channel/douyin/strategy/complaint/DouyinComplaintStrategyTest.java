package cn.daxpay.open.channel.douyin.strategy.complaint;

import cn.daxpay.open.payment.strategy.complaint.ComplaintAbility;
import cn.daxpay.open.payment.strategy.complaint.ComplaintTimeLimit;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintPlatformEnum;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintStatusEnum;
import cn.daxpay.open.platform.core.enums.pay.channel.ChannelEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// # 抖音投诉策略能力与完结约束单测
///
/// 覆盖抖音投诉的平台声明、全量能力、时限模板与完结前置阻断:
/// - 仅抖音平台具备全量能力, 其它平台无能力;
/// - 时限固定 24 小时首响 / 72 小时完结;
/// - 待处理态与退款类投诉禁止人工完结, 其余状态放行;
/// - 非抖音平台不拦截。
class DouyinComplaintStrategyTest {

    private DouyinComplaintStrategy strategy;

    @BeforeEach
    void setUp() {
        // 能力/时限/完结校验均为纯逻辑, 不依赖通道调用与凭证组装
        strategy = new DouyinComplaintStrategy(null, null);
    }

    @Test
    @DisplayName("平台声明: 通道为抖音且仅接入抖音投诉平台")
    void platforms() {
        assertEquals(ChannelEnum.DOUYIN.getCode(), strategy.getChannel());
        assertEquals(Set.of(ComplaintPlatformEnum.DOUYIN), strategy.getPlatforms());
    }

    @Test
    @DisplayName("能力声明: 抖音平台全量能力, 其它平台无能力")
    void abilities() {
        assertEquals(Set.of(ComplaintAbility.SYNC_ONE, ComplaintAbility.SYNC, ComplaintAbility.REPLY,
                        ComplaintAbility.FINISH, ComplaintAbility.UPLOAD, ComplaintAbility.IMAGE),
                strategy.getAbilities(ComplaintPlatformEnum.DOUYIN));
        assertTrue(strategy.getAbilities(ComplaintPlatformEnum.WECHAT).isEmpty(),
                "非抖音平台不应声明任何能力");
        assertTrue(strategy.getAbilities(ComplaintPlatformEnum.ALIPAY).isEmpty(),
                "非抖音平台不应声明任何能力");
    }

    @Test
    @DisplayName("时限模板: 抖音 24 小时首响 / 72 小时完结, 其它平台无模板")
    void timeLimit() {
        assertEquals(ComplaintTimeLimit.of(24, 72),
                strategy.getTimeLimit(ComplaintPlatformEnum.DOUYIN));
        assertNull(strategy.getTimeLimit(ComplaintPlatformEnum.WECHAT),
                "非抖音平台不应返回时限模板");
    }

    @Test
    @DisplayName("完结阻断: 待处理态要求先回复用户")
    void finishBlockPending() {
        assertEquals("pay.error.complaint.finishBlockNeedReply",
                strategy.finishBlockReason(ComplaintPlatformEnum.DOUYIN,
                        ComplaintStatusEnum.PENDING.getCode(), "商户服务"));
    }

    @Test
    @DisplayName("完结阻断: 退款类投诉不允许人工完结")
    void finishBlockRefundType() {
        for (String type : new String[]{"退款", "退货", "退费"}) {
            assertEquals("pay.error.complaint.finishBlockRefundType",
                    strategy.finishBlockReason(ComplaintPlatformEnum.DOUYIN,
                            ComplaintStatusEnum.PROCESSING.getCode(), type),
                    type + " 应阻止人工完结");
        }
    }

    @Test
    @DisplayName("完结放行: 处理中且非退款类投诉")
    void finishAllowed() {
        assertNull(strategy.finishBlockReason(ComplaintPlatformEnum.DOUYIN,
                ComplaintStatusEnum.PROCESSING.getCode(), "商户服务"), "处理中的普通投诉应允许完结");
        assertNull(strategy.finishBlockReason(ComplaintPlatformEnum.DOUYIN,
                ComplaintStatusEnum.PROCESSING.getCode(), null), "无投诉类型时不应阻断");
    }

    @Test
    @DisplayName("完结阻断: 非抖音平台不拦截")
    void finishBlockSkipsOtherPlatforms() {
        assertNull(strategy.finishBlockReason(ComplaintPlatformEnum.WECHAT,
                ComplaintStatusEnum.PENDING.getCode(), "退款"), "非抖音平台不应套用抖音规则");
    }

    @Test
    @DisplayName("完结参数校验: 抖音无附加结果码要求")
    void validateFinishNoop() {
        assertDoesNotThrow(() -> strategy.validateFinish(ComplaintPlatformEnum.DOUYIN, null, null),
                "抖音完结不要求结果码");
    }
}
