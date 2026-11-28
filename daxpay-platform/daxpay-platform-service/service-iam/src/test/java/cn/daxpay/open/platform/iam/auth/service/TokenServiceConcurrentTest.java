package cn.daxpay.open.platform.iam.auth.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// # 会话并发动态护栏与 DENY_NEW 活会话计数测试
///
/// 只覆盖 [TokenService] 中不依赖 Spring 与 Redis 的纯计算(护栏值、存活记录计数、DENY_NEW 预检判定、上限钳制);
/// 读写 Redis 的接线([TokenService#allowConcurrent]、[TokenService#isTokenKeyAlive]、[TokenService#occupiesQuota])不在单测范围。
/// 断言直接写护栏口径的字面量(下限 20 / 余量 10 / 绝对上限 100), 口径调整时测试须同步更新。
class TokenServiceConcurrentTest {

    /// 构造终端记录列表: 前 deadCount 条为 token 键已不存在的失效记录, 其后 aliveCount 条为存活记录
    /// (与框架 terminal 列表顺序一致: 最早登录的记录排在最前, 失效记录必然排在存活记录之前)
    private static List<String> records(int deadCount, int aliveCount) {
        List<String> tokens = new ArrayList<>(deadCount + aliveCount);
        for (int i = 0; i < deadCount; i++) {
            tokens.add("dead-" + i);
        }
        for (int i = 0; i < aliveCount; i++) {
            tokens.add("alive-" + i);
        }
        return tokens;
    }

    /// 存活判据: 仅 "alive-" 开头的 token 判为存活, 并记录判据被调用的次数
    private static Predicate<String> aliveMatcher(AtomicInteger calls) {
        return token -> {
            calls.incrementAndGet();
            return token.startsWith("alive-");
        };
    }

    @Test
    @DisplayName("护栏值: 存活数加余量不足下限时取下限, 高于下限时取存活数加余量")
    void resolveGuardrail_byAliveCount() {
        // 存活 10 条时 10 + 余量 10 恰好等于下限
        assertEquals(20, TokenService.resolveGuardrail(0));
        assertEquals(20, TokenService.resolveGuardrail(5));
        assertEquals(20, TokenService.resolveGuardrail(10));
        // 存活 11 条起护栏随存活数上移
        assertEquals(21, TokenService.resolveGuardrail(11));
        assertEquals(47, TokenService.resolveGuardrail(37));
        // 存活 90 条: 90 + 10 恰好等于绝对上限
        assertEquals(100, TokenService.resolveGuardrail(90));
    }

    @Test
    @DisplayName("护栏值: 存活数加余量超过绝对上限时钳到绝对上限")
    void resolveGuardrail_exceedCeiling_shouldClampToCeiling() {
        assertEquals(100, TokenService.resolveGuardrail(91));
        assertEquals(100, TokenService.resolveGuardrail(150));
        assertEquals(100, TokenService.resolveGuardrail(5000));
    }

    @Test
    @DisplayName("护栏值: 截断阈值内恒高于存活记录数且不超过绝对上限(键仍存在的记录不会被裁掉)")
    void resolveGuardrail_withinScanLimit_shouldAlwaysExceedAliveCount() {
        for (int aliveCount = 0; aliveCount < 90; aliveCount++) {
            int guardrail = TokenService.resolveGuardrail(aliveCount);
            assertTrue(guardrail >= aliveCount + 10, "存活数 " + aliveCount + " 的护栏值 " + guardrail + " 未留足余量");
            assertTrue(guardrail <= 100, "存活数 " + aliveCount + " 的护栏值 " + guardrail + " 超过绝对上限");
        }
    }

    @Test
    @DisplayName("护栏值: 记录数不足下限时直接取下限, 不做任何逐条探测")
    void resolveGuardrail_belowFloor_shouldReturnFloorWithoutProbing() {
        AtomicInteger calls = new AtomicInteger();
        // 19 条全是存活记录: 若发生探测护栏会变成 29, 断言 20 且探测 0 次说明未逐条查询
        assertEquals(20, TokenService.resolveGuardrail(records(0, 19), aliveMatcher(calls)));
        assertEquals(0, calls.get());
        // 空列表(账号尚无会话记录)同样取下限
        assertEquals(20, TokenService.resolveGuardrail(List.of(), aliveMatcher(calls)));
        assertEquals(0, calls.get());
    }

    @Test
    @DisplayName("护栏值: 记录数达到下限后只按存活记录计算, 失效记录不计入")
    void resolveGuardrail_reachFloor_shouldCountAliveOnly() {
        AtomicInteger calls = new AtomicInteger();
        // 20 条记录中 8 条失效, 存活 12 条 -> 12 + 10 = 22
        assertEquals(22, TokenService.resolveGuardrail(records(8, 12), aliveMatcher(calls)));
        assertEquals(20, calls.get());

        // 20 条全部失效 -> 0 + 10 不足下限, 取下限
        calls.set(0);
        assertEquals(20, TokenService.resolveGuardrail(records(20, 0), aliveMatcher(calls)));
        assertEquals(20, calls.get());
    }

