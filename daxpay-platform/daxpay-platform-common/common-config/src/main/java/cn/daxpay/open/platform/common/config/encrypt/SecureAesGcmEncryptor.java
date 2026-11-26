package cn.daxpay.open.platform.common.config.encrypt;

import cn.daxpay.open.platform.common.config.properties.EncryptKeyInfo;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.exception.BizErrorException;
import cn.daxpay.open.platform.core.exception.BizException;
import cn.hutool.core.collection.CollUtil;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.*;
import java.util.stream.Collectors;
import java.util.Objects;

/// # 安全的 AES-256-GCM 加密工具（支持多密钥版本）
///
/// 适用于支付系统中加密各类敏感数据：DB 字段 TypeHandler、缓存 L2 整包 value 等。
///
/// 密文格式：v{version}:{base64(IV + AES-GCM-Encrypt(plaintext))}
/// 示例：v2:7Kf8jD2mNpQrStUvWxYz...
@Slf4j
public class SecureAesGcmEncryptor {

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int GCM_IV_LENGTH = 12;
    private static final int GCM_TAG_LENGTH = 128;
    private static final int KEY_LENGTH = 32;
    private static final String VERSION_PREFIX = "v";
    private static final String VERSION_SEPARATOR = ":";

    /// 敏感数据解密失败(固定提示的 i18n key, 不含密文原文)
    public static final String MSG_DECRYPT_FAILED = "error.common.decryptFailed";

    /// 当前密钥（用于加密）
    private final EncryptKeyInfo currentKey;

    /// 密钥映射表（版本号 -> 密钥信息），用于解密
    @Getter
    private final Map<Integer, EncryptKeyInfo> keyMap;

    /// 密钥对应的加密器缓存（版本号 -> SecretKey）
    private final Map<Integer, SecretKey> secretKeyCache;

    /// 构造函数
    /// @param keys 密钥列表，第一个为当前使用的密钥
    public SecureAesGcmEncryptor(List<EncryptKeyInfo> keys) {
        if (CollUtil.isEmpty(keys)) {
            throw new IllegalArgumentException("密钥列表不能为空");
        }

        // 校验密钥配置
        validateKeys(keys);

        // 第一个密钥为当前密钥
        this.currentKey = keys.getFirst();

        // 构建密钥映射表
        this.keyMap = keys.stream()
                .collect(Collectors.toMap(EncryptKeyInfo::getVersion, k -> k, (k1, k2) -> {
                    throw new IllegalArgumentException("存在重复的密钥版本号: " + k1.getVersion());
                }));

        // 初始化密钥缓存
        this.secretKeyCache = new HashMap<>();
        for (EncryptKeyInfo keyInfo : keys) {
            secretKeyCache.put(keyInfo.getVersion(), createSecretKey(keyInfo.getKey()));
        }

        // 记录日志
        List<Integer> historyVersions = keys.stream()
                .skip(1)
                .map(EncryptKeyInfo::getVersion)
                .toList();
        log.info("加密器初始化成功，当前版本: v{}，历史版本: {}",
                currentKey.getVersion(),
                historyVersions.isEmpty() ? "无" : historyVersions.stream().map(v -> "v" + v).toList());
    }

    /// 校验密钥配置
    private void validateKeys(List<EncryptKeyInfo> keys) {
        Set<Integer> versions = new HashSet<>();
        for (EncryptKeyInfo keyInfo : keys) {
            // 校验版本号
            if (Objects.isNull(keyInfo.getVersion())) {
                throw new IllegalArgumentException("密钥版本号不能为空");
            }
            if (versions.contains(keyInfo.getVersion())) {
                throw new IllegalArgumentException("存在重复的密钥版本号: " + keyInfo.getVersion());
            }
            versions.add(keyInfo.getVersion());

            // 校验密钥长度
            if (Objects.isNull(keyInfo.getKey()) || keyInfo.getKey().length() != KEY_LENGTH) {
                throw new IllegalArgumentException("密钥版本 v" + keyInfo.getVersion() + " 的密钥长度需要为32位");
            }
        }
    }

    /// 创建密钥对象
    private SecretKey createSecretKey(String key) {
        byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
        return new SecretKeySpec(keyBytes, ALGORITHM);
    }

