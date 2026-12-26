package nevg.carpmap2.Service;

import nevg.carpmap2.Models.DTO.Mail.MailDetailsDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MailService {

    Page<MailDetailsDTO> getAllContactMail(Pageable pageable);

    MailDetailsDTO getDetailsMail(Long id);

    boolean deleteMail(Long id);

    Page<MailDetailsDTO> deletedMail(Pageable pageable);
    long countDeleted();
    boolean restoreMail(Long id);

    long countAllMail();

    long countAllNewMail();

}
