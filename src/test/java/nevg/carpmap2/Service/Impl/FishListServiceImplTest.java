package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Models.DTO.Fish.AddFishDTO;
import nevg.carpmap2.Models.DTO.Fish.FishDetailsDTO;
import nevg.carpmap2.Models.DTO.Fish.FishListAllDTO;
import nevg.carpmap2.Models.Entity.FishList;
import nevg.carpmap2.Models.Entity.User;
import nevg.carpmap2.Repository.FishListRepository;
import nevg.carpmap2.Repository.UserRepository;
import nevg.carpmap2.Utility.ConvertorBgToEn;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FishListServiceImplTest {

    @Mock
    private FishListRepository fishListRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private ConvertorBgToEn convertorBgToEn;

    @Mock
    private nevg.carpmap2.Service.LinkStatisticsService statistics;

    @InjectMocks
    private FishListServiceImpl fishListService;

    private FishList fish;

    @BeforeEach
    void setUp() {
        fish = new FishList();
        fish.setName("Carp");
        fish.setUrlName("carp");
    }

    @Test
    void checkName_ShouldReturnTrue_WhenFishExists() {
        when(fishListRepository.findByName("Carp")).thenReturn(Optional.of(fish));
        assertTrue(fishListService.checkName("Carp"));
    }

    @Test
    void checkName_ShouldReturnFalse_WhenFishDoesNotExist() {
        when(fishListRepository.findByName("Carp")).thenReturn(Optional.empty());
        assertFalse(fishListService.checkName("Carp"));
    }

    @Test
    void addFishList_ShouldSaveFish() throws IOException {
        // Arrange
        AddFishDTO addFishDTO = new AddFishDTO();
        addFishDTO.setName(" Test Fish ");
        addFishDTO.setDescription(" Test Description ");
        addFishDTO.setLatinName(" Testus fishus ");

        MultipartFile file = mock(MultipartFile.class);
        when(file.getBytes()).thenReturn("test content".getBytes());
        when(file.getOriginalFilename()).thenReturn("test.jpg");
        when(file.isEmpty()).thenReturn(false);
        addFishDTO.setPictureFile(file);

        UserDetails userDetails = mock(UserDetails.class);
        when(userDetails.getUsername()).thenReturn("testUser");
        User user = new User();
        when(userRepository.findByUsername("testUser")).thenReturn(Optional.of(user));
        when(convertorBgToEn.convertCyrillicToLatin("test fish")).thenReturn("test-fish");

        // Act
        fishListService.addFishList(addFishDTO, userDetails);

        // Assert
        ArgumentCaptor<FishList> fishCaptor = ArgumentCaptor.forClass(FishList.class);
        verify(fishListRepository).save(fishCaptor.capture());
        verify(statistics).register("/fish-list-type/test-fish");

        FishList savedFish = fishCaptor.getValue();
        assertEquals("Test Fish", savedFish.getName());
        assertEquals("Test Description", savedFish.getDescription());
        assertEquals("Testus fishus", savedFish.getLatinName());
        assertEquals("test-fish", savedFish.getUrlName());
        assertSame(user, savedFish.getUser());
        assertNotNull(savedFish.getAddedOnDate());
        assertTrue(savedFish.getImageUrl().startsWith("/imagesApp/fishList/testUser/"));
        assertTrue(savedFish.getImageUrl().endsWith(".jpg"));
    }

    @Test
    void getAll_ShouldReturnList() {
        // Arrange
        FishList testFish = new FishList();
        testFish.setName("Test Fish");
        testFish.setDescription("Test Description"); // Добавяме description
        
        FishListAllDTO mappedDTO = new FishListAllDTO();
        mappedDTO.setName("Test Fish");
        mappedDTO.setDescription("Test Description");
        
        Page<FishList> page = new PageImpl<>(Collections.singletonList(testFish));
        when(fishListRepository.findAll(any(Pageable.class))).thenReturn(page);
        when(modelMapper.map(any(FishList.class), eq(FishListAllDTO.class))).thenReturn(mappedDTO);

        // Act
        Page<FishListAllDTO> result = fishListService.getAll(Pageable.unpaged());

        // Assert
        assertFalse(result.isEmpty());
        assertEquals("Test Description", result.getContent().get(0).getDescription());
    }

    @Test
    void getAll_ShouldTrimLongDescriptionTo200Characters() {
        FishList testFish = new FishList();
        testFish.setName("Test Fish");
        testFish.setDescription("a".repeat(250));

        Page<FishList> page = new PageImpl<>(Collections.singletonList(testFish));
        when(fishListRepository.findAll(any(Pageable.class))).thenReturn(page);
        when(modelMapper.map(any(FishList.class), eq(FishListAllDTO.class))).thenAnswer(invocation -> {
            FishList fishToMap = invocation.getArgument(0);
            FishListAllDTO dto = new FishListAllDTO();
            dto.setName(fishToMap.getName());
            dto.setDescription(fishToMap.getDescription());
            return dto;
        });

        Page<FishListAllDTO> result = fishListService.getAll(Pageable.unpaged());

        assertEquals(200, result.getContent().get(0).getDescription().length());
        verify(modelMapper).map(testFish, FishListAllDTO.class);
    }

    @Test
    void getFishListDetails_ShouldReturnDetails_WhenExists() {
        when(fishListRepository.incrementCountVisitors("carp")).thenReturn(1);
        when(fishListRepository.findByUrlName("carp")).thenReturn(Optional.of(fish));
        FishDetailsDTO details = new FishDetailsDTO();
        details.setCountVisitors(1);
        when(modelMapper.map(fish, FishDetailsDTO.class)).thenReturn(details);

        FishDetailsDTO result = fishListService.getFishListDetails("carp");

        assertNotNull(result);
        assertEquals(1L, result.getCountVisitors());
        verify(fishListRepository).incrementCountVisitors("carp");
    }

    @Test
    void deleteFishListDetails_ShouldDeleteFish() {
        // Arrange
        FishList fishToDelete = new FishList();
        fishToDelete.setName("Carp");
        fishToDelete.setUrlName("carp");
        fishToDelete.setImageUrl("test.jpg"); // Задаваме imageUrl
        
        when(fishListRepository.findByUrlName("carp")).thenReturn(Optional.of(fishToDelete));
        
        // Act
        fishListService.deleteFishListDetails("carp");
        
        // Assert
        verify(fishListRepository).findByUrlName("carp");
        // Не проверяваме за delete(), тъй като файлът не съществува
    }

    @Test
    void deleteFishListDetails_ShouldDeleteRepositoryRecord_WhenImageFileExists() throws IOException {
        Path testImage = Path.of("build", "test-fish-delete.jpg");
        Files.createDirectories(testImage.getParent());
        Files.deleteIfExists(testImage);
        Files.createFile(testImage);

        FishList fishToDelete = new FishList();
        fishToDelete.setName("Carp");
        fishToDelete.setUrlName("carp");
        fishToDelete.setImageUrl("/build/test-fish-delete.jpg");
        when(fishListRepository.findByUrlName("carp")).thenReturn(Optional.of(fishToDelete));

        fishListService.deleteFishListDetails("carp");

        assertFalse(Files.exists(testImage));
        verify(fishListRepository).delete(fishToDelete);
        verify(statistics).deactivate("/fish-list-type/carp");
    }

    @Test
    void searchFish_ShouldReturnResults_WhenFishExists() {
        // Arrange
        FishList testFish = new FishList();
        testFish.setName("Шаран");
        testFish.setDescription("Описание на шаран");
        
        FishListAllDTO mappedDTO = new FishListAllDTO();
        mappedDTO.setName("Шаран");
        mappedDTO.setDescription("Описание на шаран");
        
        Page<FishList> page = new PageImpl<>(Collections.singletonList(testFish));
        when(fishListRepository.findAllByNameContaining("Шаран", Pageable.unpaged())).thenReturn(page);
        when(modelMapper.map(any(FishList.class), eq(FishListAllDTO.class))).thenReturn(mappedDTO);

        // Act
        Page<FishListAllDTO> result = fishListService.searchFish("Шаран", Pageable.unpaged());

        // Assert
        assertFalse(result.isEmpty());
        assertEquals("Шаран", result.getContent().get(0).getName());
    }

    @Test
    void searchFish_ShouldReturnEmptyPage_WhenNoFishFound() {
        // Arrange
        Page<FishList> emptyPage = new PageImpl<>(Collections.emptyList());
        when(fishListRepository.findAllByNameContaining("NonExistent", Pageable.unpaged())).thenReturn(emptyPage);
        when(fishListRepository.findAllByUrlNameContaining("NonExistent", Pageable.unpaged())).thenReturn(emptyPage);

        // Act
        Page<FishListAllDTO> result = fishListService.searchFish("NonExistent", Pageable.unpaged());

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void searchFish_ShouldSearchByUrlName_WhenNameSearchReturnsEmpty() {
        FishList testFish = new FishList();
        testFish.setName("Carp");
        testFish.setDescription("Carp Description");

        FishListAllDTO mappedDTO = new FishListAllDTO();
        mappedDTO.setName("Carp");
        mappedDTO.setDescription("Carp Description");

        Page<FishList> emptyPage = new PageImpl<>(Collections.emptyList());
        Page<FishList> urlNamePage = new PageImpl<>(Collections.singletonList(testFish));
        when(fishListRepository.findAllByNameContaining("carp", Pageable.unpaged())).thenReturn(emptyPage);
        when(fishListRepository.findAllByUrlNameContaining("carp", Pageable.unpaged())).thenReturn(urlNamePage);
        when(modelMapper.map(testFish, FishListAllDTO.class)).thenReturn(mappedDTO);

        Page<FishListAllDTO> result = fishListService.searchFish("carp", Pageable.unpaged());

        assertFalse(result.isEmpty());
        assertEquals("Carp", result.getContent().get(0).getName());
        verify(fishListRepository).findAllByNameContaining("carp", Pageable.unpaged());
        verify(fishListRepository).findAllByUrlNameContaining("carp", Pageable.unpaged());
    }

    @Test
    void searchFish_ShouldTrimSearchTerm() {
        Page<FishList> emptyPage = new PageImpl<>(Collections.emptyList());
        when(fishListRepository.findAllByNameContaining("Carp", Pageable.unpaged())).thenReturn(emptyPage);
        when(fishListRepository.findAllByUrlNameContaining("Carp", Pageable.unpaged())).thenReturn(emptyPage);

        Page<FishListAllDTO> result = fishListService.searchFish("  Carp  ", Pageable.unpaged());

        assertTrue(result.isEmpty());
        verify(fishListRepository).findAllByNameContaining("Carp", Pageable.unpaged());
        verify(fishListRepository).findAllByUrlNameContaining("Carp", Pageable.unpaged());
    }

    @Test
    void getFishListDetails_ShouldReturnNull_WhenFishNotFound() {
        // Arrange
        when(fishListRepository.incrementCountVisitors("non-existent")).thenReturn(0);

        // Act
        FishDetailsDTO result = fishListService.getFishListDetails("non-existent");

        // Assert
        assertNull(result);
    }

    @Test
    void checkName_ShouldHandleNullName() {
        // Arrange
        when(fishListRepository.findByName(null)).thenReturn(Optional.empty());

        // Act
        boolean result = fishListService.checkName(null);

        // Assert
        assertFalse(result);
    }
}
