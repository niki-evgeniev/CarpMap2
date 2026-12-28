package nevg.carpmap2.Service.Impl;

import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.io.IOException;

final class ImageUpload {
    private ImageUpload() {}

    static String imageSuffix(MultipartFile upload) throws IOException {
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
}
