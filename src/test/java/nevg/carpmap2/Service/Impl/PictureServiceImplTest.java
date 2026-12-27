package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Models.DTO.Reservoirs.ReservoirEditGalleryDTO;
import nevg.carpmap2.Models.DTO.Reservoirs.ReservoirPicturesDTO;
import nevg.carpmap2.Models.Entity.Picture;
import nevg.carpmap2.Models.Entity.Reservoir;
import nevg.carpmap2.Repository.PictureRepository;
import nevg.carpmap2.Repository.ReservoirRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PictureServiceImplTest {

    @Mock
    private PictureRepository pictureRepository;

    @Mock
    private ReservoirRepository reservoirRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private PictureServiceImpl pictureService;

    private Reservoir reservoir;
    private Picture picture;

    @BeforeEach
    void setUp() {
        reservoir = new Reservoir();
        reservoir.setId(1L);
        reservoir.setName("Test Reservoir");
        reservoir.setUrlName("test-reservoir");

        picture = new Picture();
        picture.setId(1L);
        picture.setImageURL("http://test.com/image.jpg");
        picture.setImageDiskUrl("imagesApp/reservoirs/test-reservoir/image.jpg");
        picture.setReservoir(reservoir);
        picture.setLoadFromDisk(false);
    }

    @Test
    void getAllReservoirPicture_ShouldReturnMappedPictures() {
        ReservoirPicturesDTO dto = new ReservoirPicturesDTO();
        dto.setImageURL("mapped-url");

        when(pictureRepository.findAllByReservoirId(1L)).thenReturn(List.of(picture));
        when(modelMapper.map(picture, ReservoirPicturesDTO.class)).thenReturn(dto);

        List<ReservoirPicturesDTO> pictures = pictureService.getAllReservoirPicture(1L);

        assertEquals(1, pictures.size());
        assertEquals("mapped-url", pictures.get(0).getImageURL());
        verify(pictureRepository).findAllByReservoirId(1L);
        verify(modelMapper).map(picture, ReservoirPicturesDTO.class);
    }

    @Test
    void saveImages_ShouldSaveOnlyNonBlankImages() {
        List<String> imageLinks = List.of("http://test.com/image1.jpg", "   ", "http://test.com/image2.jpg");

        pictureService.saveImages(imageLinks, reservoir);

        ArgumentCaptor<Picture> captor = ArgumentCaptor.forClass(Picture.class);
        verify(pictureRepository, times(2)).save(captor.capture());
        assertEquals("http://test.com/image1.jpg", captor.getAllValues().get(0).getImageURL());
        assertEquals("http://test.com/image2.jpg", captor.getAllValues().get(1).getImageURL());
        assertEquals(reservoir, captor.getAllValues().get(0).getReservoir());
    }

    @Test
    void deleteAllListOfPicture_ShouldDeleteAllImages() {
        when(pictureRepository.findAllByReservoirId(1L)).thenReturn(List.of(picture));

        pictureService.deleteAllListOfPicture(1L);

        verify(pictureRepository).deleteAll(anyList());
    }

    @Test
    void findAllPicture_ShouldReturnGalleryDtos() {
        picture.setImageDiskUrl("disk-url");
        when(pictureRepository.findAllByReservoirId(1L)).thenReturn(List.of(picture));

        List<ReservoirEditGalleryDTO> result = pictureService.findAllPicture(1L);

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals(1L, result.get(0).getIdPic());
        assertEquals("disk-url", result.get(0).getImageDiskUrl());
    }

    @Test
    void getAllReservoirPictureByName_ShouldReturnMappedPictures_WhenLoadFromDiskIsFalse() {
        ReservoirPicturesDTO dto = new ReservoirPicturesDTO();
        dto.setImageURL("mapped-url");

        when(reservoirRepository.findByName("Test Reservoir")).thenReturn(Optional.of(reservoir));
        when(pictureRepository.findAllByReservoirId(1L)).thenReturn(List.of(picture));
        when(modelMapper.map(picture, ReservoirPicturesDTO.class)).thenReturn(dto);

        List<ReservoirPicturesDTO> pictures = pictureService.getAllReservoirPictureByName("Test Reservoir");

        assertNotNull(pictures);
        assertEquals(1, pictures.size());
        assertEquals("mapped-url", pictures.get(0).getImageURL());
    }

    @Test
    void getAllReservoirPictureByName_ShouldReturnDiskPictures_WhenLoadFromDiskIsTrue() {
        picture.setLoadFromDisk(true);
        picture.setImageDiskUrl("disk-image-url");

        when(reservoirRepository.findByName("Test Reservoir")).thenReturn(Optional.of(reservoir));
        when(pictureRepository.findAllByReservoirId(1L)).thenReturn(List.of(picture));

        List<ReservoirPicturesDTO> pictures = pictureService.getAllReservoirPictureByName("Test Reservoir");

        assertNotNull(pictures);
        assertEquals(1, pictures.size());
        assertEquals("disk-image-url", pictures.get(0).getImageURL());
        verify(modelMapper, never()).map(any(Picture.class), eq(ReservoirPicturesDTO.class));
    }

    @Test
    void getAllReservoirPictureByName_ShouldReturnNull_WhenReservoirDoesNotExist() {
        when(reservoirRepository.findByName("Nonexistent")).thenReturn(Optional.empty());

        List<ReservoirPicturesDTO> pictures = pictureService.getAllReservoirPictureByName("Nonexistent");

        assertNull(pictures);
    }

    @Test
    void getAllReservoirPictureByName_ShouldReturnNull_WhenReservoirHasNoPictures() {
        when(reservoirRepository.findByName("Test Reservoir")).thenReturn(Optional.of(reservoir));
        when(pictureRepository.findAllByReservoirId(1L)).thenReturn(List.of());

        List<ReservoirPicturesDTO> pictures = pictureService.getAllReservoirPictureByName("Test Reservoir");

        assertNull(pictures);
    }

    @Test
    void uploadImages_ShouldRespectRemainingGallerySpace() {
        when(reservoirRepository.findForEdit(1L)).thenReturn(Optional.of(reservoir));
        when(pictureRepository.findAllByReservoirId(1L)).thenReturn(java.util.Collections.nCopies(11, new Picture()));
        var file = new MockMultipartFile("pictures", "1.jpg", "image/jpeg", new byte[]{1});
        assertEquals("gallery limit", pictureService.uploadImages(1L, List.of(file, file)));
        verify(pictureRepository, never()).save(any(Picture.class));
    }

    @Test
    void uploadImages_ShouldReturnReservoirNotExist_WhenReservoirMissing() {
        when(reservoirRepository.findForEdit(1L)).thenReturn(Optional.empty());

        String result = pictureService.uploadImages(1L, List.of());

        assertEquals("reservoir not exist", result);
        verify(pictureRepository, never()).save(any(Picture.class));
    }

    @Test
    void uploadImages_ShouldReturnNoPicturesSelected_WhenPicturesNull() {
        when(reservoirRepository.findForEdit(1L)).thenReturn(Optional.of(reservoir));

        String result = pictureService.uploadImages(1L, null);

        assertEquals("no pictures selected", result);
        verify(pictureRepository, never()).save(any(Picture.class));
    }

    @Test
    void uploadImages_ShouldReturnNoPicturesSelected_WhenPicturesEmpty() {
        when(reservoirRepository.findForEdit(1L)).thenReturn(Optional.of(reservoir));

        String result = pictureService.uploadImages(1L, List.of());

        assertEquals("no pictures selected", result);
        verify(pictureRepository, never()).save(any(Picture.class));
    }

    @Test
    void uploadImages_ShouldReturnMaximumAllowed_WhenMoreThanFourPictures() {
        when(reservoirRepository.findForEdit(1L)).thenReturn(Optional.of(reservoir));
        List<MultipartFile> pictures = List.of(
                new MockMultipartFile("p1", "1.jpg", "image/jpeg", "1".getBytes()),
                new MockMultipartFile("p2", "2.jpg", "image/jpeg", "2".getBytes()),
                new MockMultipartFile("p3", "3.jpg", "image/jpeg", "3".getBytes()),
                new MockMultipartFile("p4", "4.jpg", "image/jpeg", "4".getBytes()),
                new MockMultipartFile("p5", "5.jpg", "image/jpeg", "5".getBytes())
        );

        String result = pictureService.uploadImages(1L, pictures);

        assertEquals("maximum 4 pictures allowed", result);
        verify(pictureRepository, never()).save(any(Picture.class));
    }

    @Test
    void uploadImages_ShouldSkipEmptyAndFilesWithoutExtension_AndSaveOnlyValidOnes() {
        when(reservoirRepository.findForEdit(1L)).thenReturn(Optional.of(reservoir));
        List<MultipartFile> pictures = List.of(
                new MockMultipartFile("p1", "valid.jpg", "image/jpeg", "img1".getBytes()),
                new MockMultipartFile("p2", "", "image/jpeg", new byte[0]),
                new MockMultipartFile("p3", "invalid", "image/jpeg", "img2".getBytes())
        );

        String result = pictureService.uploadImages(1L, pictures);

        ArgumentCaptor<Picture> captor = ArgumentCaptor.forClass(Picture.class);
        assertEquals("partial upload", result);
        verify(pictureRepository).save(captor.capture());
        assertTrue(captor.getValue().getImageDiskUrl().contains("reservoirs/test-reservoir/test-reservoir-gallery-"));
        assertTrue(captor.getValue().getImageDiskUrl().endsWith(".jpg"));
        assertEquals(reservoir, captor.getValue().getReservoir());
        deleteUploadedFile(captor.getValue().getImageDiskUrl());
    }

    @Test
    void uploadImages_ShouldReturnInvalidAndNotSave_WhenAllPicturesAreInvalid() {
        when(reservoirRepository.findForEdit(1L)).thenReturn(Optional.of(reservoir));
        List<MultipartFile> pictures = List.of(
                new MockMultipartFile("p1", "", "image/jpeg", new byte[0]),
                new MockMultipartFile("p2", "invalid", "image/jpeg", "img".getBytes())
        );

        String result = pictureService.uploadImages(1L, pictures);

        assertEquals("invalid pictures", result);
        verify(pictureRepository, never()).save(any(Picture.class));
    }

    @Test
    void uploadImages_ShouldSaveAllValidPictures() {
        reservoir.setUrlName("test-reservoir-multi");
        when(reservoirRepository.findForEdit(1L)).thenReturn(Optional.of(reservoir));
        List<MultipartFile> pictures = List.of(
                new MockMultipartFile("p1", "first.jpg", "image/jpeg", "first".getBytes()),
                new MockMultipartFile("p2", "second.png", "image/png", "second".getBytes())
        );

        String result = pictureService.uploadImages(1L, pictures);

        ArgumentCaptor<Picture> captor = ArgumentCaptor.forClass(Picture.class);
        assertEquals("pictures uploaded successfully", result);
        verify(pictureRepository, times(2)).save(captor.capture());
        assertTrue(captor.getAllValues().get(0).getImageDiskUrl().endsWith("-1.jpg"));
        assertTrue(captor.getAllValues().get(1).getImageDiskUrl().endsWith("-2.png"));
        assertEquals(reservoir, captor.getAllValues().get(0).getReservoir());
        assertEquals(reservoir, captor.getAllValues().get(1).getReservoir());
        deleteUploadedFile(captor.getAllValues().get(0).getImageDiskUrl());
        deleteUploadedFile(captor.getAllValues().get(1).getImageDiskUrl());
    }

    @Test
    void uploadImages_ShouldReturnErrorUploadPictures_WhenReadingFileBytesFails() throws Exception {
        reservoir.setUrlName("test-reservoir-error");
        when(reservoirRepository.findForEdit(1L)).thenReturn(Optional.of(reservoir));
        MultipartFile picture = org.mockito.Mockito.mock(MultipartFile.class);
        when(picture.isEmpty()).thenReturn(false);
        when(picture.getOriginalFilename()).thenReturn("valid.jpg");
        when(picture.getBytes()).thenThrow(new java.io.IOException("read failed"));

        String result = pictureService.uploadImages(1L, List.of(picture));

        assertEquals("error upload pictures", result);
        verify(pictureRepository, never()).save(any(Picture.class));
        deleteDirectory(Path.of("imagesApp", "reservoirs", "test-reservoir-error"));
    }

    @Test
    void deleteImage_ShouldDeletePictureAndReturnSuccess_WhenEntitiesExist() throws Exception {
        picture.setImageDiskUrl("test-reservoir/delete-me.jpg");
        Path filePath = Path.of("imagesApp", "reservoirs", "test-reservoir", "delete-me.jpg");
        Files.createDirectories(filePath.getParent());
        Files.writeString(filePath, "content");

        when(pictureRepository.findById(1L)).thenReturn(Optional.of(picture));
        when(reservoirRepository.findById(1L)).thenReturn(Optional.of(reservoir));

        String result = pictureService.deleteImage(1L, 1L);

        assertEquals("Delete successful", result);
        assertFalse(Files.exists(filePath));
        verify(pictureRepository).delete(picture);
    }

    @Test
    void deleteImage_ShouldDeleteRepositoryRecord_WhenImagePathBlank() {
        picture.setImageDiskUrl(" ");
        when(pictureRepository.findById(1L)).thenReturn(Optional.of(picture));
        when(reservoirRepository.findById(1L)).thenReturn(Optional.of(reservoir));

        String result = pictureService.deleteImage(1L, 1L);

        assertEquals("Delete successful", result);
        verify(pictureRepository).delete(picture);
    }

    @Test
    void deleteImage_ShouldDeleteFile_WhenImagePathStartsWithImagesAppReservoirsPrefix() throws Exception {
        picture.setImageDiskUrl("/imagesApp/reservoirs/test-reservoir/prefixed-delete.jpg");
        Path filePath = Path.of("imagesApp", "reservoirs", "test-reservoir", "prefixed-delete.jpg");
        Files.createDirectories(filePath.getParent());
        Files.writeString(filePath, "content");

        when(pictureRepository.findById(1L)).thenReturn(Optional.of(picture));
        when(reservoirRepository.findById(1L)).thenReturn(Optional.of(reservoir));

        String result = pictureService.deleteImage(1L, 1L);

        assertEquals("Delete successful", result);
        assertFalse(Files.exists(filePath));
        verify(pictureRepository).delete(picture);
    }

    @Test
    void deleteImage_ShouldReturnEmptyString_WhenPictureMissing() {
        when(pictureRepository.findById(1L)).thenReturn(Optional.empty());
        when(reservoirRepository.findById(1L)).thenReturn(Optional.of(reservoir));

        String result = pictureService.deleteImage(1L, 1L);

        assertEquals("", result);
        verify(pictureRepository, never()).delete(any(Picture.class));
    }

    @Test
    void deleteImage_ShouldReturnEmptyString_WhenReservoirMissing() {
        when(pictureRepository.findById(1L)).thenReturn(Optional.of(picture));
        when(reservoirRepository.findById(1L)).thenReturn(Optional.empty());

        String result = pictureService.deleteImage(1L, 1L);

        assertEquals("", result);
        verify(pictureRepository, never()).delete(any(Picture.class));
    }

    private static void deleteUploadedFile(String imageDiskUrl) {
        String normalizedPath = imageDiskUrl.startsWith("/") ? imageDiskUrl.substring(1) : imageDiskUrl;
        try {
            Files.deleteIfExists(Path.of(normalizedPath));
        } catch (Exception ignored) {
        }
    }

    private static void deleteDirectory(Path path) throws Exception {
        if (!Files.exists(path)) {
            return;
        }

        try (var files = Files.walk(path)) {
            files.sorted(Comparator.reverseOrder())
                    .forEach(file -> {
                        try {
                            Files.deleteIfExists(file);
                        } catch (Exception ignored) {
                        }
                    });
        }
    }
}
