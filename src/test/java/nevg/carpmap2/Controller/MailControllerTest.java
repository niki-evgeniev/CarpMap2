package nevg.carpmap2.Controller;

import nevg.carpmap2.Models.DTO.Mail.MailDetailsDTO;
import nevg.carpmap2.Models.DTO.Mail.MailSendDTO;
import nevg.carpmap2.Service.MailService;
import nevg.carpmap2.Service.MailjetService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MailControllerTest {

    @Mock
    private MailService mailService;

    @Mock
    private MailjetService mailjetService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private MailController mailController;

    @Test
    void inboxPagesPrioritizeUnreadThenNewestFirst() throws Exception {
        var request = new MockHttpServletRequest("GET", "/mail");
        request.setParameter("page", "1");
        var parameter = new MethodParameter(MailController.class.getMethod("mail", Pageable.class), 0);
        var pageable = new PageableHandlerMethodArgumentResolver()
                .resolveArgument(parameter, null, new ServletWebRequest(request), null);

        assertEquals(PageRequest.of(1, 9, Sort.by(Sort.Order.asc("isRead"),
                Sort.Order.desc("addedDate"), Sort.Order.desc("id"))), pageable);
    }

    @Test
    void mail_ShouldReturnMailViewWithContactsAndCounters() {
        Page<MailDetailsDTO> mailPage = new PageImpl<>(List.of(new MailDetailsDTO()));
        when(mailService.getAllContactMail(Pageable.unpaged())).thenReturn(mailPage);
        when(mailService.countAllMail()).thenReturn(10L);
        when(mailService.countAllNewMail()).thenReturn(3L);

        ModelAndView result = mailController.mail(Pageable.unpaged());

        assertEquals("mail", result.getViewName());
        assertSame(mailPage, result.getModel().get("allContact"));
        assertEquals(10L, result.getModel().get("countAllMail"));
        assertEquals(3L, result.getModel().get("countNewMail"));
    }

    @Test
    void mailDetail_ShouldReturnDetailsView_WhenMailExists() {
        MailDetailsDTO mailDetailsDTO = new MailDetailsDTO();
        when(mailService.getDetailsMail(1L)).thenReturn(mailDetailsDTO);

        ModelAndView result = mailController.mailDetail(1L);

        assertEquals("mailDetails", result.getViewName());
        assertSame(mailDetailsDTO, result.getModel().get("mailDetail"));
    }

    @Test
    void mailDetail_ShouldReturnErrorView_WhenMailDoesNotExist() {
        when(mailService.getDetailsMail(99L)).thenReturn(null);

        ModelAndView result = mailController.mailDetail(99L);

        assertEquals("errors/errorFindPage", result.getViewName());
    }

    @Test
    void deleteMail_ShouldDeleteAndRedirectToMail() {
        when(mailService.deleteMail(1L)).thenReturn(true);

        ModelAndView result = mailController.deleteMail(1L, new org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap());

        assertEquals("redirect:/mail", result.getViewName());
        verify(mailService).deleteMail(1L);
    }

    @Test
    void getSendMail_ShouldReturnMailSendView() {
        ModelAndView result = mailController.getSendMail();

        assertEquals("mailSend", result.getViewName());
    }

    @Test
    void sendMail_ShouldReturnMailSendView_WhenBindingHasErrors() {
        MailSendDTO mailSendDTO = new MailSendDTO();
        when(bindingResult.hasErrors()).thenReturn(true);

        ModelAndView result = mailController.sendMail(mailSendDTO, bindingResult);

        assertEquals("mailSend", result.getViewName());
        verify(mailjetService, never()).sendEmail(mailSendDTO);
    }

    @Test
    void sendMail_ShouldReturnSuccessMessage_WhenMailjetReturnsSuccess() {
        MailSendDTO mailSendDTO = new MailSendDTO();
        when(bindingResult.hasErrors()).thenReturn(false);
        when(mailjetService.sendEmail(mailSendDTO)).thenReturn("SUCCESS");

        ModelAndView result = mailController.sendMail(mailSendDTO, bindingResult);

        assertEquals("message/message", result.getViewName());
        assertTrue(result.getModel().containsKey("message"));
        verify(mailjetService).sendEmail(mailSendDTO);
    }

    @Test
    void sendMail_ShouldReturnInvalidEmailMessage_WhenMailjetReturnsError() {
        MailSendDTO mailSendDTO = new MailSendDTO();
        when(bindingResult.hasErrors()).thenReturn(false);
        when(mailjetService.sendEmail(mailSendDTO)).thenReturn("ERROR");

        ModelAndView result = mailController.sendMail(mailSendDTO, bindingResult);

        assertEquals("message/message", result.getViewName());
        assertTrue(result.getModel().containsKey("message"));
    }

    @Test
    void sendMail_ShouldReturnServerProblemMessage_WhenMailjetServerFails() {
        MailSendDTO mailSendDTO = new MailSendDTO();
        when(bindingResult.hasErrors()).thenReturn(false);
        when(mailjetService.sendEmail(mailSendDTO)).thenReturn("Error in mailjet server");

        ModelAndView result = mailController.sendMail(mailSendDTO, bindingResult);

        assertEquals("message/message", result.getViewName());
        assertTrue(result.getModel().containsKey("message"));
    }

    @Test
    void testMailMsg_ShouldReturnProblemMessageView() {
        ModelAndView result = mailController.testMailMsg();

        assertEquals("message/message", result.getViewName());
        assertTrue(result.getModel().containsKey("message"));
    }
}
