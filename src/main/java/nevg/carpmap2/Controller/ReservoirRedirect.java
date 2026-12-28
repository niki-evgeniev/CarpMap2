package nevg.carpmap2.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;

final class ReservoirRedirect {
    private ReservoirRedirect() {}

    static ModelAndView details(String slug, HttpStatus status) {
        String segment = UriUtils.encodePathSegment(slug, StandardCharsets.UTF_8);
        var view = new ModelAndView("redirect:/reservoirs/" + segment);
        view.setStatus(status);
        return view;
    }
}
