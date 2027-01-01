package nevg.carpmap2.Controller;

import nevg.carpmap2.Service.LlmsService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class LlmsController {
    private final LlmsService llms;

    public LlmsController(LlmsService llms) {
        this.llms = llms;
    }

    @GetMapping(value = "/llms.txt", produces = "text/plain;charset=UTF-8")
    public String llms() {
        String document = llms.document();
        if (document == null) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        return document;
    }
}
