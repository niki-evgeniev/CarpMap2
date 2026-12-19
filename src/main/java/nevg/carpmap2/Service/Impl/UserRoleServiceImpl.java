package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Models.Entity.UserRole;
import nevg.carpmap2.Models.Enums.RoleType;
import nevg.carpmap2.Repository.UserRoleRepository;
import nevg.carpmap2.Service.UserRoleService;
import org.springframework.stereotype.Service;

import static nevg.carpmap2.Cammon.SuccessfulMessages.*;

@Service
public class UserRoleServiceImpl implements UserRoleService {

    private final UserRoleRepository userRoleRepository;

    public UserRoleServiceImpl(UserRoleRepository userRoleRepository) {
        this.userRoleRepository = userRoleRepository;
    }

    @Override
    public void addRoleIfNotExist() {
        if (userRoleRepository.count() == 0) {
            RoleType[] values = RoleType.values();
            for (RoleType value : values) {
                UserRole userRole = new UserRole();
                userRole.setRoleType(value);
                userRoleRepository.save(userRole);
            }
            System.out.printf(SUCCESSFUL_REGISTER_ROLE);
            for (RoleType value : values) {
                System.out.println(" " + value);
            }
        }
    }
}
