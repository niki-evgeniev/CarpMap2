package nevg.carpmap2;

import nevg.carpmap2.Models.DTO.Profile.ProfileEditDTO;
import nevg.carpmap2.Models.DTO.Profile.ProfileInfoDTO;
import nevg.carpmap2.Models.Entity.User;
import nevg.carpmap2.Repository.UserRepository;
import nevg.carpmap2.Service.BannedUserService;
import nevg.carpmap2.Service.ProfileService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:photos;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop", "carpmap2.database-initialization=false", "carpmap2.scheduling=false"
})
class ProfilePhotoIntegrationTest {
    @TempDir static Path directory;
    @DynamicPropertySource
    static void storage(DynamicPropertyRegistry registry) {
        registry.add("carpmap2.profile-photos", () -> directory.toString());
    }

    @Autowired WebApplicationContext context;
    @MockitoBean UserRepository users;
    @MockitoBean BannedUserService banned;
    @MockitoBean ProfileService profiles;
    MockMvc mvc;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        var owner = new User();
        owner.setId(11L);
        when(users.findByUsername("owner")).thenReturn(Optional.of(owner));
        var profile = new ProfileInfoDTO();
        profile.setId(11L);
        profile.setUsername("owner");
        profile.setFirstName("Иван");
        profile.setLastName("Петров");
        when(profiles.findProfile(any())).thenReturn(profile);
        when(profiles.mapInfoDtoToEditDTO(profile)).thenReturn(new ProfileEditDTO());
    }

    @Test
    void replacesOnlyAfterValidUpload() throws Exception {
        var owner = user("owner");
        String url = "/profile/photo/11";
        mvc.perform(get("/profile/details").with(owner)).andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"photo-editor\"")));
        mvc.perform(multipart(url).file(jpeg(512, 0)).with(owner).with(csrf())).andExpect(status().isNoContent());
        var path = directory.resolve("11.jpg");
        byte[] first = Files.readAllBytes(path);
        mvc.perform(multipart(url).file("photo", new byte[]{1, 2}).with(owner).with(csrf())).andExpect(status().isBadRequest());
        mvc.perform(multipart(url).file(jpeg(100, 1)).with(owner).with(csrf())).andExpect(status().isBadRequest());
        assertArrayEquals(first, Files.readAllBytes(path));
        mvc.perform(multipart(url).file(jpeg(512, 0xffffff)).with(owner).with(csrf())).andExpect(status().isNoContent());
        byte[] second = Files.readAllBytes(path);
        assertFalse(Arrays.equals(first, second));
        try (var files = Files.list(directory)) {
            assertEquals(1, files.count());
        }
        mvc.perform(get(url).with(owner)).andExpect(content().bytes(second)).andExpect(header().string("Cache-Control", "no-store"));
        mvc.perform(get("/profile/details").with(owner)).andExpect(content().string(containsString("src=\"/profile/photo/11\"")));
    }

    @Test
    void requiresOwnershipAndCsrf() throws Exception {
        mvc.perform(multipart("/profile/photo/12").file(jpeg(512, 0)).with(user("owner")).with(csrf()))
                .andExpect(status().isForbidden());
        mvc.perform(get("/profile/photo/12").with(user("owner"))).andExpect(status().isForbidden());
        mvc.perform(multipart("/profile/photo/11").file(jpeg(512, 0)).with(user("owner")))
                .andExpect(status().isForbidden());
    }

    private MockMultipartFile jpeg(int size, int color) throws Exception {
        var image = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        var graphics = image.createGraphics();
        graphics.setColor(new java.awt.Color(color));
        graphics.fillRect(0, 0, size, size);
        graphics.dispose();
        var bytes = new ByteArrayOutputStream();
        ImageIO.write(image, "jpg", bytes);
        return new MockMultipartFile("photo", "test.jpg", "image/jpeg", bytes.toByteArray());
    }
}
