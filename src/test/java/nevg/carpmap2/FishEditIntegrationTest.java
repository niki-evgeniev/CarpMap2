package nevg.carpmap2;


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "carpmap2.fish-image-dir=${java.io.tmpdir}/carpmap-test-${random.uuid}",
        "spring.datasource.url=jdbc:h2:mem:fishEditTest;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop", "carpmap2.database-initialization=false", "carpmap2.scheduling=false"
})
@Transactional
class FishEditIntegrationTest {
    @Autowired WebApplicationContext context;

    @org.springframework.test.context.bean.override.mockito.MockitoBean
    nevg.carpmap2.Service.IpAddressService ip;
    @org.springframework.test.context.bean.override.mockito.MockitoBean
    nevg.carpmap2.Service.InformationService information;
    private MockMvc mvc;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Autowired nevg.carpmap2.Repository.FishListRepository fish;
    @Autowired nevg.carpmap2.Service.SeoService seo;
    private static final String EDIT = "/admin/fish/babushka/edit";
    private static final String DETAILS = "/fish-list-type/babushka";

    @BeforeEach
    void seedFish() {
        var item = new nevg.carpmap2.Models.Entity.FishList();
        item.setName("Бабушка");
        item.setUrlName("babushka");
        item.setDescription("Риба от семейство Шаранови");
        item.setImageUrl("/imagesApp/fishList/old.jpg");
        item.setAddedOnDate(java.time.LocalDateTime.now());
        fish.saveAndFlush(item);
    }

    @Test
    void catalogueRanksOnlyTheFirstThreeAndKeepsSearchOrder() throws Exception {
        String path = "/fish-list-type/fishing-type";
        for (int i = 1; i <= 4; i++) {
            var item = new nevg.carpmap2.Models.Entity.FishList();
            item.setName("Тест " + i);
            item.setUrlName("test-" + i);
            item.setDescription("Описание");
            item.setCountVisitors(i * 10);
            item.setAddedOnDate(java.time.LocalDateTime.now().plusDays(5 - i));
            fish.save(item);
        }
        fish.flush();
        mvc.perform(get(path)).andExpect(status().isOk())
                .andExpect(content().string(not(containsString("TOP 1"))));
        mvc.perform(get(path).param("order", "popular"))
                .andExpect(content().string(stringContainsInOrder("TOP 1", "Тест 4", "TOP 2", "Тест 3", "TOP 3", "Тест 2")))
                .andExpect(content().string(not(containsString("TOP 4"))));
        mvc.perform(get(path).param("order", "newest"))
                .andExpect(content().string(not(containsString("TOP 1"))))
                .andExpect(content().string(stringContainsInOrder("Тест 1", "Тест 2", "Тест 3", "Тест 4")));
        mvc.perform(get("/searchFishName").param("name", "Тест").param("order", "popular")
                        .param("page", "1").param("size", "2"))
                .andExpect(content().string(containsString("TOP 3")))
                .andExpect(content().string(not(containsString("TOP 1"))))
                .andExpect(content().string(containsString("/searchFishName?order=popular&amp;name=")));
    }

    @Test
    void onlyAdminCanEdit() throws Exception {
        var member = user("member").roles("USER");
        mvc.perform(get(DETAILS).with(member)).andExpect(content().string(not(containsString(EDIT))));
        mvc.perform(get(EDIT).with(member)).andExpect(status().isForbidden());
        mvc.perform(multipart(EDIT).with(member).with(csrf())).andExpect(status().isForbidden());
    }

    @Test
    void editsTextAndOptionallyReplacesPhoto() throws Exception {
        var admin = user("admin").roles("ADMIN");
        mvc.perform(get(DETAILS).with(admin)).andExpect(content().string(containsString(EDIT)));
        mvc.perform(get(EDIT).with(admin)).andExpect(status().isOk())
                .andExpect(content().string(containsString("old.jpg")))
                .andExpect(content().string(containsString("Бабушка")));
        mvc.perform(multipart(EDIT).with(admin).with(csrf()).param("name", "Платика")
                        .param("latinName", "Abramis brama").param("description", "Ново описание"))
                .andExpect(redirectedUrl(DETAILS)).andExpect(flash().attributeExists("editNotice"));
        var item = fish.findByUrlName("babushka").orElseThrow();
        org.junit.jupiter.api.Assertions.assertEquals("/imagesApp/fishList/old.jpg", item.getImageUrl());
        org.junit.jupiter.api.Assertions.assertEquals("Abramis brama", item.getLatinName());
        mvc.perform(multipart(EDIT).file("mainImage", new byte[]{1,2,3}).with(admin).with(csrf())
                        .param("name", "Шаран").param("description", "Променено описание"))
                .andExpect(model().attributeHasFieldErrors("fishForm", "mainImage"))
                .andExpect(content().string(containsString("old.jpg")));
        org.junit.jupiter.api.Assertions.assertEquals("Платика", item.getName());
        org.junit.jupiter.api.Assertions.assertEquals("Ново описание", item.getDescription());
    }

    @Test
    void savesValidPhotoAndRefreshesSeo() throws Exception {
        var bytes = new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(new java.awt.image.BufferedImage(8, 8, 1), "png", bytes);
        var kind = nevg.carpmap2.Service.SeoService.Kind.FISH;
        seo.get(kind, "babushka");
        mvc.perform(multipart(EDIT).file("mainImage", bytes.toByteArray()).with(user("admin").roles("ADMIN"))
                        .with(csrf()).param("name", "Бабушка").param("description", "Ново описание"))
                .andExpect(redirectedUrl(DETAILS));
        var image = fish.findByUrlName("babushka").orElseThrow().getImageUrl();
        org.junit.jupiter.api.Assertions.assertTrue(image.startsWith("/imagesApp/fishList/fish-"));
        org.junit.jupiter.api.Assertions.assertEquals("https://carpmap.bg" + image, seo.get(kind, "babushka").imageUrl());
    }
}
