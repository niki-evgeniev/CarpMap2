package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Models.DTO.Mail.MailSendDTO;
import nevg.carpmap2.Models.Entity.SendEmail;
import nevg.carpmap2.Repository.SendEmailRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings({"rawtypes", "unchecked"})
class MailjetServiceImplTest {

    @Mock
    private SendEmailRepository sendEmailRepository;

    private MailjetServiceImpl mailjetService;

    @BeforeEach
    void setUp() {
        mailjetService = new MailjetServiceImpl(sendEmailRepository);
        ReflectionTestUtils.setField(mailjetService, "apiKey", "api-key");
        ReflectionTestUtils.setField(mailjetService, "secretKey", "secret-key");
        ReflectionTestUtils.setField(mailjetService, "fromEmail", "sender@example.com");
        ReflectionTestUtils.setField(mailjetService, "fromName", "CarpMap");
    }

    @Test
    void sendEmail_ShouldReturnSuccessAndSaveEmail_WhenMailjetReturnsSuccessStatus() {
        MailSendDTO mailSendDTO = createMailSendDTO();

        try (MockedConstruction<RestTemplate> ignored = mockConstruction(RestTemplate.class,
                (mock, context) -> when(mock.postForEntity(
                        eq("https://api.mailjet.com/v3.1/send"),
                        any(HttpEntity.class),
                        eq(String.class)
                )).thenReturn(new ResponseEntity<>("{\"Messages\":[{\"Status\":\"success\"}]}", HttpStatus.OK)))) {

            String result = mailjetService.sendEmail(mailSendDTO);

            assertEquals("SUCCESS", result);
            ArgumentCaptor<SendEmail> sendEmailCaptor = ArgumentCaptor.forClass(SendEmail.class);
            verify(sendEmailRepository).save(sendEmailCaptor.capture());

            SendEmail savedEmail = sendEmailCaptor.getValue();
            assertEquals("receiver@example.com", savedEmail.getEmail());
            assertEquals("Test Subject", savedEmail.getSubject());
            assertEquals("<strong>Hello</strong>&nbsp;&amp; welcome", savedEmail.getMessage());
        }
    }

    @Test
    void sendEmail_ShouldBuildMailjetRequestWithAuthHeadersAndPlainTextContent() {
        MailSendDTO mailSendDTO = createMailSendDTO();

        try (MockedConstruction<RestTemplate> constructed = mockConstruction(RestTemplate.class,
                (mock, context) -> when(mock.postForEntity(
                        eq("https://api.mailjet.com/v3.1/send"),
                        any(HttpEntity.class),
                        eq(String.class)
                )).thenReturn(new ResponseEntity<>("{\"Status\":\"success\"}", HttpStatus.OK)))) {

            mailjetService.sendEmail(mailSendDTO);

            RestTemplate restTemplate = constructed.constructed().get(0);
            ArgumentCaptor<HttpEntity> requestCaptor = ArgumentCaptor.forClass(HttpEntity.class);
            verify(restTemplate).postForEntity(
                    eq("https://api.mailjet.com/v3.1/send"),
                    requestCaptor.capture(),
                    eq(String.class)
            );

            HttpEntity request = requestCaptor.getValue();
            assertTrue(request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION).startsWith("Basic "));
            assertEquals("application/json", request.getHeaders().getContentType().toString());

            Map<String, Object> body = (Map<String, Object>) request.getBody();
            List<Map<String, Object>> messages = (List<Map<String, Object>>) body.get("Messages");
            Map<String, Object> message = messages.get(0);

            assertEquals("Hello & welcome", message.get("TextPart"));
            assertTrue(message.get("HTMLPart").toString().contains("<strong>Hello</strong>&nbsp;&amp; welcome"));
            assertEquals("disabled", message.get("TrackOpens"));
            assertEquals("disabled", message.get("TrackClicks"));
        }
    }

    @Test
    void sendEmail_ShouldReturnError_WhenMailjetResponseDoesNotContainSuccessStatus() {
        MailSendDTO mailSendDTO = createMailSendDTO();

        try (MockedConstruction<RestTemplate> ignored = mockConstruction(RestTemplate.class,
                (mock, context) -> when(mock.postForEntity(
                        eq("https://api.mailjet.com/v3.1/send"),
                        any(HttpEntity.class),
                        eq(String.class)
                )).thenReturn(new ResponseEntity<>("{\"Status\":\"error\"}", HttpStatus.OK)))) {

            String result = mailjetService.sendEmail(mailSendDTO);

            assertEquals("ERROR", result);
            verify(sendEmailRepository, never()).save(any(SendEmail.class));
        }
    }

    @Test
    void sendEmail_ShouldReturnMailjetServerError_WhenResponseIsNotSuccessful() {
        MailSendDTO mailSendDTO = createMailSendDTO();

        try (MockedConstruction<RestTemplate> ignored = mockConstruction(RestTemplate.class,
                (mock, context) -> when(mock.postForEntity(
                        eq("https://api.mailjet.com/v3.1/send"),
                        any(HttpEntity.class),
                        eq(String.class)
                )).thenReturn(new ResponseEntity<>("{}", HttpStatus.BAD_REQUEST)))) {

            String result = mailjetService.sendEmail(mailSendDTO);

            assertEquals("Error in mailjet server", result);
            verify(sendEmailRepository, never()).save(any(SendEmail.class));
        }
    }

    @Test
    void sendEmail_ShouldReturnExceptionMessage_WhenRestTemplateFails() {
        MailSendDTO mailSendDTO = createMailSendDTO();

        try (MockedConstruction<RestTemplate> ignored = mockConstruction(RestTemplate.class,
                (mock, context) -> when(mock.postForEntity(
                        eq("https://api.mailjet.com/v3.1/send"),
                        any(HttpEntity.class),
                        eq(String.class)
                )).thenThrow(new RuntimeException("Mailjet unavailable")))) {

            String result = mailjetService.sendEmail(mailSendDTO);

            assertEquals("ERROR (Exception): Mailjet unavailable", result);
            verify(sendEmailRepository, never()).save(any(SendEmail.class));
        }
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
