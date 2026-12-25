package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Models.DTO.Profile.*;
import nevg.carpmap2.Models.DTO.Users.ErrorRegister;
import nevg.carpmap2.Models.Entity.User;
import nevg.carpmap2.Models.Entity.UserRole;
import nevg.carpmap2.Models.Enums.RoleType;
import nevg.carpmap2.Repository.UserRepository;
import nevg.carpmap2.Repository.UserRoleRepository;
import nevg.carpmap2.Service.ProfileService;
import org.modelmapper.ModelMapper;
import nevg.carpmap2.Service.ProfilePreferences;
import nevg.carpmap2.Utility.ProfileLinks;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


import static nevg.carpmap2.Cammon.ErrorMessages.*;
import static nevg.carpmap2.Cammon.SuccessfulMessages.*;

@Service
public class ProfileServiceImpl implements ProfileService {

    private final Logger LOGGER = LoggerFactory.getLogger(ProfileServiceImpl.class);

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    private final UserRoleRepository userRoleRepository;

    private final ProfilePreferences preferences;

    public ProfileServiceImpl(ProfilePreferences preferences, UserRepository userRepository, ModelMapper modelMapper,
                              PasswordEncoder passwordEncoder, UserRoleRepository userRoleRepository) {
        this.preferences = preferences;
        this.userRepository = userRepository;
        this.modelMapper = modelMapper;
        this.passwordEncoder = passwordEncoder;
        this.userRoleRepository = userRoleRepository;
    }

    @Override
    public Page<ProfileAllDTO> findAllUsers(Pageable pageable, UserDetails userDetails) {

        Page<User> allByUsernameIsNotLoggedUser = userRepository.findAllByUsernameIsNot(pageable, userDetails.getUsername());
        Page<ProfileAllDTO> allProfiles = allByUsernameIsNotLoggedUser
                .map(profile -> {
                    ProfileAllDTO map = modelMapper.map(profile, ProfileAllDTO.class);
                    map.setRole(highestRole(profile).name());
                    return map;

                });
        System.out.printf(SUCCESSFUL_LOAD_INFORMATION_ABOUT_USERS);
        return allProfiles;
    }

    @Override
    public ProfileInfoDTO findProfile(UserDetails userDetails) {
        Optional<User> profile = userRepository.findByUsername(userDetails.getUsername());

        if (profile.isEmpty()) {
            String errorMessage = String.format("User not found: %s", userDetails.getUsername());
            LOGGER.error(errorMessage);
            throw new UsernameNotFoundException(errorMessage);
        }
        ProfileInfoDTO profileDTO = mapProfile(profile.orElseThrow());
        String format = String.format(SUCCESSFUL_FIND_PROFILE);
        LOGGER.info(format);
        return profileDTO;
    }

    @Override
    public ProfileInfoDTO findProfileById(Long id) {
        Optional<User> profile = userRepository.findById(id);
        if (profile.isEmpty()) {
            String errorMessage = String.format("User not found with id %s", id);
            LOGGER.error(errorMessage);
        }
        ProfileInfoDTO profileDTO = mapProfile(profile.orElseThrow());
        System.out.println("SUCCESSFUL find user Profile ID");
        return profileDTO;
    }

    private ProfileInfoDTO mapProfile(User user) {
        ProfileInfoDTO dto = modelMapper.map(user, ProfileInfoDTO.class);
        dto.setRoleType(highestRole(user));
        dto.setPhone(user.getPhoneNumber());
        dto.setCountry(user.getCountry());
        dto.setCity(user.getCity());
        dto.setTeam(user.getTeam());
        dto.setAbout(preferences.get(user.getId()).about());
        dto.setFacebook(ProfileLinks.normalize(user.getFacebook(), "facebook.com"));
        dto.setInstagram(ProfileLinks.normalize(user.getInstagram(), "instagram.com"));
        dto.setTwitter(ProfileLinks.normalize(user.getTwitter(), "twitter.com"));
        dto.setLinkedIn(ProfileLinks.normalize(user.getLinkedIn(), "linkedin.com"));
        return dto;
    }

