package nevg.carpmap2;


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
        "carpmap2.reservoir-image-dir=${java.io.tmpdir}/carpmap-test-${random.uuid}",
        "spring.datasource.url=jdbc:h2:mem:countrycatalog;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop", "carpmap2.database-initialization=false", "carpmap2.scheduling=false"
})
@Transactional
class CountryCatalogIntegrationTest {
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

    @Autowired nevg.carpmap2.Repository.CountryRepository countries;
    @Autowired nevg.carpmap2.Repository.ReservoirRepository reservoirs;

    @Autowired nevg.carpmap2.Repository.FishRepository fish;

    @Test
    void editShowsCoverAndReplacesItOnlyWithUpload() throws Exception {
        var admin = user("admin").roles("ADMIN", "MODERATOR");
        var country = new nevg.carpmap2.Models.Entity.Country();
        country.setCountry("България");
        country.setCountryCode("BG");
        countries.save(country);
        var carp = new nevg.carpmap2.Models.Entity.Fish();
        carp.setFishName("Шаран");
        fish.save(carp);
        var lake = new nevg.carpmap2.Models.Entity.Reservoir();
        lake.setName("Искър");
        lake.setUrlName("iskar");
        lake.setCity("София");
        lake.setCountry(country);
        lake.setFish(new java.util.ArrayList<>(java.util.List.of(carp)));
        lake.setMainUrlFromDisk("/imagesApp/reservoirs/iskar/old.jpg");
        reservoirs.saveAndFlush(lake);
        String path = "/reservoirs/reservoirsEdit/" + lake.getId();
        mvc.perform(get(path).with(admin))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Нова главна снимка")))
                .andExpect(content().string(containsString("iskar/old.jpg")))
                .andExpect(content().string(containsString("Шаран")));
        mvc.perform(post(path).with(admin).with(csrf()).param("latitude", "91"))
                .andExpect(content().string(containsString("Въведете число от −90 до 90.")))
                .andExpect(content().string(containsString("iskar/old.jpg")));
        String facebook = "https://www.facebook.com/example.lake";
        var saved = mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart(path)
                        .param("facebookGroup", facebook)
                        .with(admin).with(csrf()).param("id", "999999").param("mainUrlFromDisk", "other.jpg")
                        .param("city", "Самоков").param("name", "Искър").param("country", "България")
                        .param("latitude", "42,5").param("reservoirType", "СВОБОДЕН").param("fishName", "Шаран")
                        .param("information", "Информация").param("description", "Описание"))
                .andExpect(redirectedUrl("/reservoirs/iskar"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("editNotice")).andReturn();
        org.junit.jupiter.api.Assertions.assertEquals(facebook, lake.getFacebookGroup());
        mvc.perform(get(saved.getResponse().getRedirectedUrl()).with(admin).flashAttrs(saved.getFlashMap()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(facebook)))
                .andExpect(content().string(containsString("Промените са запазени успешно.")));
        org.junit.jupiter.api.Assertions.assertEquals("42.5", lake.getLatitude());
        org.junit.jupiter.api.Assertions.assertEquals("/imagesApp/reservoirs/iskar/old.jpg", lake.getMainUrlFromDisk());

        lake.setUrlName("hermes-periș");
        lake.setName("Hermes Periș");
        reservoirs.saveAndFlush(lake);
        String encoded = "/reservoirs/hermes-peri%C8%99";
        mvc.perform(get("/reservoirs/" + lake.getId()).with(admin))
                .andExpect(status().isMovedPermanently())
                .andExpect(redirectedUrl(encoded));
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart(path)
                        .with(admin).with(csrf()).param("facebookGroup", facebook + "/new")
                        .param("city", "Самоков").param("name", "Hermes Periș").param("country", "България")
                        .param("reservoirType", "СВОБОДЕН").param("fishName", "Шаран")
                        .param("information", "Информация").param("description", "Описание"))
                .andExpect(status().isSeeOther())
                .andExpect(redirectedUrl(encoded))
                .andExpect(flash().attributeExists("editNotice"));
        mvc.perform(get(java.net.URI.create(encoded)).with(admin))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(facebook + "/new")));
        lake.setUrlName("iskar");
        lake.setName("Искър");

        var bytes = new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(new java.awt.image.BufferedImage(8, 8, java.awt.image.BufferedImage.TYPE_INT_RGB), "jpg", bytes);
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart(path)
                        .file("mainImage", bytes.toByteArray()).with(admin).with(csrf())
                        .param("city", "Самоков").param("name", "Искър").param("country", "България")
                        .param("reservoirType", "СВОБОДЕН").param("fishName", "Шаран")
                        .param("information", "Информация").param("description", "Описание"))
                .andExpect(redirectedUrl("/reservoirs/iskar"))
                .andExpect(flash().attributeExists("editNotice"));
        org.junit.jupiter.api.Assertions.assertTrue(lake.getMainUrlFromDisk().startsWith("/imagesApp/reservoirs/main-" + lake.getId() + "/cover-"));
    }

    @Test
    void galleryRendersUploadLimitAndRedirectsMissingFiles() throws Exception {
        var admin = user("admin").roles("ADMIN", "MODERATOR");
        var lake = new nevg.carpmap2.Models.Entity.Reservoir();
        lake.setName("Галерия");
        lake.setUrlName("gallery-test");
        lake.setCity("София");
        reservoirs.saveAndFlush(lake);
        String path = "/reservoirs/gallery/" + lake.getId();
        mvc.perform(get(path).with(admin))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("data-limit=\"4\"")))
                .andExpect(content().string(containsString("Все още няма качени снимки.")));
        mvc.perform(post("/reservoirs/gallery/upload-pictures/" + lake.getId()).with(admin).with(csrf()))
                .andExpect(redirectedUrl(path)).andExpect(flash().attribute("fileNotFound", true));
        mvc.perform(get(path).with(admin).flashAttr("fileNotFound", true))
                .andExpect(content().string(containsString("Изберете ги отново")));
    }

    @Test
    void reservoirFormShowsBulgarianErrorsAndPreservesDate() throws Exception {
        mvc.perform(post("/reservoirs/add/reservoirAdd").with(user("mod").roles("MODERATOR")).with(csrf())
                        .param("city", "   ").param("name", "Тест").param("country", "Липсва")
                        .param("latitude", "90.1").param("longitude", "текст")
                        .param("iFrameMap", "невалиден").param("createDate", "2020-05-01T10:12"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("reservoirsAddDTO", "city", "country", "latitude",
                        "longitude", "iFrameMap", "reservoirType", "fishName", "information", "description"))
                .andExpect(content().string(containsString("Водоемът не беше добавен.")))
                .andExpect(content().string(containsString("Въведете число от −90 до 90.")))
                .andExpect(content().string(containsString("Изберете тип водоем.")))
                .andExpect(content().string(containsString("Изберете поне един вид риба.")))
                .andExpect(content().string(containsString("2020-05-01T10:12")));
    }

    @Test
    void editKeepsReservoirAndRejectsDuplicateCodes() throws Exception {
        String path = "/admin/countries";
        var admin = user("admin").roles("ADMIN");
        var germany = new nevg.carpmap2.Models.Entity.Country();
        germany.setCountry("Germany");
        germany.setCountryCode("GN");
        countries.save(germany);
        var id = germany.getId().toString();
        var lake = new nevg.carpmap2.Models.Entity.Reservoir();
        lake.setName("Test lake");
        lake.setUrlName("test-lake");
        lake.setCity("Test");
        lake.setCountry(germany);
        reservoirs.saveAndFlush(lake);

        mvc.perform(get(path).with(admin).param("edit", id))
                .andExpect(model().attribute("name", "Germany")).andExpect(model().attribute("code", "GN"))
                .andExpect(content().string(containsString("Запази")));
        mvc.perform(post(path).with(user("mod").roles("MODERATOR")).with(csrf())
                .param("edit", id).param("name", "Germany").param("code", "DE")).andExpect(status().isForbidden());
        mvc.perform(post(path).with(admin).with(csrf()).param("name", "Румъния").param("code", "RO"))
                .andExpect(status().is3xxRedirection());
        mvc.perform(post(path).with(admin).with(csrf()).param("edit", id).param("name", "Germany").param("code", "ro"))
                .andExpect(model().attributeExists("errorMessage")).andExpect(model().attribute("edit", germany.getId()));
        mvc.perform(post(path).with(admin).with(csrf()).param("edit", id).param("name", "Germany").param("code", "de"))
                .andExpect(redirectedUrl(path));
        mvc.perform(post(path).with(admin).with(csrf()).param("edit", id).param("name", "Германия").param("code", "DE"))
                .andExpect(redirectedUrl(path));
        mvc.perform(get("/reservoirs/reservoirsByType/reservoirs?country=DE"))
                .andExpect(model().attribute("countryName", "Германия"))
                .andExpect(content().string(containsString("Test lake")));
        org.junit.jupiter.api.Assertions.assertEquals(2L, countries.count());
    }

    @Test
    void adminAddsCountryAndCatalogFiltersBeforePaging() throws Exception {
        String path = "/admin/countries";
        var admin = user("admin").roles("ADMIN");
        mvc.perform(get(path).with(user("mod").roles("MODERATOR"))).andExpect(status().isForbidden());
        mvc.perform(get(path).with(admin)).andExpect(content().string(containsString("Add Country")));
        mvc.perform(post(path).with(admin).with(csrf()).param("name", "Румъния").param("code", "ro"))
                .andExpect(redirectedUrl(path));
        mvc.perform(post(path).with(admin).with(csrf()).param("name", "Romania").param("code", "RO"))
                .andExpect(model().attributeExists("errorMessage"));
        mvc.perform(get("/reservoirs/add/reservoirAdd").with(user("mod").roles("MODERATOR")))
                .andExpect(content().string(containsString("Румъния")));
        mvc.perform(get("/reservoirs/reservoirsByType/reservoirs"))
                .andExpect(content().string(not(containsString("value=\"RO\""))));
        var bg = new nevg.carpmap2.Models.Entity.Country();
        bg.setCountry("България");
        bg.setCountryCode("BG");
        countries.save(bg);
        var ro = countries.findByCountry("Румъния").orElseThrow();
        String base = "/reservoirs/reservoirsByType/";
        for (int i = 0; i < 12; i++) {
            var lake = new nevg.carpmap2.Models.Entity.Reservoir();
            lake.setCity("Test");
            lake.setCountry(i == 0 ? bg : ro);
            lake.setName("Lake-" + i);
            lake.setUrlName("lake-" + i);
            lake.setCountVisitors(i);
            lake.setReservoirType(i == 11 ? nevg.carpmap2.Models.Enums.ReservoirType.СВОБОДЕН
                    : nevg.carpmap2.Models.Enums.ReservoirType.ЧАСТЕН);
            reservoirs.save(lake);
        }
        mvc.perform(get(base + "reservoirs")).andExpect(status().isOk())
                .andExpect(model().attribute("countryCode", "BG"))
                .andExpect(content().string(containsString("Lake-0")))
                .andExpect(content().string(not(containsString("Lake-1"))));
        mvc.perform(get(base + "private_reservoir?country=RO&reservoir=Lake"))
                .andExpect(content().string(containsString("country=RO&amp;reservoir=Lake&amp;page=1")))
                .andExpect(content().string(not(containsString("Lake-0"))));
        mvc.perform(get(base + "private_reservoir?country=RO&reservoir=Lake&page=1"))
                .andExpect(content().string(containsString("Lake-9")));
        mvc.perform(get(base + "reservoirs?country=RO&reservoir=Lake-0"))
                .andExpect(content().string(containsString("Не са открити резултати.")));
        mvc.perform(get(base + "free_reservoir?country=RO"))
                .andExpect(content().string(containsString("Lake-11")));
        mvc.perform(get(base + "countVisitors?country=ALL"))
                .andExpect(content().string(stringContainsInOrder("Lake-11", "Lake-10")));
    }
}
