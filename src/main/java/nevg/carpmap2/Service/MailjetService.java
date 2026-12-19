package nevg.carpmap2.Service;

import nevg.carpmap2.Models.DTO.Mail.MailSendDTO;
import jakarta.validation.Valid;

public interface MailjetService {
    String sendEmail(@Valid MailSendDTO mailSendDTO);

}
