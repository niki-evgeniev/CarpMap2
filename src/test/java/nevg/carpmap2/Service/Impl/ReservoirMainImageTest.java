package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Models.Entity.Reservoir;
import nevg.carpmap2.Repository.PictureRepository;
import nevg.carpmap2.Repository.ReservoirRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReservoirMainImageTest {
    @TempDir Path root;
    private final PictureRepository pictures = mock(PictureRepository.class);
    private final Reservoir lake = new Reservoir();
    private ReservoirMainImage storage;
    private MockMultipartFile upload;
    private Path old;

    @BeforeEach
    void setup() throws IOException {
        storage = new ReservoirMainImage(root.toString(), mock(ReservoirRepository.class), pictures);
        lake.setId(5L);
        lake.setMainUrlFromDisk("/imagesApp/reservoirs/old.jpg");
        old = Files.writeString(root.resolve("old.jpg"), "original");
        var bytes = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB), "jpg", bytes);
        upload = new MockMultipartFile("mainImage", "1.jpg", "image/jpeg", bytes.toByteArray());
        TransactionSynchronizationManager.initSynchronization();
    }

    @AfterEach
    void cleanup() {
        TransactionSynchronizationManager.clearSynchronization();
    }

    private void complete(int status) {
        TransactionSynchronizationManager.getSynchronizations().forEach(sync -> sync.afterCompletion(status));
    }

    private Path current() {
        return root.resolve(lake.getMainUrlFromDisk().substring("/imagesApp/reservoirs/".length()));
    }

    @Test
    void replacesOnlyAfterCommit() throws IOException {
        storage.replace(lake, upload);
        assertTrue(Files.exists(old));
        complete(TransactionSynchronization.STATUS_COMMITTED);
        assertFalse(Files.exists(old));
        assertArrayEquals(upload.getBytes(), Files.readAllBytes(current()));
    }

    @Test
    void rollbackRemovesOnlyNewFile() throws IOException {
        storage.replace(lake, upload);
        complete(TransactionSynchronization.STATUS_ROLLED_BACK);
        assertEquals("original", Files.readString(old));
        assertFalse(Files.exists(current()));
    }

    @Test
    void galleryPhotoIsRetained() {
        when(pictures.countImageUses(anyList())).thenReturn(1L);
        storage.replace(lake, upload);
        complete(TransactionSynchronization.STATUS_COMMITTED);
        assertTrue(Files.exists(old));
    }

    @Test
    void invalidImageLeavesOldFileIntact() {
        var invalid = new MockMultipartFile("mainImage", "1.jpg", "image/jpeg", new byte[]{1, 2});
        assertThrows(IllegalArgumentException.class, () -> storage.replace(lake, invalid));
        assertTrue(Files.exists(old));
        assertEquals(old, current());
    }
}
