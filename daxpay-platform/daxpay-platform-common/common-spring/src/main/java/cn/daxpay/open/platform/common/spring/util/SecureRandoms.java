package cn.daxpay.open.platform.common.spring.util;

import lombok.experimental.UtilityClass;

import java.security.SecureRandom;

/// # 安全随机数工具类
///
/// 统一安全凭证(动态密钥/设备密钥/认证轮询码等)的随机源, 底层固定使用 [SecureRandom] 静态单例。
/// 禁止改用 `ThreadLocalRandom` / `RandomUtil` / `Math.random`: 三者均为非密码学安全随机源,
/// 其伪随机序列可被推算, 用于凭证会导致密钥/轮询码可预测。
///
/// 非安全用途(演示数据、mock、排序抖动等)不要用本类, 也不必替换既有实现。
///
/// 字符集与长度由调用方指定: 替换随机源时须保持既有输出长度与字符集不变,
/// 否则会破坏下游依赖(如设备密钥固定 32 字符, 直接被 AES-256 加密器当作密钥使用)。
@UtilityClass
public class SecureRandoms {

    /// 安全随机源(SecureRandom 线程安全, 静态单例复用, 避免重复初始化拖慢调用)
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    /// 数字字符集
    private static final char[] DIGITS = "0123456789".toCharArray();

    /// 小写字母 + 数字字符集(与既有 hutool `RandomUtil.randomString` 的字符集一致, 保障替换前后输出同形)
    private static final char[] LOWER_ALPHANUMERIC = "abcdefghijklmnopqrstuvwxyz0123456789".toCharArray();

    /// 生成指定长度的数字串(字符集 0-9, 可能带前导 0)
    ///
    /// @param length 长度, 必须大于 0
    /// @return 数字串
    public String digits(int length) {
        return randomString(DIGITS, length);
    }

    /// 生成指定长度的小写字母数字串(字符集 a-z + 0-9)
    ///
    /// @param length 长度, 必须大于 0
    /// @return 小写字母数字串
    public String alphanumeric(int length) {
        return randomString(LOWER_ALPHANUMERIC, length);
    }

    /// 生成 [0, bound) 区间的均匀随机整数
    ///
    /// @param bound 上界(不含), 必须大于 0
    public int nextInt(int bound) {
        if (bound <= 0) {
            throw new IllegalArgumentException("随机数上界必须大于 0");
        }
        return SECURE_RANDOM.nextInt(bound);
    }

    /// 生成指定长度的安全随机字节
    ///
    /// @param length 字节数, 必须大于 0
    /// @return 随机字节数组
    public byte[] bytes(int length) {
        checkLength(length);
        byte[] bytes = new byte[length];
        SECURE_RANDOM.nextBytes(bytes);
        return bytes;
    }

    /// 按字符集生成随机串
    ///
    /// [SecureRandom#nextInt(int)] 内部做均匀取样(拒绝采样), 不存在取模偏差。
    private String randomString(char[] charset, int length) {
        checkLength(length);
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(charset[SECURE_RANDOM.nextInt(charset.length)]);
        }
        return sb.toString();
    }

    /// 长度合法性校验
    private void checkLength(int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("随机串长度必须大于 0");
        }
    }
}
