package nevg.carpmap2.Interceptor;

import nevg.carpmap2.Service.BannedUserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.servlet.View;
import org.thymeleaf.spring6.view.ThymeleafViewResolver;

import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BannedUserInterceptorTest {

    @Mock
    private ThymeleafViewResolver thymeleafViewResolver;

    @Mock
    private BannedUserService bannedUserService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private Object handler;

    @Mock
    private View view;

    @InjectMocks
    private BannedUserInterceptor bannedUserInterceptor;

    @Test
    void preHandle_ShouldAllowRequest_WhenIpIsNotBanned() throws Exception {
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(bannedUserService.checkIfIpAddressIsBanned("127.0.0.1")).thenReturn(false);

        boolean result = bannedUserInterceptor.preHandle(request, response, handler);

        assertTrue(result);
        verify(bannedUserService).checkIfIpAddressIsBanned("127.0.0.1");
        verifyNoInteractions(thymeleafViewResolver);
    }

    @Test
    void preHandle_ShouldRenderBannedUserViewAndBlockRequest_WhenIpIsBanned() throws Exception {
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(bannedUserService.checkIfIpAddressIsBanned("127.0.0.1")).thenReturn(true);
        when(thymeleafViewResolver.resolveViewName("bannedUser", Locale.getDefault())).thenReturn(view);

        boolean result = bannedUserInterceptor.preHandle(request, response, handler);

        assertFalse(result);
        verify(thymeleafViewResolver).resolveViewName("bannedUser", Locale.getDefault());
        verify(view).render(eq(Map.of()), eq(request), eq(response));
    }

    @Test
    void preHandle_ShouldBlockRequestWithoutRendering_WhenBannedUserViewIsMissing() throws Exception {
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(bannedUserService.checkIfIpAddressIsBanned("127.0.0.1")).thenReturn(true);
        when(thymeleafViewResolver.resolveViewName("bannedUser", Locale.getDefault())).thenReturn(null);

        boolean result = bannedUserInterceptor.preHandle(request, response, handler);

        assertFalse(result);
        verify(thymeleafViewResolver).resolveViewName("bannedUser", Locale.getDefault());
        verify(view, never()).render(anyMap(), eq(request), eq(response));
    }
}
