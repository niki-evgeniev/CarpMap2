package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Models.DTO.Mail.MailDetailsDTO;
import nevg.carpmap2.Models.Entity.Contact;
import nevg.carpmap2.Repository.ContactRepository;
import nevg.carpmap2.Service.MailService;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Optional;

import static nevg.carpmap2.Cammon.ErrorMessages.ERROR_MAIL_WITH_ID_NOT_FOUND;
import static nevg.carpmap2.Cammon.SuccessfulMessages.SUCCESSFUL_DELETE_MAIL;

@Service
public class MailServiceImpl implements MailService {

    private final ContactRepository contactRepository;
    private final ModelMapper modelMapper;
    private final Logger LOGGER = LoggerFactory.getLogger(MailServiceImpl.class);

    public MailServiceImpl(ContactRepository contactRepository, ModelMapper modelMapper) {
        this.contactRepository = contactRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public Page<MailDetailsDTO> getAllContactMail(Pageable pageable) {

//        Pageable sortedPageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
//                Sort.by(Sort.Direction.DESC, "id"));

        Page<Contact> findAllContact = contactRepository.findAll(pageable);
//        findAllContact.stream().sorted(Comparator.comparing(Contact::getId).reversed());
        Page<MailDetailsDTO> allContact = findAllContact.map(contact -> {
            return modelMapper.map(contact, MailDetailsDTO.class);
        });
        return allContact;
    }

    @Override
    public MailDetailsDTO getDetailsMail(Long id) {
        Optional<Contact> findContactMail = contactRepository.findById(id);
        if (findContactMail.isPresent()) {
            Contact readedContact = findContactMail.get();
            readedContact.setRead(true);
            contactRepository.save(readedContact);
            MailDetailsDTO mailDetailsDTO = modelMapper.map(findContactMail, MailDetailsDTO.class);
            return mailDetailsDTO;

        }
        String errorMassage = String.format(ERROR_MAIL_WITH_ID_NOT_FOUND, id);
        LOGGER.error(errorMassage);
        System.out.println("Method name: getDetailsMail" );
        return null;
    }

    @Override
    public boolean deleteMail(Long id) {
        Optional<Contact> findToDeleteMail = contactRepository.findById(id);
        if (findToDeleteMail.isPresent()) {
            contactRepository.deleteById(id);
            String errMsg = String.format(SUCCESSFUL_DELETE_MAIL, findToDeleteMail.get().getId());
            LOGGER.error(errMsg);
            return true;
        }
        return false;
    }

    @Override
    public long countAllMail() {
        long l = contactRepository.countAllByIsReadFalse();
        return contactRepository.count();
    }

    @Override
    public long countAllNewMail() {
        return contactRepository.countAllByIsReadFalse();
    }
}
