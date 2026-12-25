package nevg.carpmap2.Controller;

import jakarta.servlet.http.HttpServletRequest;
import nevg.carpmap2.Interceptor.PollInterceptor;
import nevg.carpmap2.Service.PollService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class PollController {
    private static final String ADMIN = "/admin/settings/poll";
    private final PollService polls;

    public PollController(PollService polls) {
        this.polls = polls;
    }

    @GetMapping(ADMIN)
    public String admin(Model model) {
        model.addAttribute("polls", polls.list(false, null));
        return "admin-poll";
    }

    @PostMapping(ADMIN)
    public String create(@RequestParam String question, @RequestParam String answers,
                         @RequestParam int maxChoices, Model model, RedirectAttributes flash) {
        try {
            polls.create(question, answers, maxChoices);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("question", question);
            model.addAttribute("answers", answers);
            model.addAttribute("maxChoices", maxChoices);
            return admin(model);
        }
        flash.addFlashAttribute("saved", "Анкетата е създадена. Изберете true и запазете, за да я публикувате.");
        return "redirect:" + ADMIN;
    }

    @PostMapping(ADMIN + "/status")
    public String status(@RequestParam long id, @RequestParam boolean enabled, RedirectAttributes flash) {
        try {
            polls.setEnabled(id, enabled);
            flash.addFlashAttribute("saved", enabled ? "Анкетата е публикувана." : "Анкетата е спряна.");
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:" + ADMIN;
    }

    @PostMapping("/poll/vote")
    public String vote(@RequestParam long id, @RequestParam(defaultValue = "") List<Integer> choices,
                       HttpServletRequest request, RedirectAttributes flash) {
        String key = PollInterceptor.voter(request);
        if (key == null) {
            flash.addFlashAttribute("voteError", "За гласуване като гост разрешете бисквитките.");
        } else if (!polls.vote(id, key, choices)) {
            flash.addFlashAttribute("voteError", "Гласът не е записан. Проверете въпроса и броя на отговорите.");
        }
        return "redirect:/#home-poll";
    }
}
