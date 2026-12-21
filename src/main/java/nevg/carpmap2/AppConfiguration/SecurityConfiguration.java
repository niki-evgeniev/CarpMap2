package nevg.carpmap2.AppConfiguration;

import nevg.carpmap2.Models.Enums.RoleType;
import nevg.carpmap2.Repository.UserRepository;
import nevg.carpmap2.Service.Impl.CarpUserService;
import nevg.carpmap2.Utility.IpExtractor;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.security.autoconfigure.web.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;


@Configuration
@EnableMethodSecurity
public class SecurityConfiguration {

    private final String rememberMeKey;
    private final IpExtractor ipExtractor;

    public SecurityConfiguration(@Value("${carpmap2.remember.me.key}")
                                 String rememberMeKey, IpExtractor ipExtractor) {
        this.rememberMeKey = rememberMeKey;
        this.ipExtractor = ipExtractor;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity httpSecurity) throws Exception {

//        httpSecurity.authorizeHttpRequests(
//                authorizeRequest -> authorizeRequest
//                        .requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
//                        .requestMatchers("/js/**", "/lib/**", "/css/**", "/images/**").permitAll()
//                        .requestMatchers("/home", "/about", "/blog", "/contact",
//                                "/fishing/noshten-ribolov-2026","/fishing/zabrana-za-ribolov-2026",
//                                "/fish-list-type/fishing-type", "/fish-list-type/**",
//                                "/announced", "/donate", "/cookie-policy", "/privacy-policy"
//                                ,"/site-map","/terms-and-conditions","/subscribe/send",
//                                "/gallery", "/search", "/info").permitAll()
//                        .requestMatchers("/reservoirs/reservoirsByType/reservoirs",
//                                "/reservoirs/reservoirsByType/private_reservoir",
//                                "/reservoirs/reservoirsByType/free_reservoir",
//                                "/reservoirs/reservoirsByType/countVisitors",
//                                "/reservoirs/{type}",
//                                "/reservoirs/reservoirsByType/{type}",
//                                "/searchFishName", "/searchReservoir").permitAll()
//                        .requestMatchers("/robots.txt", "/sitemap.xml",
//                                "/videoApp/**", "/imagesApp/**").permitAll()
//                        .requestMatchers("/", "/error", "/error/**",
//                                "/users/login", "/users/login-error").permitAll()
//                        .requestMatchers("/fish/add/adding-fish")
//                        .hasAnyRole(RoleType.MODERATOR.name())
//                        .requestMatchers("/reservoirs/add/reservoirAdd",
//                                "/reservoirs/reservoirsEdit/{id}",
//                                "/reservoirs/delete/{id}",
//                                "/fish-list-type/delete/{urlName}",
//                                "/fish-list-type/add/adding-fish")
//                        .hasAnyRole(RoleType.MODERATOR.name())
//                        .requestMatchers("/profile/profiles")
//                        .hasAnyRole(RoleType.ADMIN.name())
//                        .requestMatchers("/reservoirs/gallery/{id}","/reservoirs/gallery/upload-pictures/{id}",
//                                "/reservoirs/gallery/delete/{id}", "/sendMail")
//                        .hasAnyRole(RoleType.ADMIN.name())
//                        .requestMatchers("/admin/ip/all", "/admin/ip/findByUser", "/admin/ip/lastDay",
//                                "/admin/ip/thirtyDaysAgo", "/admin/ip/newForToday", "/admin/profiles",
//                                "/admin/details/byId/{id}")
//                        .hasAnyRole(RoleType.MODERATOR.name())
//                        .anyRequest().authenticated()
        httpSecurity.authorizeHttpRequests(authorizeRequest -> authorizeRequest

                // Static resources
                .requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
                .requestMatchers(
                        "/js/**",
                        "/lib/**",
                        "/css/**",
                        "/images/**"
                ).permitAll()

                // Public pages
                .requestMatchers(
                        "/home",
                        "/about",
                        "/blog",
                        "/contact",
                        "/announced",
                        "/donate",
                        "/gallery",
                        "/search",
                        "/info"
                ).permitAll()

                // Legal pages
                .requestMatchers(
                        "/cookie-policy",
                        "/privacy-policy",
                        "/site-map",
                        "/terms-and-conditions"
                ).permitAll()

                // Fishing pages
                .requestMatchers(
                        "/fishing/noshten-ribolov-2026",
                        "/fishing/zabrana-za-ribolov-2026"
                ).permitAll()

                // Fish public pages
                .requestMatchers(
                        "/fish-list-type/fishing-type",
                        "/fish-list-type/**"
                ).permitAll()

                // Reservoir public pages
                .requestMatchers(
                        "/reservoirs/reservoirsByType/reservoirs",
                        "/reservoirs/reservoirsByType/private_reservoir",
                        "/reservoirs/reservoirsByType/free_reservoir",
                        "/reservoirs/reservoirsByType/countVisitors",
                        "/reservoirs/{type}",
                        "/reservoirs/reservoirsByType/{type}"
                ).permitAll()

                // Search endpoints
                .requestMatchers(
                        "/searchFishName",
                        "/searchReservoir"
                ).permitAll()

                // SEO and public files
                .requestMatchers(
                        "/robots.txt",
                        "/llms.txt",
                        "/sitemap.xml",
                        "/videoApp/**",
                        "/imagesApp/**"
                ).permitAll()

                // Home, error and login
                .requestMatchers(
                        "/",
                        "/error",
                        "/error/**",
                        "/users/login",
                        "/users/login-error"
                ).permitAll()

                // Subscribe
                .requestMatchers(
                        "/subscribe/send"
                ).permitAll()

                // Moderator - fish
                .requestMatchers(
                        "/fish/add/adding-fish"
                ).hasAnyRole(RoleType.MODERATOR.name())

                // Moderator - reservoirs and fish list
                .requestMatchers(
                        "/reservoirs/add/reservoirAdd",
                        "/reservoirs/reservoirsEdit/{id}",
                        "/reservoirs/delete/{id}",
                        "/fish-list-type/delete/{urlName}",
                        "/fish-list-type/add/adding-fish"
                ).hasAnyRole(RoleType.MODERATOR.name())

                // Admin - profiles
                .requestMatchers(
                        "/admin/settings/seo",
                        "/admin/settings/seo/**",
                        "/profile/profiles"
                ).hasAnyRole(RoleType.ADMIN.name())

                // Admin - gallery and mail
                .requestMatchers(
                        "/reservoirs/gallery/{id}",
                        "/reservoirs/gallery/upload-pictures/{id}",
                        "/reservoirs/gallery/delete/{id}",
                        "/sendMail"
                ).hasAnyRole(RoleType.ADMIN.name())

                // Moderator - admin panel
                .requestMatchers(
                        "/admin/ip/all",
                        "/admin/ip/findByUser",
                        "/admin/ip/lastDay",
                        "/admin/ip/thirtyDaysAgo",
                        "/admin/ip/newForToday",
                        "/admin/profiles",
                        "/admin/settings/message",
                        "/admin/settings/links",
                        "/admin/details/byId/{id}"
                ).hasAnyRole(RoleType.MODERATOR.name())

                // Everything else
                .anyRequest().authenticated()
        ).headers(h -> h.cacheControl(HeadersConfigurer.CacheControlConfig::disable)
        ).exceptionHandling(
                exceptionHandling -> exceptionHandling
                        .authenticationEntryPoint((request, response, authException) -> {
                            String ip = ipExtractor.extractIp(request);
                            if (request.getRequestURI().startsWith("/error")) {
                                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                            } else {
                                System.out.println("Redirecting to login due to unauthorized access: " +
                                        request.getRequestURI() + " " + request.getRemoteAddr() + " or " + ip);
                                response.sendRedirect("/users/login");
                            }
                        })
        ).formLogin(
                formLogin -> {
                    formLogin
                            .loginPage("/users/login")
                            .usernameParameter("username")
                            .passwordParameter("password")
                            .defaultSuccessUrl("/", true)
                            .failureForwardUrl("/users/login-error");
                }
        ).logout(
                logout -> {
                    logout.logoutUrl("/users/logout")
                            .logoutSuccessUrl("/")
                            .invalidateHttpSession(true);

                }
        ).rememberMe(
                rememberMe -> {
                    rememberMe
                            .key(rememberMeKey)
                            .rememberMeParameter("remember-me")
                            .rememberMeCookieName("carpmap2-remember-me");
                }

        ).portMapper(
                httpSecurityHTTPS -> {
                    httpSecurityHTTPS
                            .http(80).mapsTo(443)
                            .http(8080).mapsTo(443);
                }
//        ).csrf(
//                csrf ->
//                        csrf.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
        );

        return httpSecurity.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    }

    @Bean
    public UserDetailsService userDetailsService(UserRepository userRepository) {
        return new CarpUserService(userRepository);
    }
}
