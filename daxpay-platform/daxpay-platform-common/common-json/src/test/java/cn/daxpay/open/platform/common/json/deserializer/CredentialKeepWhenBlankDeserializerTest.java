package cn.daxpay.open.platform.common.json.deserializer;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/// # 凭据字段反序列化器测试
///
/// 覆盖"留空保留原值"与"脱敏掩码回传保留原值"两类归一:
/// 空白(空串/空格)与含连续 4 颗 `*` 的掩码串归一为 null;
/// 不足 4 颗连续星号的串(非掩码形态)与正常明文凭据原样保留。
class CredentialKeepWhenBlankDeserializerTest {

    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    @DisplayName("空白串与空格串归一为 null(留空保留原值)")
    void blank_shouldNormalizeToNull() {
        assertNull(this.read(""));
        assertNull(this.read("   "));
    }

    @Test
    @DisplayName("连续 4 颗及以上星号视为掩码回传, 归一为 null")
    void mask_shouldNormalizeToNull() {
        assertNull(this.read("****"));
        assertNull(this.read("ab****cd"));
        assertNull(this.read("abcdef******uvwxyz"));
        assertNull(this.read("-----BEGIN PRIVATE KEY-----\n****\n-----END PRIVATE KEY-----"));
    }

    @Test
    @DisplayName("不足 4 颗连续星号不视为掩码, 原样保留")
    void fewStars_shouldKeep() {
        assertEquals("ab*cd", this.read("ab*cd"));
        assertEquals("ab**cd", this.read("ab**cd"));
        assertEquals("ab***cd", this.read("ab***cd"));
        assertEquals("a*b*c*d", this.read("a*b*c*d"));
    }

    @Test
    @DisplayName("正常明文凭据原样保留")
    void plain_shouldKeep() {
        assertEquals("sk-1234567890abcdef", this.read("sk-1234567890abcdef"));
        assertEquals("MIIEvQIBADANBgkqhkiG9w0BAQEF+/=", this.read("MIIEvQIBADANBgkqhkiG9w0BAQEF+/="));
    }

    /// 经 Jackson 序列化再反序列化走一遍注解路径, 取出字段值
    private String read(String value) {
        try {
            Holder holder = new Holder();
            holder.setValue(value);
            String json = this.mapper.writeValueAsString(holder);
            return this.mapper.readValue(json, Holder.class).getValue();
        } catch (Exception e) {
            throw new IllegalStateException("凭据反序列化往返失败", e);
        }
    }

    /// 挂凭据反序列化器的持有者
    public static class Holder {
        @JsonDeserialize(using = CredentialKeepWhenBlankDeserializer.class)
        private String value;

        public String getValue() {
            return this.value;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }
}
