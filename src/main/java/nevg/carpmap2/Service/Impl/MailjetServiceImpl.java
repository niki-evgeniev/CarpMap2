package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Models.DTO.Mail.MailSendDTO;
import nevg.carpmap2.Models.Entity.SendEmail;
import nevg.carpmap2.Repository.SendEmailRepository;
import nevg.carpmap2.Service.MailjetService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class MailjetServiceImpl implements MailjetService {
    @Value("${mailjet.api-key}")
    private String apiKey;

    @Value("${mailjet.secret-key}")
    private String secretKey;

    @Value("${mailjet.from-email}")
    private String fromEmail;

    @Value("${mailjet.from-name}")
    private String fromName;

    private final SendEmailRepository sendEmailRepository;

    private final RestClient restClient;

    public MailjetServiceImpl(SendEmailRepository sendEmailRepository, RestClient restClient) {
        this.restClient = restClient;
        this.sendEmailRepository = sendEmailRepository;
    }

    @Override
    public String sendEmail(MailSendDTO mailSendDTO) {
        try {
            ResponseEntity<String> response = restClient.post()
                    .uri("https://api.mailjet.com/v3.1/send")
                    .headers(headers -> headers.setBasicAuth(apiKey, secretKey))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(mapMailjetEmail(mailSendDTO))
                    .retrieve()
                    .onStatus(status -> status.isError(), (request, result) -> {
                        // Handle HTTP errors through the status check below.
                    })
                    .toEntity(String.class);

            String responseBody = response.getBody();

            if (response.getStatusCode().is2xxSuccessful() && responseBody != null) {
                if (responseBody.contains("\"Status\":\"success\"")) {
                    SendEmail sendEmail = new SendEmail();
                    sendEmail.setEmail(mailSendDTO.getToEmail());
                    sendEmail.setMessage(mailSendDTO.getHtmlContent());
                    sendEmail.setSubject(mailSendDTO.getSubject());
                    sendEmailRepository.save(sendEmail);
                    return "SUCCESS";
                } else {
                    return "ERROR";
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "ERROR (Exception): " + e.getMessage();
        }
        return "Error in mailjet server";
    }


    private Map<String, Object> mapMailjetEmail(MailSendDTO mailSendDTO) {
//        mailSendDTO.setTextContent(mailSendDTO.getHtmlContent());
        String plainText = mailSendDTO.getHtmlContent() != null
                ? mailSendDTO.getHtmlContent()
                .replaceAll("<[^>]*>", " ")  // маха HTML тагове
                .replaceAll("&nbsp;", " ")
                .replaceAll("&amp;", "&")
                .replaceAll("\\s+", " ")      // слива излишни интервали
                .trim()
                : "";

        return Map.of(
                "Messages", List.of(
                        Map.of(
                                "From", Map.of("Email", fromEmail, "Name", fromName),
                                "To", List.of(Map.of("Email", mailSendDTO.getToEmail(), "Name", mailSendDTO.getToName())),
                                "Sender", Map.of("Email", fromEmail, "Name", fromName),
                                "Subject", mailSendDTO.getSubject(),
                                "TextPart", plainText,   // plain text
                                "HTMLPart", wrapHtml(mailSendDTO.getHtmlContent())   ,  // rich HTML
                                "TrackOpens", "disabled",   // ← добави това
                                "TrackClicks", "disabled"   // ← и това

                        )
                )
        );
    }

    private String wrapHtml(String content) {
        return """
                    <div style='font-family:Arial,sans-serif; font-size:16px; line-height:1.6; color:#333; max-width:600px; margin:0 auto; padding:20px;'>
                        <p>%s</p>
                        <hr style='border:none; border-top:1px solid #eee; margin:20px 0;'/>
                        <p style='font-size:12px; color:#999;'>
                            Това съобщение е изпратено от carpmap.bg<br/>
                            При въпроси: info@carpmap.bg
                        </p>
                    </div>
                """.formatted(content);
    }
}

