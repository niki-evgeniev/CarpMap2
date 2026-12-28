package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Models.DTO.Fish.EditFishDTO;
import nevg.carpmap2.Models.Entity.FishList;
import nevg.carpmap2.Repository.FishListRepository;
import nevg.carpmap2.Service.SeoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class FishEditor {
    private final FishListRepository fish;
    private final SeoService seo;
    private final Path directory;

    public FishEditor(FishListRepository fish, SeoService seo,
                      @Value("${carpmap2.fish-image-dir:./imagesApp/fishList}") String directory) {
        this.fish = fish;
        this.seo = seo;
        this.directory = Path.of(directory);
    }

    public FishList find(String slug) {
        return fish.findByUrlName(slug).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional
    public boolean update(String slug, EditFishDTO form) {
        var item = fish.findForEdit(slug).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (fish.existsByNameAndIdNot(form.name(), item.getId())) return false;
        if (form.mainImage() != null && !form.mainImage().isEmpty()) {
            item.setImageUrl(store(form.mainImage()));
        }
        item.setName(form.name());
        item.setLatinName(form.latinName().isBlank() ? null : form.latinName());
        item.setDescription(form.description());
        fish.flush();
        seo.refreshFishDefaults(slug);
        return true;
    }

    private String store(MultipartFile upload) {
        try {
            String suffix = ImageUpload.imageSuffix(upload);
            Files.createDirectories(directory);
            Path file = Files.createTempFile(directory, "fish-", suffix);
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCompletion(int status) {
                    if (status == STATUS_ROLLED_BACK) {
                        try {
                            Files.deleteIfExists(file);
                        } catch (IOException ex) {
                            org.slf4j.LoggerFactory.getLogger(FishEditor.class).warn("Cannot remove {}", file, ex);
                        }
                    }
                }
            });
            upload.transferTo(file.toAbsolutePath());
            return "/imagesApp/fishList/" + file.getFileName();
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }
}
