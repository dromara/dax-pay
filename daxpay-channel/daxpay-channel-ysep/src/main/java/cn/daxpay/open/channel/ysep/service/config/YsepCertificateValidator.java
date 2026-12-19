package cn.daxpay.open.channel.ysep.service.config;

import cn.daxpay.open.channel.ysep.entity.YsepKeyConfig;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.hutool.core.util.StrUtil;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.cert.CertificateFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Arrays;
import java.util.Base64;

/// 与 Two 读取顺序一致，校验合并后的凭据，避免只换密码或只换证书时破坏已有配置。
final class YsepCertificateValidator {

    private YsepCertificateValidator() {}

    static void validate(YsepKeyConfig config) {
        if (StrUtil.hasBlank(config.getMerchantCertPfx(), config.getMerchantCertPassword(), config.getYsepayPublicCert())) {
            throw new BizInfoException("error.channel.ysep.keyNotConfigured");
        }
        char[] password = config.getMerchantCertPassword().toCharArray();
        try {
            KeyStore store = KeyStore.getInstance("PKCS12");
            store.load(decode(config.getMerchantCertPfx()), password);
            var aliases = store.aliases();
            if (!aliases.hasMoreElements() || !(store.getKey(aliases.nextElement(), password) instanceof RSAPrivateKey)) {
                throw new BizInfoException("error.channel.ysep.badPfx");
            }
        } catch (GeneralSecurityException | IOException | IllegalArgumentException e) {
            throw new BizInfoException("error.channel.ysep.badPfx");
        } finally {
            Arrays.fill(password, '\0');
        }
        try {
            var certificates = CertificateFactory.getInstance("X.509").generateCertificates(decode(config.getYsepayPublicCert()));
            if (certificates.isEmpty() || !(certificates.iterator().next().getPublicKey() instanceof RSAPublicKey)) {
                throw new BizInfoException("error.channel.ysep.badPublicCert");
            }
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            throw new BizInfoException("error.channel.ysep.badPublicCert");
        }
    }

    private static ByteArrayInputStream decode(String text) {
        String raw = text.replaceAll("-----[A-Z ]+-----", "").replaceAll("\\s", "");
        return new ByteArrayInputStream(Base64.getDecoder().decode(raw));
    }
}
