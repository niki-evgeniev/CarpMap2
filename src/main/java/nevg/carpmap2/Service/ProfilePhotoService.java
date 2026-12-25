package nevg.carpmap2.Service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Service
public class ProfilePhotoService {
    private final Path directory;

    public ProfilePhotoService(@Value("${carpmap2.profile-photos:./profile-photos}") String path) {
        directory = Path.of(path);
    }

    public boolean exists(long id) {
        return Files.isRegularFile(directory.resolve(id + ".jpg"));
    }

    public byte[] read(long id) throws IOException {
        return Files.readAllBytes(directory.resolve(id + ".jpg"));
    }

    public boolean replace(long id, MultipartFile file) throws IOException {
        if (file.isEmpty() || file.getSize() > 1024 * 1024) return false;
        BufferedImage image = decodeCrop(file);
        if (image == null) return false;
        Files.createDirectories(directory);
        Path temp = Files.createTempFile(directory, "crop-", ".tmp");
        try {
            if (!ImageIO.write(image, "jpeg", temp.toFile())) return false;
            // Publish only the fully encoded image, leaving the old one intact on failure.
            Files.move(temp, directory.resolve(id + ".jpg"),
                    StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            return true;
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private BufferedImage decodeCrop(MultipartFile file) throws IOException {
        // The editor always submits a 512 px JPEG, regardless of the original format.
        try (var stream = file.getInputStream(); var input = new MemoryCacheImageInputStream(stream)) {
            var reader = ImageIO.getImageReadersByFormatName("JPEG").next();
            try {
                reader.setInput(input);
                if (reader.getWidth(0) != 512 || reader.getHeight(0) != 512) return null;
                return reader.read(0);
            } catch (IOException | IllegalArgumentException invalid) {
                return null;
            } finally {
                reader.dispose();
            }
        }
    }
}
