package nevg.carpmap2.Controller;

import nevg.carpmap2.Models.Entity.SendEmail;
import nevg.carpmap2.Repository.SendEmailRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.util.HtmlUtils;

import java.time.LocalDateTime;

@Controller
public class SentMailController {
    private final SendEmailRepository emails;

    public SentMailController(SendEmailRepository emails) {
        this.emails = emails;
    }

    @GetMapping("/mail/sent")
    public ModelAndView sent(@RequestParam(defaultValue = "0") int page) {
        var request = PageRequest.of(Math.max(0, page), 15, Sort.Direction.DESC, "sendTime", "id");
        var messages = emails.findAll(request).map(Message::from);
        if (messages.isEmpty() && page > 0) return new ModelAndView("redirect:/mail/sent");
        return new ModelAndView("mail-sent", "messages", messages);
    }

    public record Message(String email, String subject, LocalDateTime sentAt, String text) {
        static Message from(SendEmail mail) {
            String text = mail.getMessage()
                    .replaceAll("(?i)<(?:br\\s*/?|/p|/div|/li)>", "\n")
                    .replaceAll("</?[a-zA-Z][^<>]*>", "");
            return new Message(mail.getEmail(), mail.getSubject(), mail.getSendTime(),
                    HtmlUtils.htmlUnescape(text).replace('\u00a0', ' ').strip());
        }
    }
}
