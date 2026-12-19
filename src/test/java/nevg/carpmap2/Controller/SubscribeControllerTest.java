package nevg.carpmap2.Controller;

import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.ModelAndView;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SubscribeControllerTest {

    private final SubscribeController subscribeController = new SubscribeController();

    @Test
    void subscribe_ShouldReturnIndexView() {
        ModelAndView result = subscribeController.subscribe("test@example.com");

        assertEquals("index", result.getViewName());
    }
}
