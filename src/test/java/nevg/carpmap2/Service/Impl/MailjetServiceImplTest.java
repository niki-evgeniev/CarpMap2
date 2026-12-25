package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Models.DTO.Mail.MailSendDTO;
import nevg.carpmap2.Models.Entity.SendEmail;
import nevg.carpmap2.Repository.SendEmailRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.io.IOException;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

@ExtendWith(MockitoExtension.class)
class MailjetServiceImplTest {
    private static final String URL = "https://api.mailjet.com/v3.1/send";
    @Mock
    private SendEmailRepository sendEmailRepository;
    private MockRestServiceServer server;
    private MailjetServiceImpl mailjetService;

    @BeforeEach
    void setUp() {
        var builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        mailjetService = new MailjetServiceImpl(sendEmailRepository, builder.build());
        ReflectionTestUtils.setField(mailjetService, "apiKey", "api-key");
        ReflectionTestUtils.setField(mailjetService, "secretKey", "secret-key");
        ReflectionTestUtils.setField(mailjetService, "fromEmail", "sender@example.com");
        ReflectionTestUtils.setField(mailjetService, "fromName", "CarpMap");
    }

    @Test
    void savesSuccessfulEmail() {
        server.expect(requestTo(URL)).andRespond(withSuccess(
                "{\"Messages\":[{\"Status\":\"success\"}]}", MediaType.APPLICATION_JSON));
        assertEquals("SUCCESS", mailjetService.sendEmail(createMailSendDTO()));
        server.verify();
        var captor = ArgumentCaptor.forClass(SendEmail.class);
        verify(sendEmailRepository).save(captor.capture());
        SendEmail saved = captor.getValue();
        assertEquals("receiver@example.com", saved.getEmail());
        assertEquals("Test Subject", saved.getSubject());
        assertEquals("<strong>Hello</strong>&nbsp;&amp; welcome", saved.getMessage());
    }

    @Test
    void sendsAuthenticatedJsonWithPlainTextAndHtml() {
        server.expect(requestTo(URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Basic " + HttpHeaders.encodeBasicAuth("api-key", "secret-key", null)))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.Messages[0].TextPart").value("Hello & welcome"))
                .andExpect(jsonPath("$.Messages[0].HTMLPart").value(containsString("<strong>Hello</strong>&nbsp;&amp; welcome")))
                .andExpect(jsonPath("$.Messages[0].TrackOpens").value("disabled"))
                .andExpect(jsonPath("$.Messages[0].TrackClicks").value("disabled"))
                .andRespond(withSuccess("{\"Status\":\"success\"}", MediaType.APPLICATION_JSON));
        assertEquals("SUCCESS", mailjetService.sendEmail(createMailSendDTO()));
        server.verify();
    }

    @Test
    void rejectsUnsuccessfulMessage() {
        server.expect(requestTo(URL)).andRespond(withSuccess("{\"Status\":\"error\"}", MediaType.APPLICATION_JSON));
        assertEquals("ERROR", mailjetService.sendEmail(createMailSendDTO()));
        server.verify();
        verifyNoInteractions(sendEmailRepository);
    }

    @Test
    void rejectsHttpError() {
        server.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.BAD_REQUEST).body("{}"));
        assertEquals("Error in mailjet server", mailjetService.sendEmail(createMailSendDTO()));
        server.verify();
        verifyNoInteractions(sendEmailRepository);
    }

    @Test
    void reportsConnectionFailure() {
        server.expect(requestTo(URL)).andRespond(withException(new IOException("Mailjet unavailable")));
        String result = mailjetService.sendEmail(createMailSendDTO());
        assertTrue(result.startsWith("ERROR (Exception): "));
        assertTrue(result.contains("Mailjet unavailable"));
        server.verify();
        verifyNoInteractions(sendEmailRepository);
    }

    private static MailSendDTO createMailSendDTO() {
        MailSendDTO mailSendDTO = new MailSendDTO();
        mailSendDTO.setToName("Receiver");
        mailSendDTO.setToEmail("receiver@example.com");
        mailSendDTO.setSubject("Test Subject");
        mailSendDTO.setHtmlContent("<strong>Hello</strong>&nbsp;&amp; welcome");
        return mailSendDTO;
    }
}
