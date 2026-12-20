package nevg.carpmap2.Interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import nevg.carpmap2.Service.LinkStatisticsService;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LinkStatisticsInterceptor implements HandlerInterceptor {
    private final LinkStatisticsService statistics;

    public LinkStatisticsInterceptor(LinkStatisticsService statistics) {
        this.statistics = statistics;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception exception) {
        if (exception != null || response.getStatus() != 200 || !"GET".equals(request.getMethod())
                || !(handler instanceof HandlerMethod) || request.isUserInRole("ADMIN") || request.isUserInRole("MODERATOR")
                || "true".equals(request.getParameter("diagramOnly")) || response.getContentType() == null
                || !response.getContentType().startsWith("text/html")) return;
        try {
            statistics.record(request.getRequestURI().substring(request.getContextPath().length()));
        } catch (RuntimeException e) {
            LoggerFactory.getLogger(getClass()).warn("Unable to record link visit", e);
        }
    }
}