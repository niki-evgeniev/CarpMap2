package nevg.carpmap2;

import nevg.carpmap2.Service.BannedUserService;
import nevg.carpmap2.Service.IpAddressService;
import nevg.carpmap2.Service.PollService;
import nevg.carpmap2.Service.BlogService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:polltest;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop", "carpmap2.database-initialization=false", "carpmap2.scheduling=false"
})
@Transactional
class PollIntegrationTest {
    private static final String ADMIN = "/admin/settings/poll";
    @Autowired PollService polls;
    @Autowired WebApplicationContext context;
    @MockitoBean IpAddressService ip;
    @MockitoBean BlogService blog;
    @MockitoBean BannedUserService banned;
    MockMvc mvc;

    @BeforeEach
    void setup() {
        when(ip.getIp()).thenReturn("127.0.0.1");
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void publishVoteStopAndRestore() throws Exception {
        var admin = user("admin").roles("ADMIN");
        mvc.perform(get(ADMIN).with(admin)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Анкета")));
        mvc.perform(post(ADMIN).with(admin).with(csrf()).param("question", "Харесва ли ви?")
                .param("answers", "Да\nНе").param("maxChoices", "1")).andExpect(redirectedUrl(ADMIN));
        long id = polls.list(false, null).getFirst().id();
        mvc.perform(get("/")).andExpect(content().string(not(containsString("home-poll"))))
                .andExpect(cookie().doesNotExist("cm_poll_guest"));
        mvc.perform(post(ADMIN + "/status").with(admin).with(csrf()).param("id", "" + id)
                .param("enabled", "true")).andExpect(redirectedUrl(ADMIN));
        var guest = mvc.perform(get("/")).andExpect(content().string(containsString("type=\"radio\"")))
                .andExpect(content().string(containsString("Харесва ли ви?")))
                .andReturn().getResponse().getCookie("cm_poll_guest");
        assertNotNull(guest);
        mvc.perform(post("/poll/vote").cookie(guest).with(csrf()).param("id", "" + id)
                .param("choices", "1")).andExpect(redirectedUrl("/#home-poll"));
        mvc.perform(get("/").cookie(guest)).andExpect(content().string(containsString("100%")))
                .andExpect(content().string(not(containsString("/js/poll.js"))));
        mvc.perform(get(ADMIN).with(admin))
                .andExpect(content().string(stringContainsInOrder("Нова анкета", "Резултати от анкетите",
                        "Активна", "Участници: 1", "Харесва ли ви?", "1 (100%)", "0 (0%)")));
        mvc.perform(post(ADMIN + "/status").with(admin).with(csrf()).param("id", "" + id)
                .param("enabled", "false")).andExpect(redirectedUrl(ADMIN));
        mvc.perform(get("/")).andExpect(content().string(not(containsString("home-poll"))));
        mvc.perform(get(ADMIN).with(admin))
                .andExpect(content().string(stringContainsInOrder("Резултати от анкетите", "Спряна", "1 (100%)")));
        assertFalse(polls.vote(id, "other", List.of(1)));
        polls.setEnabled(id, true);
        assertEquals(1, polls.list(true, null).getFirst().total());
    }

    @Test
    void onlyAdminCanPublish() throws Exception {
        mvc.perform(get(ADMIN).with(user("mod").roles("MODERATOR"))).andExpect(status().isForbidden());
        mvc.perform(post(ADMIN + "/status").with(user("other")).with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post(ADMIN).with(user("admin").roles("ADMIN"))).andExpect(status().isForbidden());
    }

    @Test
    void multipleSelectionsCountAsOneParticipant() throws Exception {
        long old = polls.create("First", "A\nB", 1);
        polls.setEnabled(old, true);
        long id = polls.create("Next", "A\nB\nC\nD\nE\nF\nG\nH", 3);
        polls.setEnabled(id, true);
        assertEquals(1, polls.list(true, null).size());
        assertFalse(polls.vote(old, "guest", List.of(1)));
        assertFalse(polls.vote(id, "guest", List.of(1, 1)));
        assertFalse(polls.vote(id, "guest", List.of(1, 9)));
        assertFalse(polls.vote(id, "guest", List.of(1, 2, 3, 4)));
        mvc.perform(get("/").with(user("member"))).andExpect(content().string(containsString("data-limit=\"3\"")));
        mvc.perform(post("/poll/vote").with(user("member")).with(csrf()).param("id", "" + id)
                .param("choices", "1", "3", "8")).andExpect(redirectedUrl("/#home-poll"));
        assertFalse(polls.vote(id, "user:member", List.of(2)));
        var poll = polls.list(true, "user:member").getFirst();
        assertEquals(1, poll.total());
        assertEquals(3, poll.options().stream().filter(PollService.Option::selected).count());
        assertThrows(IllegalArgumentException.class, () -> polls.create("Bad", "A\na", 1));
    }
}
