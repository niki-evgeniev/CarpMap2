package nevg.carpmap2.Controller;

import nevg.carpmap2.Models.DTO.Users.ErrorRegister;
import nevg.carpmap2.Models.DTO.Users.RegisterDTO;
import nevg.carpmap2.Service.IpAddressService;
import nevg.carpmap2.Service.UsersService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UsersService usersService;

    @Mock
    private IpAddressService ipAddressService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private UserController userController;

    @Test
    void login_ShouldTrackIpCreateSessionAndReturnLoginView() {
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");

        ModelAndView result = userController.login(request);

        assertEquals("login", result.getViewName());
        verify(ipAddressService).checkIpAddressAndAddToDB("127.0.0.1");
        verify(request).getSession(true);
    }

    @Test
    void registerGet_ShouldReturnRegisterView() {
        assertEquals("register", userController.register().getViewName());
    }

    @Test
    void registerPost_ShouldRedirectHome_WhenRegisterIsValidAndServiceReturnsNoErrors() {
        RegisterDTO registerDTO = new RegisterDTO();
        when(bindingResult.hasErrors()).thenReturn(false);
        when(usersService.registerNewUser(registerDTO)).thenReturn(List.of());

        ModelAndView result = userController.register(registerDTO, bindingResult);

        assertEquals("redirect:/", result.getViewName());
        verify(usersService).registerNewUser(registerDTO);
    }

    @Test
    void registerPost_ShouldReturnRegisterViewWithErrors_WhenServiceReturnsErrors() {
        RegisterDTO registerDTO = new RegisterDTO();
        ErrorRegister error = new ErrorRegister();
        List<ErrorRegister> errors = List.of(error);
        when(bindingResult.hasErrors()).thenReturn(false);
        when(usersService.registerNewUser(registerDTO)).thenReturn(errors);

        ModelAndView result = userController.register(registerDTO, bindingResult);

        assertEquals("register", result.getViewName());
        assertSame(errors, result.getModel().get("registerUser"));
    }

    @Test
    void registerPost_ShouldReturnRegisterView_WhenBindingHasErrors() {
        RegisterDTO registerDTO = new RegisterDTO();
        when(bindingResult.hasErrors()).thenReturn(true);

        ModelAndView result = userController.register(registerDTO, bindingResult);

        assertEquals("register", result.getViewName());
        verify(usersService, never()).registerNewUser(registerDTO);
    }

    @Test
    void errorLogin_ShouldReturnLoginViewWithBadCredentials() {
        ModelAndView result = userController.errorLogin();

        assertEquals("login", result.getViewName());
        assertEquals(true, result.getModel().get("bad_credentials"));
    }

    @Test
    void registerDTO_ShouldReturnEmptyRegisterDTO() {
        assertInstanceOf(RegisterDTO.class, userController.registerDTO());
    }
}
