package cn.daxpay.open.device.print.template.engine;

import cn.daxpay.open.device.print.driver.escpos.EscPosCompiler;
import cn.daxpay.open.device.print.template.engine.model.LineModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HexFormat;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// # 打印字符集防护单元测试(控制字符段)
///
/// 文本段变量(商户名/门店名/应用名)可能夹带 C0 控制字符与 DEL: 这些字节落纸不显形,
/// 但在 ESC/POS 里与指令字节同域(如 `1D 56` 切纸、`1B 70` 弹钱箱), 会被固件当作指令执行。
/// 本测试锁定 [PrintCharset#sanitize] 的剔除语义与指令编译出口的最后一道防线。
class PrintCharsetTest {

    private static final HexFormat HEX = HexFormat.of();

    @Test
    @DisplayName("控制字符过滤: 变量夹带的 ESC/POS 指令(切纸/弹钱箱)前缀字节被剔除, 不再构成指令")
    void testSanitizeStripsControlChars() {
        // 商户名/门店名夹带 1D 56(切纸) 与 1B 70(弹钱箱): 前缀控制字节剔除后, V/B/p 按普通文本落纸
        assertEquals("商户VBp收款", PrintCharset.sanitize("商户\u001D\u0056\u0042\u0003\u001B\u0070收款"));
        // 换行/制表符一并剔除(换行走独立 feed 元素与行尾指令, 文本段不保留)
        assertEquals("AB", PrintCharset.sanitize("A\n\tB"));
        assertEquals("AB", PrintCharset.sanitize("A\u007FB"));
        assertSame("微信支付", PrintCharset.sanitize("微信支付"));
    }

    @Test
    @DisplayName("控制字符过滤: 文本段落纸字节不含切纸 1D 56 / 弹钱箱 1B 70")
    void testCompileTextStripsControlChars() {
        // 绕过合成层直接构造脏段, 验证指令编译出口的最后一道防线
        LineModel model = new LineModel(58, PrintLineComposer.DOTS_58MM, List.of(
                new LineModel.TextLine("left", List.of(
                        new LineModel.Segment("商户\u001D\u0056\u0042\u0003\u001B\u0070A", false, false, null)))));
        String hex = HEX.formatHex(EscPosCompiler.compile(model)).toUpperCase();
        assertFalse(hex.contains("1D56"), "不得出现切纸指令: " + hex);
        assertFalse(hex.contains("1B70"), "不得出现弹钱箱指令: " + hex);
        assertTrue(hex.contains(HEX.formatHex("A".getBytes()).toUpperCase()), "正常文本仍应下发: " + hex);
    }
}
