package nevg.carpmap2.Interceptor;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import nevg.carpmap2.Service.PollService;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.util.WebUtils;

import java.util.UUID;

@Component
public class PollInterceptor implements HandlerInterceptor {
    private static final String COOKIE = "cm_poll_guest";
    private final PollService polls;

    public PollInterceptor(PollService polls) {
        this.polls = polls;
    }

    public static String voter(HttpServletRequest request) {
        if (request.getUserPrincipal() != null) return "user:" + request.getUserPrincipal().getName();
        Cookie cookie = WebUtils.getCookie(request, COOKIE);
        if (cookie == null || !cookie.getValue().matches("[a-f0-9-]{36}")) return null;
        return "guest:" + cookie.getValue();
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView view) {
        if (view == null || !"index".equals(view.getViewName())) return;
        String key = voter(request);
        var active = polls.list(true, key);
        if (active.isEmpty()) return;
        // Thymeleaf may flush the page before the vote form requests its CSRF token.
        if (!active.getFirst().voted()) request.getSession();
        if (key == null) {
            var cookie = new Cookie(COOKIE, UUID.randomUUID().toString());
            cookie.setPath("/");
            cookie.setHttpOnly(true);
            cookie.setSecure(request.isSecure());
            cookie.setAttribute("SameSite", "Lax");
            cookie.setMaxAge(365 * 24 * 60 * 60);
            response.addCookie(cookie);
        }
        view.addObject("poll", active.getFirst());
    }
}
