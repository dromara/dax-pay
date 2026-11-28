package cn.daxpay.open.payment.trade.notice.transport;

import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.hutool.core.util.StrUtil;

import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.UnknownHostException;
import java.util.Arrays;

/// # 通知地址安全守卫
///
/// 出站通知(HTTP 回调)目标地址的危险地址族校验, 保存通知配置与发送前各调用一次。
/// 口径: 允许公网地址、RFC1918 内网地址(自建部署的通知接收方常在内网)与环回地址(默认放行, 自建同机
/// 部署与本地联调均依赖 127.0.0.1; 调用方显式 allowLoopback=false 时拦截), 拒绝其余危险地址族:
/// 0.0.0.0/8、169.254.0.0/16(链路本地/云元数据)、224.0.0.0/4(组播)、240.0.0.0/8(保留), 以及 IPv6 的
/// fc00::/7(唯一本地)、fe80::/10(链路本地)与未指定地址; IPv4-mapped IPv6(::ffff:a.b.c.d)按内嵌 IPv4 判定。
///
/// 不使用 hutool 的 `NetUtil.isInnerIP`: 其只覆盖 10/172.16/192.168 与 127.0.0.1, 漏 169.254 与全部 IPv6。
/// 文案统一走 i18n key(`error.notify.url.*`), 不在此类内直写中文。
public final class NotifyUrlGuard {

    /// 通知地址最大长度
    private static final int MAX_URL_LENGTH = 2048;

    /// http 协议
    private static final String SCHEME_HTTP = "http";

    /// https 协议
    private static final String SCHEME_HTTPS = "https";

    private NotifyUrlGuard() {
    }

    /// 校验通知地址
    ///
    /// 地址不合法时直接抛业务异常, 由调用方决定保存拦截或发送判失败
    /// @param url 通知地址
    /// @param allowLoopback 是否放行环回地址(常态化放行; 仅显式关闭时拦截 127.0.0.0/8 与 ::1)
    public static void check(String url, boolean allowLoopback) {
        if (StrUtil.isBlank(url)) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "error.notify.url.blank");
        }
        String target = url.trim();
        if (target.length() > MAX_URL_LENGTH) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "error.notify.url.tooLong", MAX_URL_LENGTH);
        }
        URI uri;
        try {
            uri = new URI(target);
        } catch (URISyntaxException e) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "error.notify.url.malformed");
        }
        String scheme = uri.getScheme();
        if (!SCHEME_HTTP.equalsIgnoreCase(scheme) && !SCHEME_HTTPS.equalsIgnoreCase(scheme)) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "error.notify.url.scheme");
        }
        // userinfo(user:pass@)可用于混淆真实目标主机, 直接拒绝
        if (StrUtil.isNotEmpty(uri.getRawUserInfo())) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "error.notify.url.userInfo");
        }
        String host = uri.getHost();
        if (StrUtil.isBlank(host)) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "error.notify.url.hostMissing");
        }
        int port = uri.getPort();
        if (port != -1 && (port < 1 || port > 65535)) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "error.notify.url.portInvalid");
        }
        checkHost(host, allowLoopback);
    }

    /// 解析主机全部 A/AAAA 记录并逐个判定, 任一命中禁止段即拒绝(防止多记录解析绕过)
    private static void checkHost(String host, boolean allowLoopback) {
        InetAddress[] addresses;
        try {
            addresses = InetAddress.getAllByName(host);
        } catch (UnknownHostException | SecurityException e) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "error.notify.url.unresolvable");
        }
        if (addresses == null || addresses.length == 0) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "error.notify.url.unresolvable");
        }
        for (InetAddress address : addresses) {
            checkAddress(address, allowLoopback);
        }
    }

    /// 按地址族判定单个解析结果
    private static void checkAddress(InetAddress address, boolean allowLoopback) {
        byte[] bytes = address.getAddress();
        if (bytes.length == 4) {
            checkIpv4(bytes, allowLoopback);
            return;
        }
        // IPv4-mapped IPv6(::ffff:a.b.c.d)按内嵌 IPv4 判定, 避免借 IPv6 字面量绕过内网段检查
        if (isIpv4Mapped(bytes)) {
            checkIpv4(Arrays.copyOfRange(bytes, 12, 16), allowLoopback);
            return;
        }
        checkIpv6(bytes, allowLoopback);
    }

    /// IPv4 判定: 拒绝 0/8、127/8、169.254/16、224/4、240/8, 其余(含 RFC1918 内网段)放行
    private static void checkIpv4(byte[] bytes, boolean allowLoopback) {
        int first = bytes[0] & 0xff;
        int second = bytes[1] & 0xff;
        if (first == 0) {
            throw deny("error.notify.url.denyZeroNetwork");
        }
        if (first == 127) {
            if (allowLoopback) {
                return;
            }
            throw deny("error.notify.url.denyLoopback");
        }
        if (first == 169 && second == 254) {
            throw deny("error.notify.url.denyLinkLocal");
        }
        if (first >= 224 && first <= 239) {
            throw deny("error.notify.url.denyMulticast");
        }
        if (first >= 240) {
            throw deny("error.notify.url.denyReserved");
        }
    }

    /// IPv6 判定: 拒绝未指定地址、::1、fc00::/7、fe80::/10, 其余放行
    private static void checkIpv6(byte[] bytes, boolean allowLoopback) {
        if (isAllZero(bytes)) {
            throw deny("error.notify.url.denyUnspecified");
        }
        if (isIpv6Loopback(bytes)) {
            if (allowLoopback) {
                return;
            }
            throw deny("error.notify.url.denyLoopback");
        }
        int first = bytes[0] & 0xff;
        // fc00::/7 唯一本地地址
        if ((first & 0xfe) == 0xfc) {
            throw deny("error.notify.url.denyUniqueLocal");
        }
        // fe80::/10 链路本地地址
        if (first == 0xfe && (bytes[1] & 0xc0) == 0x80) {
            throw deny("error.notify.url.denyIpv6LinkLocal");
        }
    }

    /// 是否 IPv4-mapped IPv6(前 10 字节为 0, 第 11/12 字节为 0xff)
    private static boolean isIpv4Mapped(byte[] bytes) {
        if (bytes.length != 16) {
            return false;
        }
        for (int i = 0; i < 10; i++) {
            if (bytes[i] != 0) {
                return false;
            }
        }
        return bytes[10] == (byte) 0xff && bytes[11] == (byte) 0xff;
    }

    /// 是否 IPv6 环回地址 ::1
    private static boolean isIpv6Loopback(byte[] bytes) {
        for (int i = 0; i < 15; i++) {
            if (bytes[i] != 0) {
                return false;
            }
        }
        return bytes[15] == 1;
    }

    /// 是否全零地址
    private static boolean isAllZero(byte[] bytes) {
        for (byte b : bytes) {
            if (b != 0) {
                return false;
            }
        }
        return true;
    }

    /// 统一构造地址段拒绝异常
    private static BizInfoException deny(String messageKey) {
        return new BizInfoException(CommonCode.FAIL_CODE, messageKey);
    }
}
