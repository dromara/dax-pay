package cn.daxpay.open.platform.common.json.deserializer;

import cn.hutool.core.util.StrUtil;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

/// # 凭据字段反序列化器: 空白或脱敏掩码回传归一为 null
///
/// 用于密钥/证书等凭据材料的保存参数: 查询侧脱敏返回的掩码串恒含连续 4 颗及以上 `*`(SensitiveInfoSerialize 产出),
/// 前端回显后原样提交时若不拦截, 星号串会被当作有效值覆盖库内真实凭据;
/// 空白(用户留空表示不修改)与掩码串均归一为 null, 由更新侧 convert 的空值不覆盖策略(IGNORE)
/// 或手写合并的 isNotBlank 判断跳过该字段, 实现"留空/掩码回传均保留原值";
/// 若不做归一, 空串或掩码串会被当作有效值直接覆盖库中已配置的凭据。
/// 真实凭据为 base64/Hex/PEM 文本, 不含连续 4 颗 `*`, 不会被误判。
public class CredentialKeepWhenBlankDeserializer extends ValueDeserializer<String> {

    /// 判定为脱敏掩码的连续星号数(与序列化器产出的最小掩码形态对齐)
    private static final String MASK_MARKER = "****";

    @Override
    public String deserialize(JsonParser p, DeserializationContext ctxt) throws JacksonException {
        String text = p.getString();
        return StrUtil.isBlank(text) || text.contains(MASK_MARKER) ? null : text;
    }
}
