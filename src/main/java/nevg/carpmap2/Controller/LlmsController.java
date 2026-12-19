package nevg.carpmap2.Controller;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LlmsController {

    @GetMapping(value = "/llms.txt", produces = "text/plain;charset=UTF-8")
    public Resource llms() {
        return new ClassPathResource("static/llms.txt");
    }
}
