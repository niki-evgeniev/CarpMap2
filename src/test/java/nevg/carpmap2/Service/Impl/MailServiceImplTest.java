package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Models.DTO.Mail.MailDetailsDTO;
import nevg.carpmap2.Models.Entity.Contact;
import nevg.carpmap2.Repository.ContactRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MailServiceImplTest {

    @Mock
    private ContactRepository contactRepository;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private nevg.carpmap2.Repository.UserRepository users;

    private void login() {
        var actor = new nevg.carpmap2.Models.Entity.User();
        actor.setId(7L);
        var auth = new org.springframework.security.authentication.TestingAuthenticationToken("admin", null, "ROLE_ADMIN");
        org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(auth);
        when(users.findByUsername("admin")).thenReturn(Optional.of(actor));
    }

    @org.junit.jupiter.api.AfterEach
    void clearLogin() {
        org.springframework.security.core.context.SecurityContextHolder.clearContext();
    }

    @InjectMocks
    private MailServiceImpl mailService;

    @Test
    void getAllContactMail_ShouldMapContactsToMailDetailsDTOPage() {
        Contact contact = createContact(1L);
        MailDetailsDTO mappedDTO = new MailDetailsDTO();
        mappedDTO.setId(1L);
        Page<Contact> contactsPage = new PageImpl<>(List.of(contact));

        when(contactRepository.findByDeleted(false, Pageable.unpaged())).thenReturn(contactsPage);
        when(modelMapper.map(contact, MailDetailsDTO.class)).thenReturn(mappedDTO);

        Page<MailDetailsDTO> result = mailService.getAllContactMail(Pageable.unpaged());

        assertFalse(result.isEmpty());
        assertSame(mappedDTO, result.getContent().get(0));
        verify(contactRepository).findByDeleted(false, Pageable.unpaged());
        verify(modelMapper).map(contact, MailDetailsDTO.class);
    }

    @Test
    void getAllContactMail_ShouldReturnEmptyPage_WhenNoContactsExist() {
        when(contactRepository.findByDeleted(false, Pageable.unpaged())).thenReturn(Page.empty());

        Page<MailDetailsDTO> result = mailService.getAllContactMail(Pageable.unpaged());

        assertTrue(result.isEmpty());
        verify(contactRepository).findByDeleted(false, Pageable.unpaged());
        verify(modelMapper, never()).map(any(Contact.class), eq(MailDetailsDTO.class));
    }

    @Test
    void getDetailsMail_ShouldMarkContactAsReadSaveAndReturnMappedDTO_WhenContactExists() {
        Contact contact = createContact(1L);
        login();
        Optional<Contact> optionalContact = Optional.of(contact);
        MailDetailsDTO mappedDTO = new MailDetailsDTO();
        mappedDTO.setId(1L);

        when(contactRepository.findLockedById(1L)).thenReturn(optionalContact);
        when(modelMapper.map(contact, MailDetailsDTO.class)).thenReturn(mappedDTO);

        MailDetailsDTO result = mailService.getDetailsMail(1L);

        assertSame(mappedDTO, result);
        assertTrue(contact.isRead());
        assertEquals(7L, contact.getReadBy());
        assertTrue(contact.getReadAt() != null);
        verify(modelMapper).map(contact, MailDetailsDTO.class);
    }

    @Test
    void getDetailsMail_ShouldReturnNull_WhenContactDoesNotExist() {
        when(contactRepository.findLockedById(99L)).thenReturn(Optional.empty());

        MailDetailsDTO result = mailService.getDetailsMail(99L);

        assertNull(result);
        verify(contactRepository, never()).save(any(Contact.class));
        verify(modelMapper, never()).map(any(), eq(MailDetailsDTO.class));
    }

    @Test
    void deleteMail_ShouldDeleteAndReturnTrue_WhenContactExists() {
        Contact contact = createContact(1L);
        when(contactRepository.findLockedById(1L)).thenReturn(Optional.of(contact));

        login();
        boolean result = mailService.deleteMail(1L);

        assertTrue(result);
        assertTrue(contact.isDeleted());
        assertEquals(7L, contact.getDeletedBy());
        assertTrue(contact.getDeletedAt() != null);
        assertFalse(mailService.deleteMail(1L));
        assertTrue(mailService.restoreMail(1L));
        assertFalse(contact.isDeleted());
        assertNull(contact.getDeletedBy());
        assertNull(contact.getDeletedAt());
        assertFalse(mailService.restoreMail(1L));
        verify(contactRepository, never()).deleteById(any());
    }

    @Test
    void deleteMail_ShouldReturnFalse_WhenContactDoesNotExist() {
        when(contactRepository.findLockedById(99L)).thenReturn(Optional.empty());

        boolean result = mailService.deleteMail(99L);

        assertFalse(result);
        verify(contactRepository, never()).deleteById(any());
    }

    @Test
    void countAllMail_ShouldReturnContactRepositoryCount() {
        when(contactRepository.countByDeleted(false)).thenReturn(10L);

        long result = mailService.countAllMail();

        assertEquals(10L, result);
        verify(contactRepository).countByDeleted(false);
    }

    @Test
    void countAllNewMail_ShouldReturnUnreadContactCount() {
        when(contactRepository.countByDeletedFalseAndIsReadFalse()).thenReturn(3L);

        long result = mailService.countAllNewMail();

        assertEquals(3L, result);
        verify(contactRepository).countByDeletedFalseAndIsReadFalse();
    }

    private static Contact createContact(Long id) {
        Contact contact = new Contact();
        contact.setId(id);
        contact.setName("Test User");
        contact.setEmail("test@example.com");
        contact.setSubject("Test Subject");
        contact.setMessage("Test Message");
        return contact;
    }
}
