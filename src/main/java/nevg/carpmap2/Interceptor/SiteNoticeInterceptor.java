package nevg.carpmap2.Interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import nevg.carpmap2.Service.SiteNoticeService;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

@Component
public class SiteNoticeInterceptor implements HandlerInterceptor {
    private final SiteNoticeService notices;

    public SiteNoticeInterceptor(SiteNoticeService notices) {
        this.notices = notices;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView view) {
        if (view == null || view.wasCleared() || view.getViewName() == null || view.getViewName().startsWith("redirect:")) return;
        view.addObject("siteNotice", notices.current());
    }
}