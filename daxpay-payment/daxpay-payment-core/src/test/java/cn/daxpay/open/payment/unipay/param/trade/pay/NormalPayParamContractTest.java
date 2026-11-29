package cn.daxpay.open.payment.unipay.param.trade.pay;

import cn.daxpay.open.payment.trade.runtime.bo.PayEntryInput;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// # 支付参数契约测试
///
/// 锁定「对外契约与内部输入分离」这条硬边界(纯反射断言, 不启动 Spring、不用 ObjectMapper):
/// 1. 对外契约 [NormalPayParam] 及其父类不得出现 `source` / `qrCode` 等服务端入口字段(防止回加内部字段);
/// 2. 内部输入 [PayEntryInput] 必须是 record, 且只有 `source` / `qrCode` 两个组件(不可被当作公网入参扩展);
/// 3. [TerminalInfo] 的服务端回填字段仍带 `@JsonIgnore`(防误删后泄露到公网报文)。
class NormalPayParamContractTest {

    /// 服务端入口字段名: 只能存在于 [PayEntryInput]
    private static final List<String> ENTRY_FIELD_NAMES = List.of("source", "qrCode");

    @Test
    @DisplayName("对外契约参数不得包含来源与码牌编码字段")
    void normalPayParamShouldNotContainEntryFields() {
        Set<String> fieldNames = new LinkedHashSet<>();
        for (Class<?> current = NormalPayParam.class;
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            Arrays.stream(current.getDeclaredFields())
                    .map(Field::getName)
                    .forEach(fieldNames::add);
        }
        for (String entryField : ENTRY_FIELD_NAMES) {
            assertFalse(fieldNames.contains(entryField),
                    "对外契约不得包含服务端入口字段: " + entryField + ", 应经 PayEntryInput 传递; 当前字段集: " + fieldNames);
        }
    }

    @Test
    @DisplayName("内部输入为仅含来源与码牌编码的 record")
    void payEntryInputShouldBeRecordWithEntryComponents() {
        assertTrue(PayEntryInput.class.isRecord(), "PayEntryInput 必须为 record");
        RecordComponent[] components = PayEntryInput.class.getRecordComponents();
        assertNotNull(components);
        List<String> componentNames = Arrays.stream(components)
                .map(RecordComponent::getName)
                .toList();
        assertTrue(componentNames.containsAll(ENTRY_FIELD_NAMES),
                "PayEntryInput 组件应包含 " + ENTRY_FIELD_NAMES + ", 实际: " + componentNames);
        assertTrue(ENTRY_FIELD_NAMES.containsAll(componentNames),
                "PayEntryInput 不得新增非入口字段, 实际: " + componentNames);
    }

    @Test
    @DisplayName("终端信息服务端回填字段保持 JsonIgnore")
    void terminalInfoResolvedFieldsShouldKeepJsonIgnore() throws NoSuchFieldException {
        for (String fieldName : List.of("resolvedOutTerminalNo", "resolvedChannelExtra")) {
            Field field = TerminalInfo.class.getDeclaredField(fieldName);
            assertNotNull(field.getAnnotation(JsonIgnore.class),
                    "TerminalInfo." + fieldName + " 必须带 @JsonIgnore, 防止服务端回填值进入公网报文");
        }
    }
}
