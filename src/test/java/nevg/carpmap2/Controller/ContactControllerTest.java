package nevg.carpmap2.Controller;

import nevg.carpmap2.Models.DTO.ContactDTO;
import nevg.carpmap2.Service.ContactService;
import nevg.carpmap2.Service.IpAddressService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.ModelAndView;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContactControllerTest {

    @Mock
    private ContactService contactService;

    @Mock
    private IpAddressService ipAddressService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private ContactController contactController;

    @Test
    void contactGet_ShouldReturnContactViewWithCurrentUrlAndNavbar() {
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(request.getRequestURI()).thenReturn("/contact");

        ModelAndView result = contactController.contact(request);

        assertEquals("contact", result.getViewName());
        assertEquals("/contact", result.getModel().get("currentUrl"));
        assertEquals("navbar", result.getModel().get("navbar"));
        verify(ipAddressService).checkIpAddressAndAddToDB("127.0.0.1");
        verify(request).getSession(true);
    }

    @Test
    void contactPost_ShouldReturnContactView_WhenBindingHasErrors() {
        ContactDTO contactDTO = new ContactDTO();
        when(bindingResult.hasErrors()).thenReturn(true);

        ModelAndView result = contactController.contact(contactDTO, bindingResult);

        assertEquals("contact", result.getViewName());
        verify(contactService, never()).saveContact(contactDTO);
    }

    @Test
    void contactPost_ShouldSaveContactAndReturnMessageView_WhenBindingHasNoErrors() {
        ContactDTO contactDTO = new ContactDTO();
        when(bindingResult.hasErrors()).thenReturn(false);
        when(contactService.saveContact(contactDTO)).thenReturn(true);

        ModelAndView result = contactController.contact(contactDTO, bindingResult);

        assertEquals("message/message", result.getViewName());
        assertTrue(result.getModel().containsKey("message"));
        verify(contactService).saveContact(contactDTO);
    }

    @Test
    void contactDTO_ShouldReturnEmptyContactDTO() {
        assertInstanceOf(ContactDTO.class, contactController.contactDTO());
    }
}
