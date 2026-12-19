package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Models.DTO.Reservoirs.ReservoirAllDTO;
import nevg.carpmap2.Models.DTO.Reservoirs.ReservoirEditGalleryDTO;
import nevg.carpmap2.Models.DTO.Reservoirs.ReservoirIDDTO;
import nevg.carpmap2.Models.DTO.Reservoirs.ReservoirsAddDTO;
import nevg.carpmap2.Models.DTO.Reservoirs.ReservoirsDetailsDTO;
import nevg.carpmap2.Models.DTO.Reservoirs.ReservoirsEditDTO;
import nevg.carpmap2.Models.Entity.Country;
import nevg.carpmap2.Models.Entity.Fish;
import nevg.carpmap2.Models.Entity.Reservoir;
import nevg.carpmap2.Models.Entity.User;
import nevg.carpmap2.Models.Enums.ReservoirType;
import nevg.carpmap2.Repository.CountryRepository;
import nevg.carpmap2.Repository.FishRepository;
import nevg.carpmap2.Repository.ReservoirRepository;
import nevg.carpmap2.Repository.UserRepository;
import nevg.carpmap2.Service.PictureService;
import nevg.carpmap2.Utility.ConvertorBgToEn;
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
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservoirsServiceImplTest {

    private static final ReservoirType PRIVATE_TYPE = ReservoirType.values()[0];
    private static final ReservoirType FREE_TYPE = ReservoirType.values()[1];

    @Mock
    private ReservoirRepository reservoirRepository;
    @Mock
    private CountryRepository countryRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private FishRepository fishRepository;
    @Mock
    private PictureService pictureService;
    @Mock
    private ModelMapper modelMapper;
    @Mock
    private ConvertorBgToEn convertorBgToEn;

    @InjectMocks
    private ReservoirsServiceImpl reservoirsService;

    private Reservoir testReservoir;
    private ReservoirsAddDTO testReservoirDTO;
    private UserDetails mockUserDetails;
    private User testUser;
    private Country testCountry;
    private Country secondCountry;
    private Fish testFish1;
    private Fish testFish2;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUsername("testUser");

        testCountry = new Country();
        testCountry.setCountry("Bulgaria");

        secondCountry = new Country();
        secondCountry.setCountry("Romania");

        testFish1 = new Fish();
        testFish1.setFishName("Carp");
        testFish2 = new Fish();
        testFish2.setFishName("Catfish");

        testReservoir = new Reservoir();
        testReservoir.setId(1L);
        testReservoir.setName("Test Reservoir");
        testReservoir.setDescription("Test description");
        testReservoir.setUrlName("test-reservoir");
        testReservoir.setCity("Sofia");
        testReservoir.setLatitude("42.1");
        testReservoir.setLongitude("23.3");
        testReservoir.setReservoirType(FREE_TYPE);
        testReservoir.setCountry(testCountry);
        testReservoir.setFish(List.of(testFish1, testFish2));
        testReservoir.setCreateDate(LocalDateTime.of(2024, 1, 10, 12, 0));
        testReservoir.setMainUrlFromDisk("imagesApp/reservoirs/test-reservoir/test-reservoir.jpg");
        testReservoir.setLoadFromDisk(true);

        testReservoirDTO = new ReservoirsAddDTO();
        testReservoirDTO.setName("Test Reservoir");
        testReservoirDTO.setDescription("Test description");
        testReservoirDTO.setCountry("Bulgaria");
        testReservoirDTO.setFishName(new String[]{"Carp", "Catfish"});
        testReservoirDTO.setImage(new MockMultipartFile(
                "image",
                "test.jpg",
                "image/jpeg",
                "image-content".getBytes()
        ));

        mockUserDetails = mock(UserDetails.class);
    }

    @Test
    void testAddReservoirs_Success() {
        when(countryRepository.findByCountry("Bulgaria")).thenReturn(Optional.of(testCountry));
        when(userRepository.findByUsername("testUser")).thenReturn(Optional.of(testUser));
        when(modelMapper.map(any(ReservoirsAddDTO.class), eq(Reservoir.class))).thenReturn(testReservoir);
        when(convertorBgToEn.convertCyrillicToLatin(anyString())).thenReturn("test-reservoir");
        when(mockUserDetails.getUsername()).thenReturn("testUser");
        when(fishRepository.findByFishName("Carp")).thenReturn(Optional.of(testFish1));
        when(fishRepository.findByFishName("Catfish")).thenReturn(Optional.of(testFish2));
        when(reservoirRepository.save(any(Reservoir.class))).thenReturn(testReservoir);

        boolean result = reservoirsService.addReservoirs(testReservoirDTO, mockUserDetails);

        assertTrue(result);
        verify(reservoirRepository).save(any(Reservoir.class));
        verifyNoInteractions(pictureService);
    }

    @Test
    void testAddReservoirs_WithEmptyImage() {
        testReservoirDTO.setImage(new MockMultipartFile("image", new byte[0]));
        when(countryRepository.findByCountry("Bulgaria")).thenReturn(Optional.of(testCountry));
        when(userRepository.findByUsername("testUser")).thenReturn(Optional.of(testUser));
        when(mockUserDetails.getUsername()).thenReturn("testUser");

        boolean result = reservoirsService.addReservoirs(testReservoirDTO, mockUserDetails);

        assertFalse(result);
        verify(reservoirRepository, never()).save(any(Reservoir.class));
    }

    @Test
    void testGetAllReservoirs_WithData() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Reservoir> reservoirPage = new PageImpl<>(List.of(testReservoir));
        ReservoirAllDTO reservoirAllDTO = new ReservoirAllDTO();

        when(reservoirRepository.findAll(pageable)).thenReturn(reservoirPage);
        when(modelMapper.map(any(Reservoir.class), eq(ReservoirAllDTO.class))).thenReturn(reservoirAllDTO);

        Page<ReservoirAllDTO> result = reservoirsService.getAllReservoirs(pageable);

        assertNotNull(result);
        assertFalse(result.getContent().isEmpty());
    }

    @Test
    void testGetAllReservoirs_EmptyResult() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Reservoir> emptyPage = new PageImpl<>(Collections.emptyList());
        when(reservoirRepository.findAll(pageable)).thenReturn(emptyPage);

        Page<ReservoirAllDTO> result = reservoirsService.getAllReservoirs(pageable);

        assertTrue(result.getContent().isEmpty());
    }

    @Test
    void testGetReservoirsByType_FreeReservoir_UsesTypeRepositoryAndDiskImage() {
        Pageable pageable = PageRequest.of(0, 10);
        ReservoirAllDTO dto = new ReservoirAllDTO();
        Page<Reservoir> reservoirPage = new PageImpl<>(List.of(testReservoir));

        when(reservoirRepository.findAllByReservoirType(FREE_TYPE, pageable))
                .thenReturn(reservoirPage);
        when(modelMapper.map(testReservoir, ReservoirAllDTO.class)).thenReturn(dto);

        Page<ReservoirAllDTO> result = reservoirsService.getReservoirsByType("free_reservoir", pageable);

        assertEquals(1, result.getContent().size());
        assertEquals(testReservoir.getMainUrlFromDisk(), result.getContent().get(0).getUrlImage());
        verify(reservoirRepository).findAllByReservoirType(FREE_TYPE, pageable);
    }

    @Test
    void testGetReservoirsByType_PrivateReservoir_UsesTypeRepository() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Reservoir> reservoirPage = new PageImpl<>(List.of(testReservoir));

        when(reservoirRepository.findAllByReservoirType(PRIVATE_TYPE, pageable))
                .thenReturn(reservoirPage);
        when(modelMapper.map(any(Reservoir.class), eq(ReservoirAllDTO.class))).thenReturn(new ReservoirAllDTO());

        reservoirsService.getReservoirsByType("private_reservoir", pageable);

        verify(reservoirRepository).findAllByReservoirType(PRIVATE_TYPE, pageable);
    }

    @Test
    void testGetReservoirsByType_CountVisitors_UsesSortedPageable() {
        Pageable pageable = PageRequest.of(1, 5);
        Page<Reservoir> reservoirPage = new PageImpl<>(List.of(testReservoir));
        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);

        when(reservoirRepository.findAll(any(Pageable.class))).thenReturn(reservoirPage);
        when(modelMapper.map(any(Reservoir.class), eq(ReservoirAllDTO.class))).thenReturn(new ReservoirAllDTO());

        reservoirsService.getReservoirsByType("countVisitors", pageable);

        verify(reservoirRepository).findAll(pageableCaptor.capture());
        Pageable usedPageable = pageableCaptor.getValue();
        assertEquals(1, usedPageable.getPageNumber());
        assertEquals(5, usedPageable.getPageSize());
        assertEquals(Sort.by(Sort.Direction.DESC, "countVisitors"), usedPageable.getSort());
    }

    @Test
    void testGetReservoirsByType_Default_UsesFindAll() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Reservoir> reservoirPage = new PageImpl<>(List.of(testReservoir));

        when(reservoirRepository.findAll(pageable)).thenReturn(reservoirPage);
        when(modelMapper.map(any(Reservoir.class), eq(ReservoirAllDTO.class))).thenReturn(new ReservoirAllDTO());

        reservoirsService.getReservoirsByType("unknown", pageable);

        verify(reservoirRepository).findAll(pageable);
    }

    @Test
    void testSearchReservoirs_ReturnsExactNameResults() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Reservoir> reservoirPage = new PageImpl<>(List.of(testReservoir));

        when(reservoirRepository.findAllByName("test", pageable)).thenReturn(reservoirPage);
        when(modelMapper.map(any(Reservoir.class), eq(ReservoirAllDTO.class))).thenReturn(new ReservoirAllDTO());

        Page<ReservoirAllDTO> result = reservoirsService.searchReservoirs("test", pageable);

        assertEquals(1, result.getContent().size());
        verify(reservoirRepository).findAllByName("test", pageable);
        verify(reservoirRepository, never()).findAllByUrlNameContaining(anyString(), any(Pageable.class));
    }

    @Test
    void testSearchReservoirs_FallsBackToUrlNameContaining() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Reservoir> emptyPage = new PageImpl<>(Collections.emptyList());
        Page<Reservoir> reservoirPage = new PageImpl<>(List.of(testReservoir));

        when(reservoirRepository.findAllByName("test", pageable)).thenReturn(emptyPage);
        when(reservoirRepository.findAllByUrlNameContaining("test", pageable)).thenReturn(reservoirPage);
        when(modelMapper.map(any(Reservoir.class), eq(ReservoirAllDTO.class))).thenReturn(new ReservoirAllDTO());

        Page<ReservoirAllDTO> result = reservoirsService.searchReservoirs("test", pageable);

        assertEquals(1, result.getContent().size());
        verify(reservoirRepository).findAllByUrlNameContaining("test", pageable);
        verify(reservoirRepository, never()).findAllByNameContaining(anyString(), any(Pageable.class));
    }

    @Test
    void testSearchReservoirs_FallsBackToNameContaining() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Reservoir> emptyPage = new PageImpl<>(Collections.emptyList());
        Page<Reservoir> reservoirPage = new PageImpl<>(List.of(testReservoir));

        when(reservoirRepository.findAllByName("test", pageable)).thenReturn(emptyPage);
        when(reservoirRepository.findAllByUrlNameContaining("test", pageable)).thenReturn(emptyPage);
        when(reservoirRepository.findAllByNameContaining("test", pageable)).thenReturn(reservoirPage);
        when(modelMapper.map(any(Reservoir.class), eq(ReservoirAllDTO.class))).thenReturn(new ReservoirAllDTO());

        Page<ReservoirAllDTO> result = reservoirsService.searchReservoirs("test", pageable);

        assertEquals(1, result.getContent().size());
        verify(reservoirRepository).findAllByNameContaining("test", pageable);
    }

    @Test
    void testDeleteReservoir_Success() {
        when(reservoirRepository.findById(1L)).thenReturn(Optional.of(testReservoir));
        doNothing().when(pictureService).deleteAllListOfPicture(1L);

        reservoirsService.deleteReservoir(1L);

        verify(reservoirRepository).deleteById(1L);
        verify(pictureService).deleteAllListOfPicture(1L);
    }

    @Test
    void testDeleteReservoir_NonExistingReservoir() {
        Long nonExistingId = 999L;
        when(reservoirRepository.findById(nonExistingId)).thenReturn(Optional.empty());

        reservoirsService.deleteReservoir(nonExistingId);

        verify(reservoirRepository).findById(nonExistingId);
        verify(pictureService).deleteAllListOfPicture(nonExistingId);
        verify(reservoirRepository, never()).deleteById(anyLong());
    }

    @Test
    void testGetAllGalleryImage_ReturnsPicturesFromPictureService() {
        ReservoirEditGalleryDTO galleryDTO = new ReservoirEditGalleryDTO();
        galleryDTO.setIdPic(11L);
        List<ReservoirEditGalleryDTO> expected = List.of(galleryDTO);

        when(pictureService.findAllPicture(1L)).thenReturn(expected);

        List<ReservoirEditGalleryDTO> result = reservoirsService.getAllGalleryImage(1L);

        assertSame(expected, result);
    }

    @Test
    void testGetDetailsByUrlName_WhenVisitorsNull_SetsVisitorCountAndFishNames() {
        ReservoirsDetailsDTO detailsDTO = new ReservoirsDetailsDTO();
        detailsDTO.setName(testReservoir.getName());
        testReservoir.setCountVisitors(null);

        when(reservoirRepository.findByUrlName("test-reservoir")).thenReturn(Optional.of(testReservoir));
        when(modelMapper.map(any(Optional.class), eq(ReservoirsDetailsDTO.class))).thenReturn(detailsDTO);

        ReservoirsDetailsDTO result = reservoirsService.getDetailsByUrlName("test-reservoir");

        assertEquals(1, testReservoir.getCountVisitors());
        assertEquals(testReservoir.getMainUrlFromDisk(), result.getUrlImage());
        assertEquals("Carp, Catfish", result.getFishNames());
        verify(reservoirRepository).save(testReservoir);
    }

    @Test
    void testGetDetailsByUrlName_WhenVisitorsPresent_IncrementsVisitorCount() {
        ReservoirsDetailsDTO detailsDTO = new ReservoirsDetailsDTO();
        testReservoir.setCountVisitors(4);

        when(reservoirRepository.findByUrlName("test-reservoir")).thenReturn(Optional.of(testReservoir));
        when(modelMapper.map(any(Optional.class), eq(ReservoirsDetailsDTO.class))).thenReturn(detailsDTO);

        reservoirsService.getDetailsByUrlName("test-reservoir");

        assertEquals(5, testReservoir.getCountVisitors());
        verify(reservoirRepository).save(testReservoir);
    }

    @Test
    void testGetDetailsByUrlName_NotFound_ReturnsMappedDtoWithoutSave() {
        ReservoirsDetailsDTO detailsDTO = new ReservoirsDetailsDTO();

        when(reservoirRepository.findByUrlName("missing")).thenReturn(Optional.empty());
        when(modelMapper.map(any(Optional.class), eq(ReservoirsDetailsDTO.class))).thenReturn(detailsDTO);

        ReservoirsDetailsDTO result = reservoirsService.getDetailsByUrlName("missing");

        assertSame(detailsDTO, result);
        verify(reservoirRepository, never()).save(any(Reservoir.class));
    }

    @Test
    void testIsReservoirId_WithNumericValue_ReturnsMappedDto() {
        ReservoirIDDTO idDTO = new ReservoirIDDTO();
        idDTO.setId(1L);

        when(reservoirRepository.findById(1L)).thenReturn(Optional.of(testReservoir));
        when(modelMapper.map(any(Optional.class), eq(ReservoirIDDTO.class))).thenReturn(idDTO);

        ReservoirIDDTO result = reservoirsService.isReservoirId("1");

        assertEquals(1L, result.getId());
        verify(reservoirRepository).findById(1L);
    }

    @Test
    void testIsReservoirId_WithNonNumericValue_ReturnsNull() {
        ReservoirIDDTO result = reservoirsService.isReservoirId("abc");

        assertNull(result);
        verify(reservoirRepository, never()).findById(anyLong());
    }

    @Test
    void testIsNumeric_ReturnsExpectedValues() {
        assertTrue(reservoirsService.isNumeric("42"));
        assertFalse(reservoirsService.isNumeric("42x"));
        assertFalse(reservoirsService.isNumeric(null));
    }

    @Test
    void testFindReservoirToEdit_Success() {
        ReservoirsEditDTO editDTO = buildEditDto();

        when(reservoirRepository.findById(1L)).thenReturn(Optional.of(testReservoir));
        when(modelMapper.map(any(Optional.class), eq(ReservoirsEditDTO.class))).thenReturn(editDTO);

        ReservoirsEditDTO result = reservoirsService.findReservoirToEdit(1L);

        assertEquals("Bulgaria", result.getCountry());
        assertEquals(List.of("Carp", "Catfish"), result.getFishName());
    }

    @Test
    void testFindReservoirToEdit_NotFound_ReturnsNull() {
        when(reservoirRepository.findById(99L)).thenReturn(Optional.empty());
        when(modelMapper.map(any(Optional.class), eq(ReservoirsEditDTO.class))).thenReturn(new ReservoirsEditDTO());

        ReservoirsEditDTO result = reservoirsService.findReservoirToEdit(99L);

        assertNull(result);
    }

    @Test
    void testEditReservoir_ReturnsExistingNameWhenAnotherReservoirAlreadyUsesIt() {
        ReservoirsEditDTO editDTO = buildEditDto();
        editDTO.setName("Changed Name");

        when(reservoirRepository.findById(1L)).thenReturn(Optional.of(testReservoir));
        when(reservoirRepository.findByName("Changed Name")).thenReturn(Optional.of(new Reservoir()));

        String result = reservoirsService.editReservoir(editDTO, mockUserDetails);

        assertEquals("existing name", result);
        verify(reservoirRepository, never()).save(any(Reservoir.class));
    }

    @Test
    void testEditReservoir_Success_UpdatesCountryFishAndUser() {
        ReservoirsEditDTO editDTO = buildEditDto();
        editDTO.setName("Changed Name");
        editDTO.setCountry("Romania");
        editDTO.setFishName(List.of("Carp"));
        Reservoir mappedReservoir = new Reservoir();
        mappedReservoir.setId(1L);
        mappedReservoir.setName("Changed Name");
        mappedReservoir.setCountry(testCountry);
        mappedReservoir.setFish(List.of(testFish1, testFish2));

        when(reservoirRepository.findById(1L)).thenReturn(Optional.of(testReservoir));
        when(reservoirRepository.findByName("Changed Name")).thenReturn(Optional.empty());
        when(modelMapper.map(editDTO, Reservoir.class)).thenReturn(mappedReservoir);
        when(convertorBgToEn.convertCyrillicToLatin("changed name")).thenReturn("changed-name");
        when(userRepository.findByUsername("testUser")).thenReturn(Optional.of(testUser));
        when(countryRepository.findByCountry("Romania")).thenReturn(Optional.of(secondCountry));
        when(fishRepository.findByFishName("Carp")).thenReturn(Optional.of(testFish1));
        when(mockUserDetails.getUsername()).thenReturn("testUser");

        String result = reservoirsService.editReservoir(editDTO, mockUserDetails);

        assertEquals("changed-name", result);
        verify(reservoirRepository).save(mappedReservoir);
        assertEquals(secondCountry, mappedReservoir.getCountry());
        assertEquals(List.of(testFish1), mappedReservoir.getFish());
        assertEquals(testUser, mappedReservoir.getUser());
        assertEquals("changed-name", mappedReservoir.getUrlName());
        assertEquals(testReservoir.getCreateDate(), mappedReservoir.getCreateDate());
        assertEquals(testReservoir.getMainUrlFromDisk(), mappedReservoir.getMainUrlFromDisk());
    }

    @Test
    void testEditReservoir_WhenReservoirMissing_ReturnsEmptyString() {
        ReservoirsEditDTO editDTO = buildEditDto();
        when(reservoirRepository.findById(1L)).thenReturn(Optional.empty());

        String result = reservoirsService.editReservoir(editDTO, mockUserDetails);

        assertEquals("", result);
        verify(reservoirRepository, never()).save(any(Reservoir.class));
    }

    @Test
    void testCheckNameExisting_True() {
        when(reservoirRepository.findByName("Test Reservoir")).thenReturn(Optional.of(testReservoir));

        boolean exists = reservoirsService.checkNameExisting("Test Reservoir");

        assertTrue(exists);
    }

    @Test
    void testCheckNameExisting_False() {
        when(reservoirRepository.findByName("Missing Reservoir")).thenReturn(Optional.empty());

        boolean exists = reservoirsService.checkNameExisting("Missing Reservoir");

        assertFalse(exists);
    }

    @Test
    void testAddReservoirs_WithInvalidCountry() {
        ReservoirsAddDTO invalidCountryDTO = new ReservoirsAddDTO();
        invalidCountryDTO.setName("Test Reservoir");
        invalidCountryDTO.setDescription("Test Description");
        invalidCountryDTO.setCountry("Bulgaria");
        invalidCountryDTO.setFishName(new String[]{"Carp", "Catfish"});
        invalidCountryDTO.setImage(new MockMultipartFile(
                "image",
                "test.jpg",
                "image/jpeg",
                "image-content".getBytes()
        ));

        lenient().when(countryRepository.findByCountry("Bulgaria")).thenReturn(Optional.empty());

        boolean result = reservoirsService.addReservoirs(invalidCountryDTO, mockUserDetails);

        assertFalse(result);
        verify(countryRepository).findByCountry("Bulgaria");
        verify(userRepository, never()).findByUsername(anyString());
    }

    @Test
    void testAddReservoirs_WithInvalidUser() {
        when(countryRepository.findByCountry("Bulgaria")).thenReturn(Optional.of(testCountry));
        when(userRepository.findByUsername("testUser")).thenReturn(Optional.empty());
        when(mockUserDetails.getUsername()).thenReturn("testUser");

        assertFalse(reservoirsService.addReservoirs(testReservoirDTO, mockUserDetails));
    }

    private ReservoirsEditDTO buildEditDto() {
        ReservoirsEditDTO editDTO = new ReservoirsEditDTO();
        editDTO.setId(1L);
        editDTO.setName("Test Reservoir");
        editDTO.setCountry("Bulgaria");
        editDTO.setCity("Sofia");
        editDTO.setLatitude("42.1");
        editDTO.setLongitude("23.3");
        editDTO.setiFrameMap("iframe");
        editDTO.setMainUrlImage("main.jpg");
        editDTO.setMainUrlFromDisk("disk.jpg");
        editDTO.setReservoirType(FREE_TYPE);
        editDTO.setInformation("info");
        editDTO.setDescription("desc");
        editDTO.setFishName(List.of("Carp", "Catfish"));
        editDTO.setPhone("123");
        editDTO.setFacebookGroup("fb");
        return editDTO;
    }
}
