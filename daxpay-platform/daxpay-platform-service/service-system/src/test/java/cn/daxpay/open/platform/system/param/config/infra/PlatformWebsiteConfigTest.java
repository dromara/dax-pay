package cn.daxpay.open.platform.system.param.config.infra;

import cn.daxpay.open.platform.system.convert.config.infra.PlatformWebsiteConfigConvert;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlatformWebsiteConfigTest {

    @Test
    void acceptsOptionalHttpWebsiteAndRejectsInvalidAddresses() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            var param = new PlatformWebsiteConfigParam();
            assertTrue(validator.validate(param).isEmpty());
            for (String site : new String[]{"", "http://example.org", "https://example.org:8443/产品?a=1#home"}) {
                assertTrue(validator.validate(param.setOfficialWebsite(site)).isEmpty(), site);
            }
            for (String site : new String[]{"javascript:alert(1)", "//example.org", "https:///path", "https://a b",
                    "https://user@example.org", "http://example.org:65536", "https://example.org/" + "x".repeat(2048)}) {
                assertFalse(validator.validate(param.setOfficialWebsite(site)).isEmpty(), site);
            }
            assertFalse(validator.validate(param.setOfficialWebsite("").setPlatformIntro("x".repeat(1001))).isEmpty());
        }
    }

    @Test
    void mapsWebsiteAndIntroIncludingClearedValues() {
        var converter = PlatformWebsiteConfigConvert.CONVERT;
        var param = new PlatformWebsiteConfigParam().setOfficialWebsite("https://example.org").setPlatformIntro("平台介绍");
        var result = converter.toResult(converter.convert(param));
        assertEquals(param.getOfficialWebsite(), result.getOfficialWebsite());
        assertEquals(param.getPlatformIntro(), result.getPlatformIntro());
        var cleared = converter.toResult(converter.convert(param.setOfficialWebsite("").setPlatformIntro("")));
        assertEquals("", cleared.getOfficialWebsite());
        assertEquals("", cleared.getPlatformIntro());
    }
}
