package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Models.DTO.Users.ErrorRegister;
import nevg.carpmap2.Models.DTO.Users.RegisterDTO;
import nevg.carpmap2.Models.Entity.Country;
import nevg.carpmap2.Models.Entity.User;
import nevg.carpmap2.Models.Entity.UserRole;
import nevg.carpmap2.Models.Enums.RoleType;
import nevg.carpmap2.Repository.CountryRepository;
import nevg.carpmap2.Repository.UserRepository;
import nevg.carpmap2.Repository.UserRoleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static nevg.carpmap2.Cammon.UsersMessages.EMAIL_EXIST;
import static nevg.carpmap2.Cammon.UsersMessages.PASSWORD_NOT_MATCH;
import static nevg.carpmap2.Cammon.UsersMessages.USERNAME_EXIST;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsersServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserRoleRepository userRoleRepository;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private CountryRepository countryRepository;

    @InjectMocks
    private UsersServiceImpl usersService;

    private UserRole adminRole;
    private UserRole moderatorRole;
    private UserRole userRole;

    @BeforeEach
    void setUp() {
        adminRole = createRole(RoleType.ADMIN);
        moderatorRole = createRole(RoleType.MODERATOR);
        userRole = createRole(RoleType.USER);
    }

    @Test
    void addAdminIfNotExist_ShouldCreateAdminUser_WhenNoUsersExist() {
        Country country = new Country();
        country.setCountry("Bulgaria");
        when(userRepository.count()).thenReturn(0L);
        when(countryRepository.findById(1L)).thenReturn(Optional.of(country));
        when(userRoleRepository.findAll()).thenReturn(List.of(adminRole, moderatorRole, userRole));

        usersService.addAdminIfNotExist();

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();

        assertEquals("Nikolay", savedUser.getFirstName());
        assertEquals("Ivanov", savedUser.getLastName());
        assertEquals("admin", savedUser.getUsername());
        assertEquals("admin@admin", savedUser.getEmail());
        assertEquals("Bulgaria", savedUser.getCountry());
        assertEquals("Carpoholics", savedUser.getTeam());
        assertEquals(List.of(adminRole, moderatorRole, userRole), savedUser.getRoles());
        assertNotNull(savedUser.getCreateOn());
    }

    @Test
    void addAdminIfNotExist_ShouldNotCreateAdminUser_WhenUsersExist() {
        when(userRepository.count()).thenReturn(1L);

        usersService.addAdminIfNotExist();

        verify(countryRepository, never()).findById(any());
        verify(userRoleRepository, never()).findAll();
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void registerNewUser_ShouldSaveUserWithEncodedPasswordAndUserRole_WhenDataIsValid() {
        RegisterDTO registerDTO = createRegisterDTO();
        User mappedUser = new User();
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.empty());
        when(userRepository.findByUsername("johnny")).thenReturn(Optional.empty());
        when(modelMapper.map(registerDTO, User.class)).thenReturn(mappedUser);
        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");
        when(userRoleRepository.findAll()).thenReturn(List.of(adminRole, moderatorRole, userRole));

        List<ErrorRegister> result = usersService.registerNewUser(registerDTO);

        assertTrue(result.isEmpty());
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();

        assertEquals("John", savedUser.getFirstName());
        assertEquals("Doe", savedUser.getLastName());
        assertEquals("encoded-password", savedUser.getPassword());
        assertEquals(LocalDate.now(), savedUser.getCreateOn());
        assertEquals(List.of(userRole), savedUser.getRoles());
    }

    @Test
    void registerNewUser_ShouldReturnPasswordMismatchError_WhenPasswordsDoNotMatch() {
        RegisterDTO registerDTO = createRegisterDTO();
        registerDTO.setConfirmPassword("different");

        List<ErrorRegister> result = usersService.registerNewUser(registerDTO);

        assertEquals(1, result.size());
        assertEquals(PASSWORD_NOT_MATCH, result.get(0).getError());
        verify(userRepository, never()).findByEmail(any());
        verify(userRepository, never()).findByUsername(any());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void registerNewUser_ShouldReturnEmailExistsError_WhenEmailAlreadyExists() {
        RegisterDTO registerDTO = createRegisterDTO();
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(new User()));

        List<ErrorRegister> result = usersService.registerNewUser(registerDTO);

        assertEquals(1, result.size());
        assertEquals(EMAIL_EXIST, result.get(0).getError());
        verify(userRepository).findByEmail("john@example.com");
        verify(userRepository, never()).findByUsername(any());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void registerNewUser_ShouldReturnUsernameExistsError_WhenUsernameAlreadyExists() {
        RegisterDTO registerDTO = createRegisterDTO();
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.empty());
        when(userRepository.findByUsername("johnny")).thenReturn(Optional.of(new User()));

        List<ErrorRegister> result = usersService.registerNewUser(registerDTO);

        assertEquals(1, result.size());
        assertEquals(USERNAME_EXIST, result.get(0).getError());
        verify(userRepository).findByEmail("john@example.com");
        verify(userRepository).findByUsername("johnny");
        verify(userRepository, never()).save(any(User.class));
    }

    private static RegisterDTO createRegisterDTO() {
        RegisterDTO registerDTO = new RegisterDTO();
        registerDTO.setFirstName("john");
        registerDTO.setLastName("doe");
        registerDTO.setEmail("john@example.com");
        registerDTO.setUsername("johnny");
        registerDTO.setPassword("password123");
        registerDTO.setConfirmPassword("password123");
        return registerDTO;
    }

    private static UserRole createRole(RoleType roleType) {
        UserRole role = new UserRole();
        role.setRoleType(roleType);
        return role;
    }
}
