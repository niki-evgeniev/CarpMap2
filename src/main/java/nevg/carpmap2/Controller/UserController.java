package nevg.carpmap2.Controller;

import nevg.carpmap2.Models.DTO.Users.ErrorRegister;
import nevg.carpmap2.Models.DTO.Users.RegisterDTO;
import nevg.carpmap2.Service.IpAddressService;
import nevg.carpmap2.Service.UsersService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

import static nevg.carpmap2.Cammon.UsersMessages.ERROR_LOGIN;

@Controller
@RequestMapping("/users/")
public class UserController {

    private final UsersService usersService;
    private final IpAddressService ipAddressService;

    public UserController(UsersService usersService, IpAddressService ipAddressService) {
        this.usersService = usersService;
        this.ipAddressService = ipAddressService;
    }

    @GetMapping("login")
    public ModelAndView login(HttpServletRequest request) {
        ipAddressService.checkIpAddressAndAddToDB(request.getRemoteAddr());
        request.getSession(true);
        System.out.println("LOGIN type opening");
        return new ModelAndView("login");
    }

    @GetMapping("register")
    public ModelAndView register() {
        return new ModelAndView("register");
    }

    @PostMapping("register")
    public ModelAndView register(@Valid RegisterDTO registerDTO,
                                 BindingResult bindingResult) {
        if (!bindingResult.hasErrors()) {
            List<ErrorRegister> registerUsersErrors = usersService.registerNewUser(registerDTO);

            if (!registerUsersErrors.isEmpty()) {
                ModelAndView modelAndView = new ModelAndView("register");
                modelAndView.addObject("registerUser", registerUsersErrors);
                return modelAndView;
            } else {
                return new ModelAndView("redirect:/");
            }
        } else {
            for (ObjectError allError : bindingResult.getAllErrors()) {
                System.out.println(allError.getDefaultMessage());
            }
        }
        return new ModelAndView("register");
    }

    @RequestMapping("/login-error")
    public ModelAndView errorLogin() {
        ModelAndView modelAndView = new ModelAndView("login");
        modelAndView.addObject("bad_credentials", true);
        System.out.println(ERROR_LOGIN);
        return modelAndView;
    }

    @ModelAttribute
    RegisterDTO registerDTO() {
        return new RegisterDTO();
    }
}
