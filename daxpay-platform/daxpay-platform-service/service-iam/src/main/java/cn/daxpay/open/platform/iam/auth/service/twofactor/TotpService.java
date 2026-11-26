package cn.daxpay.open.platform.iam.auth.service.twofactor;

import cn.daxpay.open.platform.iam.auth.service.IamSecurityConfigService;
import cn.daxpay.open.platform.system.entity.config.platform.security.PlatformTwoFactorAuthConfig;
import cn.daxpay.open.platform.core.exception.operation.OperationFailException;
import cn.daxpay.open.platform.common.spring.util.SecureRandoms;
import cn.hutool.core.codec.Base32;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.URLUtil;
import cn.hutool.crypto.digest.HMac;
import cn.hutool.crypto.digest.HmacAlgorithm;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;
import java.util.Objects;

/// # TOTP 双因素认证核心服务
///
/// 基于 RFC 6238 自研实现(无第三方依赖), 复用项目已有的 hutool(HMAC + Base32)。
/// 提供 TOTP 密钥生成、otpauth URI 构造、动态码校验。
///
/// 算法(HmacSHA1) / 步长(30s) / 位数(6) 均固定为 RFC 6238 标准值,
/// 确保 Google Authenticator / Microsoft Authenticator 等主流验证器兼容。
/// 校验时按配置的 timeWindowOffset 容忍时钟漂移。
/// 二维码图片由前端根据 otpauth URI 自行渲染, 本服务不依赖任何图片库。
///
@Slf4j
@Service
@RequiredArgsConstructor
public class TotpService {

    /// 密钥字节数(160 bit, RFC 6238 推荐最小长度)
    private static final int SECRET_BYTES = 20;

    /// 固定 6 位动态码(RFC 6238 标准, 主流验证器均支持)
    private static final int DIGITS = 6;

    /// 固定 30 秒步长(RFC 6238 标准, 主流验证器均支持)
    private static final int PERIOD = 30;

    /// 固定 HmacSHA1 算法(RFC 6238 标准, Google/Microsoft Authenticator 仅支持 SHA1)
    private static final HmacAlgorithm ALGORITHM = HmacAlgorithm.HmacSHA1;

    /// 固定时间窗口偏移(前后各 1 个时间桶, 行业标准默认值)
    private static final int DISCREPANCY = 1;

    /// RFC 4648 Base32 合法字符集(A-Z / 2-7, 可选 = 补位), 长度须为 8 的倍数
    private static final Pattern BASE32_PATTERN = Pattern.compile("^[A-Z2-7]+={0,6}$");

    private final IamSecurityConfigService iamSecurityConfigService;

    /// 生成新的 TOTP 密钥(Base32 编码)
    ///
    /// 随机源为 [SecureRandoms] 的安全随机字节(原 hutool `RandomUtil` 走 ThreadLocalRandom, 非密码学安全)。
    public String generateSecret() {
        return Base32.encode(SecureRandoms.bytes(SECRET_BYTES));
    }

    /// 构建 otpauth URI, 供前端渲染二维码或手动录入
    ///
    /// @param secret  TOTP 密钥(Base32)
    /// @param account 账号(作为 label, 区分不同用户)
    public String buildOtpAuthUri(String secret, String account) {
        PlatformTwoFactorAuthConfig config = getConfig();
        // 发行者兜底: 未配置时使用默认值
        String issuer = StrUtil.blankToDefault(config.getIssuer(), PlatformTwoFactorAuthConfig.DEFAULT_ISSUER);
        // otpauth://totp/Issuer:account?secret=...&issuer=...&algorithm=SHA1&digits=6&period=30
        String label = URLUtil.encodeAll(issuer) + ":" + URLUtil.encodeAll(Objects.isNull(account) ? "" : account);
        return String.format(
                "otpauth://totp/%s?secret=%s&issuer=%s&algorithm=SHA1&digits=%d&period=%d",
                label, secret, URLUtil.encodeAll(issuer), DIGITS, PERIOD);
    }

    /// 校验 TOTP 动态码
    ///
    /// @param secret TOTP 密钥(Base32)
    /// @param code   用户输入的动态码
    /// @return 校验通过返回 true, 动态码不匹配返回 false
    /// @throws OperationFailException 密钥格式非法(疑似配置/数据损坏), 须与"用户输错码"明确区分
    public boolean verifyCode(String secret, String code) {
        if (Objects.isNull(secret) || secret.isBlank() || Objects.isNull(code) || code.isBlank()) {
            return false;
        }
        // hutool Base32 解码对非法字符是静默跳过(不抛异常), 密钥损坏会解码出错误字节,
        // 表现为"永久动态码错误"并持续累积失败计数直至锁定账号, 且无任何日志可查;
        // 故解码前显式做格式预检, 非法即抛配置异常(不计入失败计数)
        String normalized = secret.trim().toUpperCase();
        if (!BASE32_PATTERN.matcher(normalized).matches() || normalized.length() % 8 != 0) {
            log.error("TOTP 密钥格式非法(疑似数据损坏或客户端数据错误), length={}", secret.length());
            // 双因素认证: TOTP 密钥格式非法, 属配置/数据问题而非动态码错误
            throw new OperationFailException("error.iam.two_factor.secretInvalid");
        }
        try {
            byte[] key = Base32.decode(normalized);
            // 当前时间桶(Unix 秒 / 步长)
            long currentBucket = System.currentTimeMillis() / 1000L / PERIOD;
            // 容忍时钟漂移: 前后各 DISCREPANCY 个时间桶
            for (long offset = -DISCREPANCY; offset <= DISCREPANCY; offset++) {
                String expected = generateCode(key, currentBucket + offset);
                if (Objects.nonNull(expected) && expected.equals(code)) {
                    return true;
                }
            }
            return false;
        }
        catch (Exception e) {
            log.warn("TOTP 校验异常: {}", e.getMessage());
            return false;
        }
    }

    /// 按指定时间桶生成 TOTP 码(RFC 6238 动态截取)
    private String generateCode(byte[] key, long timeBucket) {
        byte[] timeBytes = longToBytes(timeBucket);
        HMac hmac = new HMac(ALGORITHM, key);
        byte[] hash = hmac.digest(timeBytes);
        // 动态截取: 取最后一个字节低 4 位作为偏移
        int offset = hash[hash.length - 1] & 0xf;
        int binary = ((hash[offset] & 0x7f) << 24)
                | ((hash[offset + 1] & 0xff) << 16)
                | ((hash[offset + 2] & 0xff) << 8)
                | (hash[offset + 3] & 0xff);
        int mod = (int) Math.pow(10, DIGITS);
        int code = binary % mod;
        // 前导补零到指定位数
        return String.format("%0" + DIGITS + "d", code);
    }

    /// long 转大端 8 字节(RFC 4226 要求的时间因素)
    private byte[] longToBytes(long value) {
        byte[] bytes = new byte[8];
        for (int i = 7; i >= 0; i--) {
            bytes[i] = (byte) (value & 0xff);
            value >>>= 8;
        }
        return bytes;
    }

    private PlatformTwoFactorAuthConfig getConfig() {
        return iamSecurityConfigService.getTwoFactorAuthConfig();
    }
}