    @Test
    @DisplayName("护栏值: 存活数达到截断阈值(绝对上限减余量)后停止探测并钳到绝对上限")
    void resolveGuardrail_reachScanLimit_shouldStopProbing() {
        AtomicInteger calls = new AtomicInteger();
        // 500 条全部存活, 第 90 条命中后不再探测
        assertEquals(100, TokenService.resolveGuardrail(records(0, 500), aliveMatcher(calls)));
        assertEquals(90, calls.get());
    }

    @Test
    @DisplayName("护栏值: 存活数未达截断阈值时数完全部记录")
    void resolveGuardrail_belowScanLimit_shouldProbeAll() {
        AtomicInteger calls = new AtomicInteger();
        // 200 条失效 + 30 条存活: 命中 30 次不足 90, 230 条全部探测
        assertEquals(40, TokenService.resolveGuardrail(records(200, 30), aliveMatcher(calls)));
        assertEquals(230, calls.get());
    }

    @Test
    @DisplayName("计数函数: 排除不满足判据的记录")
    void countTokens_shouldExcludeUnmatched() {
        AtomicInteger calls = new AtomicInteger();
        List<String> tokens = records(5, 3);

        assertEquals(3, TokenService.countTokens(tokens, aliveMatcher(calls), 10));
        assertEquals(8, calls.get());

        // 空列表返回 0
        assertEquals(0, TokenService.countTokens(List.of(), aliveMatcher(calls), 10));
        // 截断阈值不为正数时不探测, 返回 0
        calls.set(0);
        assertEquals(0, TokenService.countTokens(tokens, aliveMatcher(calls), 0));
        assertEquals(0, calls.get());
    }

    @Test
    @DisplayName("计数函数: 命中数达到截断阈值后提前停止")
    void countTokens_reachLimit_shouldStopEarly() {
        AtomicInteger calls = new AtomicInteger();
        List<String> tokens = records(0, 300);

        // 第 90 条命中后不再探测
        assertEquals(90, TokenService.countTokens(tokens, aliveMatcher(calls), 90));
        assertEquals(90, calls.get());

        // 命中数未达阈值时数完全部(50 条失效 + 30 条存活)
        calls.set(0);
        assertEquals(30, TokenService.countTokens(records(50, 30), aliveMatcher(calls), 90));
        assertEquals(80, calls.get());

        // 恰好在最后一条达到阈值: 数完即停
        calls.set(0);
        assertEquals(300, TokenService.countTokens(tokens, aliveMatcher(calls), 300));
        assertEquals(300, calls.get());
    }

    @Test
    @DisplayName("DENY_NEW 预检: 可占用名额的会话数不足上限时放行(失效记录不占名额)")
    void denyNew_occupiedBelowMax_shouldAllow() {
        // 列表长度 11 已超过上限 2, 但其中 10 条已失效, 实际占名额的只有 1 条
        assertFalse(TokenService.isDenyNewReached(records(10, 1), aliveMatcher(new AtomicInteger()), 2));
        // 账号尚无任何会话记录
        assertFalse(TokenService.isDenyNewReached(List.of(), aliveMatcher(new AtomicInteger()), 2));
    }

    @Test
    @DisplayName("DENY_NEW 预检: 可占用名额的会话数达到或超过上限时拒绝")
    void denyNew_occupiedReachMax_shouldReject() {
        // 恰好达到上限
        assertTrue(TokenService.isDenyNewReached(records(3, 2), aliveMatcher(new AtomicInteger()), 2));
        // 超过上限
        assertTrue(TokenService.isDenyNewReached(records(3, 5), aliveMatcher(new AtomicInteger()), 2));
    }

    @Test
    @DisplayName("DENY_NEW 预检: 可占用名额的会话数达到上限即定论, 不再数完")
    void denyNew_occupiedReachMax_shouldStopCounting() {
        AtomicInteger calls = new AtomicInteger();
        assertTrue(TokenService.isDenyNewReached(records(0, 200), aliveMatcher(calls), 3));
        assertEquals(3, calls.get());
    }

    @Test
    @DisplayName("上限钳制: 未超过绝对上限时原样返回")
    void clampToCeiling_notExceedCeiling_shouldKeepOriginal() {
        assertEquals(1, TokenService.clampToCeiling(1));
        assertEquals(12, TokenService.clampToCeiling(12));
        assertEquals(100, TokenService.clampToCeiling(100));
    }

    @Test
    @DisplayName("上限钳制: 超过绝对上限时取绝对上限")
    void clampToCeiling_exceedCeiling_shouldClampToCeiling() {
        assertEquals(100, TokenService.clampToCeiling(101));
        assertEquals(100, TokenService.clampToCeiling(100000));
    }
}
