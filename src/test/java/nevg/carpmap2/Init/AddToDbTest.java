package nevg.carpmap2.Init;

import nevg.carpmap2.Service.BlogService;
import nevg.carpmap2.Service.CountryService;
import nevg.carpmap2.Service.FishService;
import nevg.carpmap2.Service.UserRoleService;
import nevg.carpmap2.Service.UsersService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.doThrow;

@ExtendWith(MockitoExtension.class)
class AddToDbTest {

    @Mock
    private UserRoleService userRoleService;

    @Mock
    private UsersService usersService;

    @Mock
    private CountryService countryService;

    @Mock
    private FishService fishService;

    @Mock
    private BlogService blogService;

    @InjectMocks
    private AddToDb addToDb;

    @Test
    void run_ShouldSeedInitialDataInExpectedOrder() throws Exception {
        addToDb.run();

        InOrder inOrder = inOrder(userRoleService, countryService, usersService, fishService, blogService);
        inOrder.verify(userRoleService).addRoleIfNotExist();
        inOrder.verify(countryService).addFirstCountry();
        inOrder.verify(usersService).addAdminIfNotExist();
        inOrder.verify(fishService).addFishType();
        inOrder.verify(blogService).addBlog();
        inOrder.verifyNoMoreInteractions();
    }

    @Test
    void run_ShouldStopSeeding_WhenRoleInitializationFails() {
        RuntimeException exception = new RuntimeException("roles failed");
        doThrow(exception).when(userRoleService).addRoleIfNotExist();

        RuntimeException result = assertThrows(RuntimeException.class, () -> addToDb.run());

        org.junit.jupiter.api.Assertions.assertSame(exception, result);
        verify(userRoleService).addRoleIfNotExist();
        verifyNoMoreInteractions(countryService, usersService, fishService, blogService);
    }

    @Test
    void run_ShouldNotContinueToFishAndBlog_WhenAdminInitializationFails() {
        RuntimeException exception = new RuntimeException("admin failed");
        doThrow(exception).when(usersService).addAdminIfNotExist();

        RuntimeException result = assertThrows(RuntimeException.class, () -> addToDb.run());

        org.junit.jupiter.api.Assertions.assertSame(exception, result);
        verify(userRoleService).addRoleIfNotExist();
        verify(countryService).addFirstCountry();
        verify(usersService).addAdminIfNotExist();
        verify(fishService, never()).addFishType();
        verify(blogService, never()).addBlog();
    }
}
