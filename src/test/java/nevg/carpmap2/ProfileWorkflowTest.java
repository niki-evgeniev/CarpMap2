package nevg.carpmap2;

import nevg.carpmap2.Models.Entity.User;
import nevg.carpmap2.Models.Entity.UserRole;
import nevg.carpmap2.Models.Enums.RoleType;
import nevg.carpmap2.Repository.UserRepository;
import nevg.carpmap2.Repository.UserRoleRepository;
import nevg.carpmap2.Service.ProfilePreferences;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:profileworkflow;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop", "carpmap2.database-initialization=false", "carpmap2.scheduling=false"
})
@Transactional
class ProfileWorkflowTest {
    @Autowired WebApplicationContext context;
    @Autowired UserRepository users;
    @Autowired UserRoleRepository roles;
    @Autowired ProfilePreferences preferences;
    @Autowired PasswordEncoder passwords;
    MockMvc mvc;
    long id;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        var account = new User();
        account.setFirstName("Иван");
        account.setLastName("Петров");
        account.setUsername("owner");
        account.setPassword(passwords.encode("old-test"));
        account.setEmail("owner@example.com");
        id = users.saveAndFlush(account).getId();
    }

    @Test
    void editsAndReloadsProfile() throws Exception {
        var owner = user("owner");
        mvc.perform(get("/profile/details").with(owner))
                .andExpect(content().string(containsString("Добави Instagram")));
        mvc.perform(post("/profile/details/" + id).with(owner).with(csrf())
                        .param("id","999").param("firstName","Иван").param("lastName","Петров")
                        .param("email","owner@example.com").param("about","Обичам риболова")
                        .param("facebook","www.facebook.com/ivan").param("instagram","@ivan")
                        .param("phoneNumber","0888000000"))
                .andExpect(status().isOk()).andExpect(model().hasNoErrors());
        mvc.perform(get("/profile/details").with(owner))
                .andExpect(content().string(containsString("Обичам риболова")))
                .andExpect(content().string(containsString("0888000000")))
                .andExpect(content().string(containsString("https://www.facebook.com/ivan")))
                .andExpect(content().string(containsString("https://instagram.com/ivan")));
        mvc.perform(post("/profile/details/" + id).with(owner).with(csrf())
                        .param("firstName","Иван").param("lastName","Петров").param("email","owner@example.com")
                        .param("facebook","https://example.com/ivan"))
                .andExpect(model().attributeHasFieldErrors("profileEditDTO","facebook"));
    }

    @Test
    void settingsBelongToAdminOnly() throws Exception {
        var admin = user("owner").roles("ADMIN");
        mvc.perform(post("/profile/settings/" + id).with(user("owner")).with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post("/profile/settings/" + id).with(user("other").roles("ADMIN")).with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post("/profile/settings/" + id).with(admin).with(csrf()).param("proOffers","true"))
                .andExpect(status().is3xxRedirection());
        preferences.saveAbout(id, "Тест");
        assertTrue(preferences.get(id).proOffers());
        preferences.saveNotifications(id, false, false, true);
        assertEquals("Тест", preferences.get(id).about());
        assertFalse(preferences.get(id).changesMade());
        mvc.perform(get("/profile/details?activeTab=profile-settings").with(admin))
                .andExpect(model().attribute("activeTab","profile-settings"))
                .andExpect(content().string(containsString("предложения")));
    }

    @Test
    void passwordRequiresOwnerAndCorrectCurrentPassword() throws Exception {
        String path = "/profile/details/newPassword/" + id;
        mvc.perform(post(path).with(user("admin").roles("ADMIN")).with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post(path).with(user("owner")).with(csrf()).param("currentPassword","wrong")
                        .param("newPassword","new-test").param("confirmNewPassword","new-test"))
                .andExpect(model().attribute("activeTab","profile-change-password"));
        mvc.perform(post(path).with(user("owner")).with(csrf()).param("currentPassword","old-test")
                        .param("newPassword","new-test").param("confirmNewPassword","new-test"))
                .andExpect(redirectedUrl("/profile/details"));
        assertTrue(passwords.matches("new-test", users.findById(id).orElseThrow().getPassword()));
    }

    @Test
    void adminCanEditOthersAndAssignRoles() throws Exception {
        var admin = user("admin").roles("ADMIN","MODERATOR");
        mvc.perform(post("/profile/details/" + id).with(user("other")).with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post("/profile/details/" + id).with(admin).with(csrf()).param("firstName","Иван")
                        .param("lastName","Иванов").param("email","owner@example.com"))
                .andExpect(model().hasNoErrors()).andExpect(content().string(not(containsString("#profile-change-password"))));
        for (RoleType type : RoleType.values()) {
            var role = new UserRole();
            role.setRoleType(type);
            roles.save(role);
        }
        mvc.perform(get("/admin/details/byId/" + id).with(user("adminOnly").roles("ADMIN")))
                .andExpect(status().isOk()).andExpect(content().string(containsString("#profile-roles")));
        String path = "/admin/change-roles/" + id;
        mvc.perform(post(path).with(user("other")).with(csrf()).param("roleType","ADMIN")).andExpect(status().isForbidden());
        mvc.perform(post(path).with(admin).with(csrf()).param("roleType","MODERATOR"))
                .andExpect(redirectedUrl("/admin/details/byId/" + id));
        assertEquals(2, users.findById(id).orElseThrow().getRoles().size());
    }

    @Test
    void adminResetRequiresPermissionAndAdminPassword() throws Exception {
        var admin = user("admin").roles("ADMIN");
        var moderator = user("mod").roles("MODERATOR");
        User actor = new User();
        actor.setUsername("admin");
        actor.setFirstName("Admin");
        actor.setLastName("Test");
        actor.setEmail("admin@example.com");
        actor.setPassword(passwords.encode("admin-test"));
        users.saveAndFlush(actor);
        String path = "/admin/profiles/" + id + "/password";
        mvc.perform(get("/admin/profiles").with(admin)).andExpect(content().string(containsString(path)));
        mvc.perform(get("/admin/profiles").with(moderator)).andExpect(content().string(not(containsString(path))));
        mvc.perform(get(path).with(admin)).andExpect(status().isOk());
        mvc.perform(get(path).with(moderator)).andExpect(status().isForbidden());
        mvc.perform(post(path).with(admin)).andExpect(status().isForbidden());
        for (var denied : java.util.List.of(moderator, user("member"), user("owner").roles("ADMIN"))) {
            mvc.perform(post(path).with(denied).with(csrf()).param("adminPassword","admin-test")
                    .param("newPassword","new-test").param("confirmation","new-test"))
                    .andExpect(status().isForbidden());
        }
        for (var invalid : java.util.List.of("wrong", "mismatch", "short")) {
            mvc.perform(post(path).with(admin).with(csrf())
                    .param("adminPassword",invalid.equals("wrong") ? "wrong" : "admin-test")
                    .param("newPassword",invalid.equals("short") ? "bad" : "new-test")
                    .param("confirmation",invalid.equals("mismatch") ? "different" : "new-test"))
                    .andExpect(model().attributeExists("problem"));
        }
        assertTrue(passwords.matches("old-test", users.findById(id).orElseThrow().getPassword()));
        mvc.perform(post(path).with(admin).with(csrf()).param("adminPassword","admin-test")
                .param("newPassword","new-test").param("confirmation","new-test"))
                .andExpect(redirectedUrl("/admin/profiles")).andExpect(flash().attributeExists("passwordNotice"));
        assertTrue(passwords.matches("new-test", users.findById(id).orElseThrow().getPassword()));
        assertTrue(passwords.matches("admin-test", actor.getPassword()));
    }

}
