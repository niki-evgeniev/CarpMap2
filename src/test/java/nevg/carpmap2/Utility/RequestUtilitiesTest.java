package nevg.carpmap2.Utility;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import static org.junit.jupiter.api.Assertions.*;

class RequestUtilitiesTest {
    @Test void extractsCloudflareForwardedAndDirectAddresses() {
        var extractor = new IpExtractor(); var request = new MockHttpServletRequest();
        request.setRemoteAddr("127.0.0.1"); assertEquals("127.0.0.1", extractor.extractIp(request));
        request.addHeader("X-Forwarded-For", "192.0.2.1, 192.0.2.2"); assertEquals("192.0.2.1", extractor.extractIp(request));
        request.addHeader("CF-Connecting-IP", "192.0.2.3"); assertEquals("192.0.2.3", extractor.extractIp(request));
    }
    @Test void transliteratesBulgarianNames() {
        var converter = new ConvertorBgToEn();
        assertEquals("Aleksandar-Stamboliyski", converter.convertCyrillicToLatin("Александър Стамболийски"));
        assertEquals("Sht-Ch-Zh-123", converter.convertCyrillicToLatin("Щ Ч Ж 123"));
        assertEquals("", converter.convertCyrillicToLatin(""));
    }
}