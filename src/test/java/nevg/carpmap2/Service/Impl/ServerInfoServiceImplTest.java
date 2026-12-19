package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Repository.FishListRepository;
import nevg.carpmap2.Repository.PictureRepository;
import nevg.carpmap2.Repository.ReservoirRepository;
import nevg.carpmap2.Repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServerInfoServiceImplTest {

    @Mock
    private ReservoirRepository reservoirRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PictureRepository pictureRepository;

    @Mock
    private FishListRepository fishListRepository;

    @InjectMocks
    private ServerInfoServiceImpl serverInfoService;

    @Test
    void countAllReservoir_ShouldReturnReservoirRepositoryCount() {
        when(reservoirRepository.count()).thenReturn(10L);

        Long result = serverInfoService.countAllReservoir();

        assertEquals(10L, result);
        verify(reservoirRepository).count();
    }

    @Test
    void countAllUsers_ShouldReturnUserRepositoryCount() {
        when(userRepository.count()).thenReturn(5L);

        Long result = serverInfoService.countAllUsers();

        assertEquals(5L, result);
        verify(userRepository).count();
    }

    @Test
    void countAllPictureCloudinary_ShouldReturnPictureRepositoryCount() {
        when(pictureRepository.count()).thenReturn(25L);

        Long result = serverInfoService.countAllPictureCloudinary();

        assertEquals(25L, result);
        verify(pictureRepository).count();
    }

    @Test
    void countFishList_ShouldReturnFishListRepositoryCount() {
        when(fishListRepository.count()).thenReturn(7L);

        Long result = serverInfoService.countFishList();

        assertEquals(7L, result);
        verify(fishListRepository).count();
    }

    @Test
    void getUptime_ShouldReturnFormattedUptime() {
        String result = serverInfoService.getUptime();

        assertTrue(result.matches("\\d{2}:\\d{2}:\\d{2}:\\d{2}"));
    }
}
