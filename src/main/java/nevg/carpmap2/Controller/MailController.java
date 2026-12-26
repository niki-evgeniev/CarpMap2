package nevg.carpmap2.Controller;


import nevg.carpmap2.Models.DTO.Mail.MailDetailsDTO;
import nevg.carpmap2.Models.DTO.Mail.MailSendDTO;
import nevg.carpmap2.Service.MailService;
import nevg.carpmap2.Service.MailjetService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.stereotype.Controller;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;


@Controller
public class MailController {

    private final MailService mailService;
    private final MailjetService mailjetService;

    public MailController(MailService mailService, MailjetService mailjetService) {
        this.mailService = mailService;
        this.mailjetService = mailjetService;
    }

    @GetMapping("/mail")
    public ModelAndView mail(@PageableDefault(size = 9)
                             @SortDefault(sort = "isRead", direction = Sort.Direction.ASC)
                             @SortDefault(sort = {"addedDate", "id"}, direction = Sort.Direction.DESC)
                             Pageable pageable) {

        Page<MailDetailsDTO> allContactMail = mailService.getAllContactMail(pageable);
        if (allContactMail.isEmpty() && allContactMail.getNumber() > 0) return new ModelAndView("redirect:/mail");
        return folder(allContactMail, false);
    }

    @GetMapping("/mail/deleted")
    public ModelAndView deleted(@PageableDefault(size = 9, sort = {"deletedAt", "id"}, direction = Sort.Direction.DESC)
                                Pageable pageable) {
        var page = mailService.deletedMail(pageable);
        if (page.isEmpty() && page.getNumber() > 0) return new ModelAndView("redirect:/mail/deleted");
        return folder(page, true);
    }

    private ModelAndView folder(Page<MailDetailsDTO> allContactMail, boolean trash) {
        long countAllMail = mailService.countAllMail();
        long countNewMail = mailService.countAllNewMail();

        ModelAndView modelAndView = new ModelAndView("mail");
        modelAndView.addObject("trash", trash);
        modelAndView.addObject("countDeleted", mailService.countDeleted());
        modelAndView.addObject("allContact", allContactMail);
        modelAndView.addObject("countAllMail", countAllMail);
        modelAndView.addObject("countNewMail", countNewMail);
        return modelAndView;
    }

    @GetMapping("mail/details/{id}")
    public ModelAndView mailDetail(@PathVariable("id") Long id) {

        ModelAndView modelAndView = new ModelAndView("mailDetails");

        MailDetailsDTO mailDetailsDTO = mailService.getDetailsMail(id);
        if (mailDetailsDTO == null) {
            return new ModelAndView("errors/errorFindPage");
        }

        modelAndView.addObject("mailDetail", mailDetailsDTO);
        return modelAndView;
    }

    @DeleteMapping("contact/delete/{id}")
    public ModelAndView deleteMail(@PathVariable("id") Long id, RedirectAttributes flash) {
        flash.addFlashAttribute("mailNotice", mailService.deleteMail(id)
                ? "Писмото е преместено в „Изтрити“." : "Писмото вече не е във входящата поща.");
        return new ModelAndView("redirect:/mail");
    }

    @PostMapping("/mail/restore/{id}")
    public ModelAndView restore(@PathVariable("id") Long id, RedirectAttributes flash) {
        flash.addFlashAttribute("mailNotice", mailService.restoreMail(id)
                ? "Писмото е възстановено." : "Писмото вече не е в „Изтрити“.");
        return new ModelAndView("redirect:/mail");
    }

    @GetMapping("/sendMail")
    public ModelAndView getSendMail() {
        return new ModelAndView("mailSend");
    }

    @PostMapping("/sendMail")
    public ModelAndView sendMail(@Valid MailSendDTO mailSendDTO, BindingResult bindingResult) {
        ModelAndView modelAndView = new ModelAndView("message/message");
        String message = "";
        if (!bindingResult.hasErrors()) {
            String sendEmail = mailjetService.sendEmail(mailSendDTO);
            switch (sendEmail) {
                case "SUCCESS":
                    message = "Успешно изпратихте имейл";
                    System.out.println("Успешно изпратихте имейл на " + mailSendDTO.getToEmail());
                    break;
                case "ERROR":
                    message = "Невалиден имейл";
                    break;
                case "Error in mailjet server":
                    message = "Има проблем с изпращането на емайли";
                    break;
            }
            modelAndView.addObject("message", message);
            return modelAndView;
        }
        return new ModelAndView("mailSend");
    }

    @GetMapping("/testMail")
    public ModelAndView testMailMsg(){
        ModelAndView modelAndView = new ModelAndView("message/message");
        modelAndView.addObject("message", "Има проблем с изпращането на емайли");
        return modelAndView;
    }
}
