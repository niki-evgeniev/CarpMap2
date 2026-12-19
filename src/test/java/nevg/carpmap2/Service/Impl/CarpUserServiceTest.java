package nevg.carpmap2.Service.Impl;


import nevg.carpmap2.Models.Entity.User;
import nevg.carpmap2.Models.Entity.UserRole;
import nevg.carpmap2.Models.Enums.RoleType;
import nevg.carpmap2.Repository.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CarpUserServiceTest {

    private CarpUserService carpUserService;

    @Mock
    private UserRepository mockUserRepository;

    @BeforeEach
    void setUp() {
        carpUserService = new CarpUserService(mockUserRepository);
    }

    @Test
    void userNotFound() {
        when(mockUserRepository.findByUsername("carpmap")).thenReturn(Optional.empty());

        UsernameNotFoundException exception = Assertions.assertThrows(UsernameNotFoundException.class,
                () -> carpUserService.loadUserByUsername("carpmap"));

        Assertions.assertEquals("User carpmap not found", exception.getMessage());
        verify(mockUserRepository).findByUsername("carpmap");
        verify(mockUserRepository, never()).findByEmail(anyString());
    }

    @Test
    void userFound() {
        User user = createUser();
        when(mockUserRepository.findByUsername(user.getUsername()))
                .thenReturn(Optional.of(user));

        UserDetails userDetails = carpUserService.loadUserByUsername(user.getUsername());

        Assertions.assertNotNull(userDetails);
        Assertions.assertEquals(user.getUsername(), userDetails.getUsername() ,
                "Username name error");

        Assertions.assertEquals(user.getPassword(), userDetails.getPassword(),
                "Wrong password");

        Assertions.assertEquals(3, userDetails.getAuthorities().size(),
                "Error Authorities");
    }

    @Test
    void userFound_ShouldMapRolesToSpringAuthorities() {
        User user = createUser();
        when(mockUserRepository.findByUsername(user.getUsername()))
                .thenReturn(Optional.of(user));

        UserDetails userDetails = carpUserService.loadUserByUsername(user.getUsername());

        Set<String> authorities = userDetails.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        Assertions.assertEquals(Set.of("ROLE_ADMIN", "ROLE_MODERATOR", "ROLE_USER"), authorities);
        verify(mockUserRepository).findByUsername(user.getUsername());
    }

    @Test
    void userFound_ShouldReturnEmptyAuthorities_WhenUserHasNoRoles() {
        User user = createUser();
        user.setRoles(List.of());
        when(mockUserRepository.findByUsername(user.getUsername()))
                .thenReturn(Optional.of(user));

        UserDetails userDetails = carpUserService.loadUserByUsername(user.getUsername());

        Assertions.assertTrue(userDetails.getAuthorities().isEmpty());
        verify(mockUserRepository).findByUsername(user.getUsername());
    }

    private static User createUser() {
        UserRole adminRole = new UserRole();
        adminRole.setRoleType(RoleType.ADMIN);
        UserRole moderatorRole = new UserRole();
        moderatorRole.setRoleType(RoleType.MODERATOR);
        UserRole userRole = new UserRole();
        userRole.setRoleType(RoleType.USER);

        User user = new User();
        user.setFirstName("carp");
        user.setLastName("map");
        user.setEmail("carpmap@online");
        user.setUsername("carpmap");
        user.setFacebook("Facebook");
        user.setPassword("test");
        user.setTwitter("Twitter");
        user.setLinkedIn("LinkedIn");
        user.setInstagram("Instagram");
        user.setJob("Job");
        user.setModified(LocalDateTime.now());
        user.setCreateOn(LocalDate.from(LocalDateTime.of(2024, 2, 12, 15, 32)));
        user.setPhoneNumber("0254");
        user.setTeam("CarpMapTeam");
        user.setCity("GO");
        user.setCountry("BG");
        user.setRoles(List.of(adminRole,userRole,moderatorRole));
        return user;
    }
}