    /// 加密（使用当前密钥，添加版本前缀）
    /// @param plaintext 明文
    /// @return 密文，格式：v{version}:{encrypted}
    public String encrypt(String plaintext) {
        if (Objects.isNull(plaintext)) {
            return null;
        }
        try {
            SecretKey secretKey = secretKeyCache.get(currentKey.getVersion());
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            byte[] iv = new byte[GCM_IV_LENGTH];
            new SecureRandom().nextBytes(iv);

            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, spec);

            byte[] encrypted = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

            // 组合：IV + 密文
            byte[] combined = new byte[iv.length + encrypted.length];
            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(encrypted, 0, combined, iv.length, encrypted.length);

            String encryptedBase64 = Base64.getEncoder().encodeToString(combined);
            // 添加版本前缀
            return VERSION_PREFIX + currentKey.getVersion() + VERSION_SEPARATOR + encryptedBase64;
        } catch (Exception e) {
            throw new RuntimeException("加密失败", e);
        }
    }

    /// 解密（根据版本前缀选择密钥）
    ///
    /// 容错策略: 非密文格式(如历史明文、加密未启用时写入的明文)原样返回,
    /// 保证新增加密字段的上线零风险(历史明文自动透传, 新数据正常加密), 支持渐进式迁移。
    ///
    /// 解密失败(值形如 `v{版本}:...` 但密钥版本缺失或密文损坏)统一抛固定业务异常,
    /// **不把密文原文返回给上层**, 避免密文被当作业务明文持久化/回显/进日志;
    /// 日志只记录版本号、长度与异常类型, 不打印密文内容。
    ///
    /// @param ciphertext 密文，格式：v{version}:{encrypted}；或历史明文(原样返回)
    /// @return 明文
    /// @throws BizErrorException 形如密文但无法解密(密钥版本缺失/密文损坏)
    public String decrypt(String ciphertext) {
        if (Objects.isNull(ciphertext)) {
            return null;
        }
        // 非密文格式(历史明文或加密未启用时的明文), 原样透传; 本类 encrypt 的产物必带 v{版本}: 前缀
        if (!looksLikeCiphertext(ciphertext)) {
            return ciphertext;
        }

        int separatorIndex = ciphertext.indexOf(VERSION_SEPARATOR);
        int version = -1;
        try {
            version = Integer.parseInt(ciphertext.substring(1, separatorIndex));

            String encryptedBase64 = ciphertext.substring(separatorIndex + 1);

            // 获取对应版本的密钥
            SecretKey secretKey = secretKeyCache.get(version);
            if (Objects.isNull(secretKey)) {
                log.error("敏感数据解密失败: 找不到版本 v{} 对应的密钥, length={}", version, ciphertext.length());
                throw decryptFailed();
            }

            // 解密
            byte[] combined = Base64.getDecoder().decode(encryptedBase64);
            byte[] iv = new byte[GCM_IV_LENGTH];
            byte[] encrypted = new byte[combined.length - GCM_IV_LENGTH];

            System.arraycopy(combined, 0, iv, 0, iv.length);
            System.arraycopy(combined, iv.length, encrypted, 0, encrypted.length);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, spec);

            byte[] decrypted = cipher.doFinal(encrypted);
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            // 脱敏日志: 只记版本/长度/异常类型, 禁止打印密文或含密文片段的异常原文
            log.error("敏感数据解密失败: version={}, length={}, error={}",
                    version, ciphertext.length(), e.getClass().getSimpleName());
            throw decryptFailed();
        }
    }

    /// 判断字符串是否为加密器自身产出的密文格式(v{十进制版本号}:{base64})
    ///
    /// 仅用于区分历史明文与真正的解密失败: 不符合该格式的值(含恰好以 v 开头的普通明文)
    /// 一律按历史明文透传, 不当作解密失败处理。
    private static boolean looksLikeCiphertext(String text) {
        if (text.length() < 3 || text.charAt(0) != 'v') {
            return false;
        }
        int separatorIndex = text.indexOf(VERSION_SEPARATOR);
        if (separatorIndex <= 1) {
            return false;
        }
        for (int i = 1; i < separatorIndex; i++) {
            if (!Character.isDigit(text.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /// 构造固定的解密失败业务异常(不携带密文原文)
    private static BizErrorException decryptFailed() {
        return new BizErrorException(CommonErrorCode.SYSTEM_ERROR, MSG_DECRYPT_FAILED);
    }

    /// 获取当前密钥版本号
    public int getCurrentVersion() {
        return currentKey.getVersion();
    }

}
