package nevg.carpmap2.Controller;

import nevg.carpmap2.Repository.UserRepository;
import nevg.carpmap2.Service.ProfilePhotoService;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/profile/photo")
public class ProfilePhotoController {
    private final ProfilePhotoService photos;
    private final UserRepository users;

    public ProfilePhotoController(ProfilePhotoService photos, UserRepository users) {
        this.photos = photos;
        this.users = users;
    }

    @GetMapping("/{id}")
    public ResponseEntity<byte[]> get(@PathVariable long id, Authentication auth) throws IOException {
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!admin && !owns(id, auth)) return ResponseEntity.status(403).build();
        if (!photos.exists(id)) return ResponseEntity.notFound().build();
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .contentType(MediaType.IMAGE_JPEG).body(photos.read(id));
    }

    @PostMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> save(@PathVariable long id, Authentication auth,
                                     @RequestParam("photo") MultipartFile photo) throws IOException {
        if (!owns(id, auth)) return ResponseEntity.status(403).build();
        if (!photos.replace(id, photo)) return ResponseEntity.badRequest().build();
        return ResponseEntity.noContent().build();
    }

    private boolean owns(long id, Authentication auth) {
        return users.findByUsername(auth.getName()).filter(user -> user.getId() == id).isPresent();
    }
}
