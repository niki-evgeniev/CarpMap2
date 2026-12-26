package nevg.carpmap2.AppConfiguration;

import nevg.carpmap2.Repository.UserRepository;
import nevg.carpmap2.Service.Impl.CarpUserService;
import nevg.carpmap2.Utility.IpExtractor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.autoconfigure.DispatcherServletPath;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringJUnitWebConfig
@ContextConfiguration(classes = {
        SecurityConfiguration.class,
        SecurityConfigurationTest.TestConfig.class
})
@TestPropertySource(properties = "carpmap2.remember.me.key=test-key")
class SecurityConfigurationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private IpExtractor ipExtractor;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        when(ipExtractor.extractIp(any())).thenReturn("127.0.0.1");
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    void publicPages_ShouldBeAccessibleWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/home"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/blog"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/contact"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/fishing/noshten-ribolov-2026"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/reservoirs/reservoirsByType/reservoirs"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/fish-list-type/fishing-type"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/searchReservoir"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/users/login"))
                .andExpect(status().isOk());
    }

    @Test
    void protectedPage_ShouldRedirectAnonymousUserToLogin() throws Exception {
        mockMvc.perform(get("/profile/details"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/users/login"));
    }

    @Test
    void errorPage_ShouldReturnNotFoundForAnonymousUser() throws Exception {
        mockMvc.perform(get("/error/private"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "USER")
    void authenticatedUser_ShouldAccessAnyAuthenticatedEndpoint() throws Exception {
        mockMvc.perform(get("/profile/details"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "USER")
    void moderatorEndpoint_ShouldRejectRegularUser() throws Exception {
        mockMvc.perform(get("/admin/profiles"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "MODERATOR")
    void moderatorEndpoint_ShouldAllowModerator() throws Exception {
        mockMvc.perform(get("/admin/profiles"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/fish/add/adding-fish"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "MODERATOR")
    void moderatorCanReadServerInfo() throws Exception {
        mockMvc.perform(get("/admin/server-info")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "USER")
    void memberCannotReadServerInfo() throws Exception {
        mockMvc.perform(get("/admin/server-info")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "MODERATOR")
    void adminEndpoint_ShouldRejectModerator() throws Exception {
        mockMvc.perform(get("/profile/profiles"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminEndpoint_ShouldAllowAdmin() throws Exception {
        mockMvc.perform(get("/profile/profiles"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/reservoirs/gallery/1"))
                .andExpect(status().isOk());
    }

    @Test
    void logout_ShouldRedirectToHome_WhenCsrfIsPresent() throws Exception {
        mockMvc.perform(post("/users/logout").with(csrf()))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void passwordEncoder_ShouldUsePbkdf2AndVerifyEncodedPassword() {
        String encodedPassword = passwordEncoder.encode("secret");

        assertTrue(passwordEncoder.matches("secret", encodedPassword));
    }

    @Test
    void userDetailsService_ShouldUseCarpUserService() {
        assertInstanceOf(CarpUserService.class, userDetailsService);
    }

    @Configuration
    @EnableWebMvc
    @EnableWebSecurity
    static class TestConfig {

        @Bean
        UserRepository userRepository() {
            return mock(UserRepository.class);
        }

        @Bean
        IpExtractor ipExtractor() {
            return mock(IpExtractor.class);
        }

        @Bean
        TestController testController() {
            return new TestController();
        }

        @Bean
        DispatcherServletPath dispatcherServletPath() {
            return () -> "";
        }
    }

    @RestController
    static class TestController {

        @GetMapping({
                "/",
                "/home",
                "/blog",
                "/contact",
                "/fishing/noshten-ribolov-2026",
                "/reservoirs/reservoirsByType/reservoirs",
                "/fish-list-type/fishing-type",
                "/searchReservoir",
                "/users/login",
                "/profile/details",
                "/admin/profiles",
                "/admin/server-info",
                "/fish/add/adding-fish",
                "/profile/profiles",
                "/reservoirs/gallery/1"
        })
        String get() {
            return "ok";
        }
    }
}
