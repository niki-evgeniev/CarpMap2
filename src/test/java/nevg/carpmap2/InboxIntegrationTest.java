package nevg.carpmap2;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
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
class InboxIntegrationTest {
    @Autowired WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Autowired nevg.carpmap2.Repository.ContactRepository contacts;
    @Autowired nevg.carpmap2.Repository.UserRepository users;

    @Test
    void trashPreservesUnreadAndRecordsFirstReader() throws Exception {
        var moderator = new nevg.carpmap2.Models.Entity.User();
        moderator.setUsername("mod");
        moderator.setEmail("mod@example.org");
        moderator.setPassword("unused");
        moderator.setFirstName("Test");
        moderator.setLastName("Moderator");
        users.save(moderator);
        var mail = new nevg.carpmap2.Models.Entity.Contact();
        mail.setAddedDate(java.time.LocalDateTime.now());
        mail.setName("Test");
        mail.setEmail("test@example.org");
        mail.setSubject("Test subject");
        mail.setMessage("Test text");
        contacts.saveAndFlush(mail);
        var mod = user("mod").roles("MODERATOR");
        var admin = user("admin").roles("ADMIN");
        var id = mail.getId();
        var details = "/mail/details/" + id;
        var restore = "/mail/restore/" + id;
        mvc.perform(get("/mail").with(user("member"))).andExpect(status().isForbidden());
        mvc.perform(get("/mail").with(mod)).andExpect(content().string(containsString("Test subject")));
        mvc.perform(delete("/contact/delete/" + id).with(mod).with(csrf())).andExpect(redirectedUrl("/mail"));
        mvc.perform(get("/mail").with(mod)).andExpect(model().attribute("countNewMail", 0L))
                .andExpect(content().string(not(containsString("Test subject"))));
        mvc.perform(get("/mail/deleted").with(mod)).andExpect(content().string(containsString("Изтрито от mod")))
                .andExpect(content().string(not(containsString(restore))));
        mvc.perform(get(details).with(admin)).andExpect(content().string(containsString(restore)));
        mvc.perform(post(restore).with(mod).with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post(restore).with(admin).with(csrf())).andExpect(redirectedUrl("/mail"));
        mvc.perform(get("/mail").with(admin)).andExpect(model().attribute("countNewMail", 1L));
        mvc.perform(get(details).with(mod)).andExpect(content().string(containsString("Прочетено от mod")));
        mvc.perform(get(details).with(admin)).andExpect(content().string(containsString("Прочетено от mod")));
        mvc.perform(get("/mail").with(admin)).andExpect(model().attribute("countNewMail", 0L));
    }
}
