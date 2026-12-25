package nevg.carpmap2.AppConfiguration;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;

class CloudflareRealIpFilterTest {
    @Test void forwardsOriginalAndCloudflareAddresses() throws Exception {
        var filter = new CloudflareRealIpFilter(); var request = new MockHttpServletRequest();
        request.setRemoteAddr("127.0.0.1"); var result = new AtomicReference<String>();
        filter.doFilter(request, new MockHttpServletResponse(), (req,res) -> result.set(((HttpServletRequest) req).getRemoteAddr()));
        assertEquals("127.0.0.1", result.get());
        request.addHeader("CF-Connecting-IP", "192.0.2.9");
        filter.doFilter(request, new MockHttpServletResponse(), (req,res) -> result.set(((HttpServletRequest) req).getRemoteAddr()));
        assertEquals("192.0.2.9", result.get());
    }
}