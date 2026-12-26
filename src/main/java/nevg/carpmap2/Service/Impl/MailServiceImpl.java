package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Models.DTO.Mail.MailDetailsDTO;
import nevg.carpmap2.Models.Entity.Contact;
import nevg.carpmap2.Models.Entity.User;
import nevg.carpmap2.Repository.ContactRepository;
import nevg.carpmap2.Repository.UserRepository;
import nevg.carpmap2.Service.MailService;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
public class MailServiceImpl implements MailService {
    private final ContactRepository contacts;
    private final ModelMapper mapper;
    private final UserRepository users;

    public MailServiceImpl(ContactRepository contacts, ModelMapper mapper, UserRepository users) {
        this.contacts = contacts;
        this.mapper = mapper;
        this.users = users;
    }

    private Long actorId() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return users.findByUsername(username).orElseThrow().getId();
    }

    private String username(Long id) {
        return id == null ? null : users.findById(id).map(User::getUsername).orElse("ID " + id);
    }

    private MailDetailsDTO toDto(Contact contact) {
        var dto = mapper.map(contact, MailDetailsDTO.class);
        dto.setDeleter(username(contact.getDeletedBy()));
        return dto;
    }

    @Override
    public Page<MailDetailsDTO> getAllContactMail(Pageable pageable) {
        return contacts.findByDeleted(false, pageable).map(this::toDto);
    }

    @Override
    public Page<MailDetailsDTO> deletedMail(Pageable pageable) {
        return contacts.findByDeleted(true, pageable).map(this::toDto);
    }

    @Override
    @Transactional
    public MailDetailsDTO getDetailsMail(Long id) {
        var contact = contacts.findLockedById(id).orElse(null);
        if (contact == null) return null;
        if (!contact.isDeleted() && !contact.isRead()) {
            contact.setReadBy(actorId());
            contact.setReadAt(LocalDateTime.now());
            contact.setRead(true);
        }
        var dto = toDto(contact);
        dto.setReader(username(contact.getReadBy()));
        return dto;
    }

    @Override
    @Transactional
    public boolean deleteMail(Long id) {
        var contact = contacts.findLockedById(id).orElse(null);
        if (contact == null || contact.isDeleted()) return false;
        contact.setDeletedBy(actorId());
        contact.setDeletedAt(LocalDateTime.now());
        contact.setDeleted(true);
        return true;
    }

    @Override
    @Transactional
    public boolean restoreMail(Long id) {
        var contact = contacts.findLockedById(id).orElse(null);
        if (contact == null || !contact.isDeleted()) return false;
        contact.setDeleted(false);
        contact.setDeletedAt(null);
        contact.setDeletedBy(null);
        return true;
    }

    @Override
    public long countAllMail() { return contacts.countByDeleted(false); }

    @Override
    public long countDeleted() { return contacts.countByDeleted(true); }

    @Override
    public long countAllNewMail() { return contacts.countByDeletedFalseAndIsReadFalse(); }
}
