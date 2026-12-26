package nevg.carpmap2;

import nevg.carpmap2.Models.Entity.SendEmail;
import nevg.carpmap2.Repository.SendEmailRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:sentmail;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop", "carpmap2.database-initialization=false", "carpmap2.scheduling=false"
})
@Transactional
class SentMailIntegrationTest {
    @Autowired WebApplicationContext context;
    @Autowired SendEmailRepository emails;
    private MockMvc mvc;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void composeFormIsAdminOnlyAndIncludesMailFields() throws Exception {
        mvc.perform(get("/sendMail").with(user("mod").roles("MODERATOR"))).andExpect(status().isForbidden());
        mvc.perform(get("/sendMail").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(stringContainsInOrder("Ново писмо", "action=\"/sendMail\"",
                        "name=\"toEmail\"", "name=\"subject\"", "name=\"htmlContent\"", "Изпрати писмото")))
                .andExpect(content().string(containsString("name=\"_csrf\"")));
    }

    @Test
    void onlyAdminsCanReadSentMail() throws Exception {
        mvc.perform(get("/mail/sent").with(user("mod").roles("MODERATOR"))).andExpect(status().isForbidden());
        mvc.perform(get("/mail/sent").with(user("member"))).andExpect(status().isForbidden());
        mvc.perform(get("/mail/sent").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(stringContainsInOrder("Изпрати поща", "Изпратени", "Все още няма изпратени писма.")));
    }

    @Test
    void showsLatestFirstAndEscapesHtml() throws Exception {
        for (int i = 0; i < 16; i++) {
            var mail = new SendEmail();
            mail.setEmail("recipient@example.com");
            mail.setSubject("Писмо " + i);
            mail.setMessage("<b>Здравейте</b> &amp; &lt;script&gt;");
            emails.save(mail);
        }
        var admin = user("admin").roles("ADMIN");
        mvc.perform(get("/mail/sent").with(admin))
                .andExpect(status().isOk())
                .andExpect(content().string(stringContainsInOrder("Общо писма: 16", "recipient@example.com",
                        "Писмо 15", "Здравейте &amp; &lt;script&gt;", "Писмо 14", "Следваща страница")))
                .andExpect(content().string(not(containsString("Писмо 0"))));
        mvc.perform(get("/mail/sent?page=1").with(admin))
                .andExpect(content().string(stringContainsInOrder("Писмо 0", "Предишна страница")));
    }
}
