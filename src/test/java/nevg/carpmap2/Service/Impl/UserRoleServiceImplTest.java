package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Models.Entity.UserRole;
import nevg.carpmap2.Models.Enums.RoleType;
import nevg.carpmap2.Repository.UserRoleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserRoleServiceImplTest {

    @Mock
    private UserRoleRepository userRoleRepository;

    @InjectMocks
    private UserRoleServiceImpl userRoleService;

    @Test
    void addRoleIfNotExist_ShouldSaveAllRoleTypes_WhenNoRolesExist() {
        when(userRoleRepository.count()).thenReturn(0L);
        ArgumentCaptor<UserRole> roleCaptor = ArgumentCaptor.forClass(UserRole.class);

        userRoleService.addRoleIfNotExist();

        verify(userRoleRepository, times(RoleType.values().length)).save(roleCaptor.capture());
        List<RoleType> savedRoleTypes = roleCaptor.getAllValues()
                .stream()
                .map(UserRole::getRoleType)
                .toList();

        assertEquals(List.of(RoleType.ADMIN, RoleType.MODERATOR, RoleType.USER), savedRoleTypes);
    }

    @Test
    void addRoleIfNotExist_ShouldNotSaveRoles_WhenRolesAlreadyExist() {
        when(userRoleRepository.count()).thenReturn(1L);

        userRoleService.addRoleIfNotExist();

        verify(userRoleRepository, never()).save(any(UserRole.class));
    }
}
