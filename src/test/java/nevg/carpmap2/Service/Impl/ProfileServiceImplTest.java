package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Models.DTO.Profile.ProfileAllDTO;
import nevg.carpmap2.Models.DTO.Profile.ProfileChangeRoleDTO;
import nevg.carpmap2.Models.DTO.Profile.ProfileEditDTO;
import nevg.carpmap2.Models.DTO.Profile.ProfileInfoDTO;
import nevg.carpmap2.Models.DTO.Profile.ProfileNewPasswordDTO;
import nevg.carpmap2.Models.DTO.Users.ErrorRegister;
import nevg.carpmap2.Models.Entity.User;
import nevg.carpmap2.Models.Entity.UserRole;
import nevg.carpmap2.Models.Enums.RoleType;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static nevg.carpmap2.Cammon.ErrorMessages.NEW_PASSWORD_NOT_MATCH;
import static nevg.carpmap2.Cammon.ErrorMessages.OLD_PASSWORD_NOT_MATCH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProfileServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserRoleRepository userRoleRepository;

    @Mock
    private UserDetails userDetails;

    @Mock(answer = org.mockito.Answers.RETURNS_DEEP_STUBS)
    private nevg.carpmap2.Service.ProfilePreferences preferences;

    @InjectMocks
    private ProfileServiceImpl profileService;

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
    void findAllUsers_ShouldMapProfilesAndSetRoleByRoleCount() {
        User admin = createUser(1L, "admin", List.of(adminRole, moderatorRole, userRole));
        User moderator = createUser(2L, "moderator", List.of(moderatorRole, userRole));
        User regularUser = createUser(3L, "user", List.of(userRole));

        when(userDetails.getUsername()).thenReturn("logged");
        when(userRepository.findAllByUsernameIsNot(Pageable.unpaged(), "logged"))
                .thenReturn(new PageImpl<>(List.of(admin, moderator, regularUser)));
        when(modelMapper.map(any(User.class), eq(ProfileAllDTO.class))).thenAnswer(invocation -> {
            User source = invocation.getArgument(0);
            ProfileAllDTO dto = new ProfileAllDTO();
            dto.setUsername(source.getUsername());
            return dto;
        });

        Page<ProfileAllDTO> result = profileService.findAllUsers(Pageable.unpaged(), userDetails);

        assertEquals(List.of("ADMIN", "MODERATOR", "USER"), result.getContent()
                .stream()
                .map(ProfileAllDTO::getRole)
                .toList());
        verify(userRepository).findAllByUsernameIsNot(Pageable.unpaged(), "logged");
    }

    @Test
    void findProfile_ShouldMapProfileAndSetAdminRole_WhenUserExists() {
        User user = createUser(1L, "admin", List.of(adminRole, moderatorRole, userRole));
        ProfileInfoDTO mappedProfile = new ProfileInfoDTO();

        when(userDetails.getUsername()).thenReturn("admin");
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));
        when(modelMapper.map(user, ProfileInfoDTO.class)).thenReturn(mappedProfile);

        ProfileInfoDTO result = profileService.findProfile(userDetails);

        assertSame(mappedProfile, result);
        assertEquals(RoleType.ADMIN, result.getRoleType());
    }

    @Test
    void findProfile_ShouldThrowUsernameNotFoundException_WhenUserDoesNotExist() {
        when(userDetails.getUsername()).thenReturn("missing");
        when(userRepository.findByUsername("missing")).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class,
                () -> profileService.findProfile(userDetails));

        assertEquals("User not found: missing", exception.getMessage());
        verify(modelMapper, never()).map(any(), eq(ProfileInfoDTO.class));
    }

    @Test
    void findProfileById_ShouldSetModeratorRole_WhenUserHasTwoRoles() {
        User user = createUser(1L, "moderator", List.of(moderatorRole, userRole));
        ProfileInfoDTO mappedProfile = new ProfileInfoDTO();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(modelMapper.map(user, ProfileInfoDTO.class)).thenReturn(mappedProfile);

        ProfileInfoDTO result = profileService.findProfileById(1L);

        assertSame(mappedProfile, result);
        assertEquals(RoleType.MODERATOR, result.getRoleType());
    }

    @Test
    void mapInfoDtoToEditDTO_ShouldCopyPhoneToPhoneNumber() {
        ProfileInfoDTO profileInfoDTO = new ProfileInfoDTO();
        profileInfoDTO.setPhone("0888123456");
        ProfileEditDTO profileEditDTO = new ProfileEditDTO();

        when(modelMapper.map(profileInfoDTO, ProfileEditDTO.class)).thenReturn(profileEditDTO);

        ProfileEditDTO result = profileService.mapInfoDtoToEditDTO(profileInfoDTO);

        assertSame(profileEditDTO, result);
        assertEquals("0888123456", result.getPhoneNumber());
    }

    @Test
    void editUser_ShouldPreserveUsernamePasswordCreateOnAndRoles_WhenUserExists() {
        User existingUser = createUser(1L, "original", List.of(userRole));
        existingUser.setPassword("encoded-old");
        existingUser.setCreateOn(LocalDate.of(2024, 1, 1));
        existingUser.setPhoneNumber("old");
        ProfileEditDTO profileEditDTO = new ProfileEditDTO();
        profileEditDTO.setId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        profileEditDTO.setPhoneNumber("new");

        profileService.editUser(profileEditDTO);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();

        assertEquals("new", savedUser.getPhoneNumber());
        assertEquals("original", savedUser.getUsername());
        assertEquals("encoded-old", savedUser.getPassword());
        assertEquals(LocalDate.of(2024, 1, 1), savedUser.getCreateOn());
        assertEquals(List.of(userRole), savedUser.getRoles());
        assertNotNull(savedUser.getModified());
    }

    @Test
    void editUser_ShouldNotSave_WhenUserDoesNotExist() {
        ProfileEditDTO profileEditDTO = new ProfileEditDTO();
        profileEditDTO.setId(99L);
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        profileService.editUser(profileEditDTO);

        verify(modelMapper, never()).map(any(ProfileEditDTO.class), eq(User.class));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void changePassword_ShouldEncodeAndSaveNewPassword_WhenCurrentPasswordMatches() {
        User user = createUser(1L, "user", List.of(userRole));
        user.setPassword("old-encoded");
        ProfileNewPasswordDTO passwordDTO = createPasswordDTO("old-password", "new-password", "new-password");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("old-password", "old-encoded")).thenReturn(true);
        when(passwordEncoder.encode("new-password")).thenReturn("new-encoded");

        List<ErrorRegister> result = profileService.changePassword(passwordDTO);

        assertTrue(result.isEmpty());
        assertEquals("new-encoded", user.getPassword());
        verify(userRepository).save(user);
    }

    @Test
    void changePassword_ShouldReturnError_WhenNewPasswordsDoNotMatch() {
        User user = createUser(1L, "user", List.of(userRole));
        user.setPassword("old-encoded");
        ProfileNewPasswordDTO passwordDTO = createPasswordDTO("old-password", "new-password", "different");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("old-password", "old-encoded")).thenReturn(true);

        List<ErrorRegister> result = profileService.changePassword(passwordDTO);

        assertEquals(1, result.size());
        assertEquals(NEW_PASSWORD_NOT_MATCH, result.get(0).getError());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void changePassword_ShouldReturnError_WhenCurrentPasswordDoesNotMatch() {
        User user = createUser(1L, "user", List.of(userRole));
        user.setPassword("old-encoded");
        ProfileNewPasswordDTO passwordDTO = createPasswordDTO("wrong-password", "new-password", "new-password");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "old-encoded")).thenReturn(false);

        List<ErrorRegister> result = profileService.changePassword(passwordDTO);

        assertEquals(1, result.size());
        assertEquals(OLD_PASSWORD_NOT_MATCH, result.get(0).getError());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void changePassword_ShouldReturnNoErrorsAndNotSave_WhenUserDoesNotExist() {
        ProfileNewPasswordDTO passwordDTO = createPasswordDTO("old-password", "new-password", "new-password");
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        List<ErrorRegister> result = profileService.changePassword(passwordDTO);

        assertTrue(result.isEmpty());
        verify(passwordEncoder, never()).matches(any(), any());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void changeRoles_ShouldSetModeratorRoles_WhenRequestedRoleIsModerator() {
        User user = createUser(1L, "user", List.of(userRole));
        ProfileChangeRoleDTO roleDTO = createChangeRoleDTO(RoleType.MODERATOR);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRoleRepository.findAll()).thenReturn(List.of(userRole, adminRole, moderatorRole));

        profileService.changeRoles(roleDTO);

        assertEquals(List.of(moderatorRole, userRole), user.getRoles());
        verify(userRepository).save(user);
    }

    @Test
    void changeRoles_ShouldSetAdminRoles_WhenRequestedRoleIsAdmin() {
        User user = createUser(1L, "user", List.of(userRole));
        ProfileChangeRoleDTO roleDTO = createChangeRoleDTO(RoleType.ADMIN);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRoleRepository.findAll()).thenReturn(List.of(userRole, adminRole, moderatorRole));

        profileService.changeRoles(roleDTO);

        assertEquals(List.of(adminRole, moderatorRole, userRole), user.getRoles());
        verify(userRepository).save(user);
    }

    @Test
    void changeRoles_ShouldSetUserRole_WhenRequestedRoleIsUser() {
        User user = createUser(1L, "user", List.of(adminRole, moderatorRole, userRole));
        ProfileChangeRoleDTO roleDTO = createChangeRoleDTO(RoleType.USER);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRoleRepository.findAll()).thenReturn(List.of(userRole, adminRole, moderatorRole));

        profileService.changeRoles(roleDTO);

        assertEquals(List.of(userRole), user.getRoles());
        verify(userRepository).save(user);
    }

    @Test
    void changeRoles_ShouldNotSave_WhenUserDoesNotExist() {
        ProfileChangeRoleDTO roleDTO = createChangeRoleDTO(RoleType.ADMIN);
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        profileService.changeRoles(roleDTO);

        verify(userRoleRepository, never()).findAll();
        verify(userRepository, never()).save(any(User.class));
    }

    private ProfileNewPasswordDTO createPasswordDTO(String currentPassword, String newPassword, String confirmNewPassword) {
        ProfileNewPasswordDTO passwordDTO = new ProfileNewPasswordDTO();
        passwordDTO.setId(1L);
        passwordDTO.setCurrentPassword(currentPassword);
        passwordDTO.setNewPassword(newPassword);
        passwordDTO.setConfirmNewPassword(confirmNewPassword);
        return passwordDTO;
    }

    private static ProfileChangeRoleDTO createChangeRoleDTO(RoleType roleType) {
        ProfileChangeRoleDTO roleDTO = new ProfileChangeRoleDTO();
        roleDTO.setId(1L);
        roleDTO.setRoleType(roleType);
        return roleDTO;
    }

    private static User createUser(Long id, String username, List<UserRole> roles) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setRoles(roles);
        return user;
    }

    private static UserRole createRole(RoleType roleType) {
        UserRole role = new UserRole();
        role.setRoleType(roleType);
        return role;
    }
}
