package nevg.carpmap2.Controller;

import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.ModelAndView;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InviteControllerTest {

    private final InviteController inviteController = new InviteController();

    @Test
    void invite_ShouldReturnInviteView() {
        ModelAndView result = inviteController.invite();

        assertEquals("invite", result.getViewName());
    }
}