    private static RoleType highestRole(User user) {
        var roles = user.getRoles().stream().map(UserRole::getRoleType).toList();
        if (roles.contains(RoleType.ADMIN)) return RoleType.ADMIN;
        return roles.contains(RoleType.MODERATOR) ? RoleType.MODERATOR : RoleType.USER;
    }

    @Override
    public ProfileEditDTO mapInfoDtoToEditDTO(ProfileInfoDTO profileInfoDTO) {
        ProfileEditDTO map = modelMapper.map(profileInfoDTO, ProfileEditDTO.class);
        map.setPhoneNumber(profileInfoDTO.getPhone());
        return map;
    }

    @Override
    @Transactional
    public void editUser(ProfileEditDTO data) {
        userRepository.findById(data.getId()).ifPresent(user -> {
            user.setFirstName(data.getFirstName());
            user.setLastName(data.getLastName());
            user.setEmail(data.getEmail());
            user.setJob(data.getJob());
            user.setTeam(data.getTeam());
            user.setCountry(data.getCountry());
            user.setCity(data.getCity());
            user.setPhoneNumber(data.getPhoneNumber());
            user.setFacebook(data.getFacebook());
            user.setInstagram(data.getInstagram());
            user.setTwitter(data.getTwitter());
            user.setLinkedIn(data.getLinkedIn());
            user.setModified(LocalDateTime.now());
            userRepository.save(user);
            preferences.saveAbout(user.getId(), data.getAbout());
        });
    }

    @Override
    public List<ErrorRegister> changePassword(ProfileNewPasswordDTO profileNewPasswordDTO) {
        Optional<User> findUser = userRepository.findById(profileNewPasswordDTO.getId());
        List<ErrorRegister> err = new ArrayList<>();
        if (findUser.isPresent()) {
            String oldPassword = findUser.get().getPassword();
            String currentPassword = profileNewPasswordDTO.getCurrentPassword();
            boolean matches = passwordEncoder.matches(currentPassword, oldPassword);

            if (matches) {
                if (profileNewPasswordDTO.getNewPassword().equals(profileNewPasswordDTO.getConfirmNewPassword())) {
                    User changeUserPassword = findUser.get();
                    changeUserPassword.setPassword(passwordEncoder.encode(profileNewPasswordDTO.getNewPassword()));
                    changeUserPassword.setModified(LocalDateTime.now());
                    userRepository.save(changeUserPassword);
                    System.out.printf(SUCCESSFUL_CHANGE_PASSWORD, changeUserPassword.getUsername());

                } else {
                    ErrorRegister errorRegister = new ErrorRegister();
                    errorRegister.setError(NEW_PASSWORD_NOT_MATCH);
                    System.out.printf(NEW_PASSWORD_NOT_MATCH);
                    err.add(errorRegister);
                }
            } else {
                ErrorRegister errorRegister = new ErrorRegister();
                errorRegister.setError(OLD_PASSWORD_NOT_MATCH);
                System.out.printf(OLD_PASSWORD_NOT_MATCH);
                err.add(errorRegister);
            }
        }
        return err;
    }

    @Override
    public void changeRoles(ProfileChangeRoleDTO profileChangeRoleDTO) {
        Optional<User> findUser = userRepository.findById(profileChangeRoleDTO.getId());
        if (findUser.isPresent()) {
            User userAddRole = findUser.get();
            var roles = new java.util.EnumMap<RoleType, UserRole>(RoleType.class);
            userRoleRepository.findAll().forEach(role -> roles.put(role.getRoleType(), role));
            var selected = switch (profileChangeRoleDTO.getRoleType()) {
                case ADMIN -> List.of(roles.get(RoleType.ADMIN), roles.get(RoleType.MODERATOR), roles.get(RoleType.USER));
                case MODERATOR -> List.of(roles.get(RoleType.MODERATOR), roles.get(RoleType.USER));
                case USER -> List.of(roles.get(RoleType.USER));
            };
            userAddRole.setRoles(new ArrayList<>(selected));
            userRepository.save(userAddRole);
        }
    }

}
