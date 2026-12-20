package nevg.carpmap2.Controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import nevg.carpmap2.Service.SiteNoticeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class SiteNoticeController {
    private final SiteNoticeService notices;

    public SiteNoticeController(SiteNoticeService notices) {
        this.notices = notices;
    }

    @GetMapping("/admin/settings/message")
    public String edit(Model model) {
        var notice = notices.current();
        NoticeForm form = new NoticeForm();
        form.setTitle(notice.title());
        form.setExplanation(notice.explanation());
        form.setEnabled(notice.enabled());
        model.addAttribute("noticeForm", form);
        return "admin-site-notice";
    }

    @PostMapping("/admin/settings/message")
    public String save(@Valid @ModelAttribute("noticeForm") NoticeForm form, BindingResult errors,
                       RedirectAttributes redirect) {
        if (!errors.hasErrors() && form.isEnabled() && form.getTitle().isBlank() && form.getExplanation().isBlank()) {
            errors.reject("notice.empty", "Въведете заглавие или пояснение, за да активирате съобщението.");
        }
        if (errors.hasErrors()) return "admin-site-notice";
        notices.save(form.getTitle(), form.getExplanation(), form.isEnabled());
        redirect.addFlashAttribute("noticeSaved", true);
        return "redirect:/admin/settings/message";
    }

    public static class NoticeForm {
        @NotNull
        @Size(max = 160, message = "Заглавието може да бъде до 160 символа.")
        private String title = "";
        @NotNull
        @Size(max = 1500, message = "Пояснението може да бъде до 1500 символа.")
        private String explanation = "";
        private boolean enabled;

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getExplanation() { return explanation; }
        public void setExplanation(String explanation) { this.explanation = explanation; }
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
    }
}