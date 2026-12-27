package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Models.Entity.Reservoir;
import nevg.carpmap2.Repository.PictureRepository;
import nevg.carpmap2.Repository.ReservoirRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Component
public class ReservoirMainImage {
    private static final Logger LOG = LoggerFactory.getLogger(ReservoirMainImage.class);
    private static final String PREFIX = "/imagesApp/reservoirs/";
    private final Path root;
    private final ReservoirRepository reservoirs;
    private final PictureRepository pictures;

    public ReservoirMainImage(@Value("${carpmap2.reservoir-image-dir:./imagesApp/reservoirs}") String directory,
                              ReservoirRepository reservoirs, PictureRepository pictures) {
        this.root = Path.of(directory).toAbsolutePath().normalize();
        this.reservoirs = reservoirs;
        this.pictures = pictures;
    }

    public void replace(Reservoir lake, MultipartFile upload) {
        if (upload == null || upload.isEmpty()) return;
        try {
            String suffix = imageSuffix(upload);
            Path old = removableImage(lake);
            Path directory = root.resolve("main-" + lake.getId());
            Files.createDirectories(directory);
            if (!directory.toRealPath().getParent().equals(root.toRealPath())) {
                throw new IOException("Недостъпна папка за снимки.");
            }
            Path created = Files.createTempFile(directory, "cover-", suffix);
            try {
                TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int status) {
                        if (status == STATUS_COMMITTED && old != null) remove(old);
                        if (status == STATUS_ROLLED_BACK) remove(created);
                    }
                });
                upload.transferTo(created);
            } catch (IOException | RuntimeException ex) {
                remove(created);
                throw ex;
            }
            lake.setMainUrlFromDisk(PREFIX + directory.getFileName() + "/" + created.getFileName());
            lake.setLoadFromDisk(true);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    private String imageSuffix(MultipartFile upload) throws IOException {
        try (var stream = upload.getInputStream(); var input = new MemoryCacheImageInputStream(stream)) {
            var readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new IllegalArgumentException("Невалидна снимка.");
            var reader = readers.next();
            try {
                String suffix = switch (reader.getFormatName().toLowerCase(java.util.Locale.ROOT)) {
                    case "jpeg", "jpg" -> ".jpg";
                    case "png" -> ".png";
                    default -> throw new IllegalArgumentException("Неподдържан формат.");
                };
                reader.setInput(input);
                if ((long) reader.getWidth(0) * reader.getHeight(0) > 40_000_000) {
                    throw new IllegalArgumentException("Снимката е твърде голяма.");
                }
                reader.read(0);
                return suffix;
            } finally {
                reader.dispose();
            }
        }
    }

    private Path removableImage(Reservoir lake) throws IOException {
        String path = lake.getMainUrlFromDisk();
        if (path == null || !lake.isLoadFromDisk()) return null;
        if (!path.startsWith("/")) path = "/" + path;
        if (path.contains("..") || path.contains("\\") || !path.startsWith(PREFIX) || !path.matches("(?i).+\\.(jpe?g|png|webp|gif|bmp|avif)")) return null;
        Path file = root.resolve(path.substring(PREFIX.length())).normalize();
        if (!file.startsWith(root) || !Files.isRegularFile(file) || Files.isSymbolicLink(file)
                || !file.toRealPath().startsWith(root.toRealPath())) return null;
        List<String> paths = List.of(path, path.substring(1), "." + path);
        if (reservoirs.countOtherImageUses(lake.getId(), paths) > 0 || pictures.countImageUses(paths) > 0) return null;
        return file;
    }

    private void remove(Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException ex) {
            LOG.warn("Неуспешно изтриване на снимка {}", file, ex);
        }
    }
}
