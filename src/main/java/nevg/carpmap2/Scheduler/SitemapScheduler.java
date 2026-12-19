package nevg.carpmap2.Scheduler;

import nevg.carpmap2.Models.Entity.FishList;
import nevg.carpmap2.Models.Entity.Reservoir;
import nevg.carpmap2.Models.Enums.ReservoirType;
import nevg.carpmap2.Repository.FishListRepository;
import nevg.carpmap2.Repository.ReservoirRepository;
import com.redfin.sitemapgenerator.ChangeFreq;
import com.redfin.sitemapgenerator.WebSitemapGenerator;
import com.redfin.sitemapgenerator.WebSitemapUrl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.File;
import java.net.MalformedURLException;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class SitemapScheduler {

    private final ReservoirRepository reservoirRepository;
    private final FishListRepository fishListRepository;
    private static final Logger LOGGER = LoggerFactory.getLogger(SitemapScheduler.class);

    public SitemapScheduler(ReservoirRepository reservoirRepository, FishListRepository fishListRepository) {
        this.reservoirRepository = reservoirRepository;
        this.fishListRepository = fishListRepository;
    }

    //            @Scheduled(cron = "0 */1 * * * *")
    @Scheduled(cron = "0 0 */12 * * *")
    public void createSitemap() throws MalformedURLException, ParseException {

        createFolderForSitemap();

        WebSitemapGenerator webSitemapGenerator = WebSitemapGenerator.
                builder("https://carpmap.bg/", new File("./sitemap")).build();
        String day = LocalDate.now().toString();

        WebSitemapUrl webSitemapUrlCarpMap = new WebSitemapUrl
                .Options("https://carpmap.bg/")
                .lastMod(day)
                .changeFreq(ChangeFreq.DAILY)
                .priority(1.0)
                .build();
        webSitemapGenerator.addUrl(webSitemapUrlCarpMap);
        WebSitemapUrl webSitemapUrlAnnounced = new WebSitemapUrl
                .Options("https://carpmap.bg/announced")
                .lastMod(LocalDate.of(2026, 5, 25).toString())
                .changeFreq(ChangeFreq.DAILY)
                .priority(1.0)
                .build();
        webSitemapGenerator.addUrl(webSitemapUrlAnnounced);

        WebSitemapUrl webSitemapUrlBlog = new WebSitemapUrl
                .Options("https://carpmap.bg/blog")
                .lastMod(LocalDate.of(2026, 5, 25).toString())
                .changeFreq(ChangeFreq.DAILY)
                .priority(1.0)
                .build();
        webSitemapGenerator.addUrl(webSitemapUrlBlog);

        WebSitemapUrl webSitemapUrlAbout = new WebSitemapUrl
                .Options("https://carpmap.bg/about")
                .lastMod(LocalDate.of(2026, 5, 25).toString())
                .changeFreq(ChangeFreq.DAILY)
                .priority(1.0)
                .build();
        webSitemapGenerator.addUrl(webSitemapUrlAbout);

        WebSitemapUrl webSitemapUrlContact = new WebSitemapUrl
                .Options("https://carpmap.bg/contact")
                .lastMod(LocalDate.of(2026, 5, 25).toString())
                .changeFreq(ChangeFreq.DAILY)
                .priority(1.0)
                .build();
        webSitemapGenerator.addUrl(webSitemapUrlContact);
        WebSitemapUrl webSitemapUrlReservoirs = new WebSitemapUrl
                .Options("https://carpmap.bg/reservoirs/reservoirsByType/reservoirs")
                .lastMod(day)
                .changeFreq(ChangeFreq.DAILY)
                .priority(1.0)
                .build();
        webSitemapGenerator.addUrl(webSitemapUrlReservoirs);

        WebSitemapUrl webSitemapUrlCountVisitors = new WebSitemapUrl
                .Options("https://carpmap.bg/reservoirs/reservoirsByType/countVisitors")
                .lastMod(day)
                .changeFreq(ChangeFreq.DAILY)
                .priority(0.8)
                .build();
        webSitemapGenerator.addUrl(webSitemapUrlCountVisitors);

        WebSitemapUrl webSitemapUrlCountry = new WebSitemapUrl
                .Options("https://carpmap.bg/reservoirs/reservoirsByType/private_reservoir")
                .lastMod(day)
                .changeFreq(ChangeFreq.DAILY)
                .priority(0.8)
                .build();
        webSitemapGenerator.addUrl(webSitemapUrlCountry);

        WebSitemapUrl webSitemapUrlFree = new WebSitemapUrl
                .Options("https://carpmap.bg/reservoirs/reservoirsByType/free_reservoir")
                .lastMod(day)
                .changeFreq(ChangeFreq.DAILY)
                .priority(0.8)
                .build();
        webSitemapGenerator.addUrl(webSitemapUrlFree);

        List<Reservoir> all = reservoirRepository.findAll();
        for (Reservoir reservoir : all) {
            WebSitemapUrl webSitemapUrlReservoir;
            if (reservoir.getReservoirType().equals(ReservoirType.ЧАСТЕН)) {
                String date = String.valueOf(reservoir.getModifiedDate());
                if (reservoir.getModifiedDate() == null) {
                    date = String.valueOf(reservoir.getCreateDate());
                }
                webSitemapUrlReservoir = new WebSitemapUrl
                        .Options("https://carpmap.bg/reservoirs/" + reservoir.getUrlName())
                        .lastMod(date)
                        .changeFreq(ChangeFreq.DAILY)
                        .priority(1.0)
                        .build();
            } else {
                webSitemapUrlReservoir = new WebSitemapUrl
                        .Options("https://carpmap.bg/reservoirs/" + reservoir.getUrlName())
                        .lastMod(day)
                        .changeFreq(ChangeFreq.DAILY)
                        .priority(1.0)
                        .build();
            }
            webSitemapGenerator.addUrl(webSitemapUrlReservoir);
        }

        WebSitemapUrl webSitemapUrlInformation = new WebSitemapUrl
                .Options("https://carpmap.bg/info")
                .lastMod(day)
                .changeFreq(ChangeFreq.DAILY)
                .priority(1.0)
                .build();
        webSitemapGenerator.addUrl(webSitemapUrlInformation);

        List<FishList> allFishList = fishListRepository.findAll();
        for (FishList fishList : allFishList) {
            LocalDateTime addedOnDate = fishList.getAddedOnDate();
            String addedDate = addedOnDate.toString();
            WebSitemapUrl webSitemapUrlFishList = new WebSitemapUrl
                    .Options("https://carpmap.bg/fish-list-type/" + fishList.getUrlName())
                    .lastMod(addedDate)
                    .changeFreq(ChangeFreq.DAILY)
                    .priority(1.0)
                    .build();
            webSitemapGenerator.addUrl(webSitemapUrlFishList);
        }

        //  ***************      regulations ***************
        LocalDate time =
                LocalDate.parse(day = LocalDate.of(2026, 5, 1).toString());
        WebSitemapUrl webSitemapUrlBan2026 = new WebSitemapUrl
                .Options("https://carpmap.bg/fishing/zabrana-za-ribolov-2026")
                .lastMod(day)
                .changeFreq(ChangeFreq.MONTHLY)
                .priority(0.9)
                .build();
        webSitemapGenerator.addUrl(webSitemapUrlBan2026);

        WebSitemapUrl webSitemapUrlNightFishing2026 = new WebSitemapUrl
                .Options("https://carpmap.bg/fishing/noshten-ribolov-2026")
                .lastMod(day)
                .changeFreq(ChangeFreq.MONTHLY)
                .priority(0.9)
                .build();
        webSitemapGenerator.addUrl(webSitemapUrlNightFishing2026);
        // ***************  regulations END ***************

        // *************** Policy ***************
        WebSitemapUrl webSitemapUrlCookiePolicy = new WebSitemapUrl
                .Options("https://carpmap.bg/cookie-policy")
                .lastMod(day)
                .changeFreq(ChangeFreq.MONTHLY)
                .priority(0.8)
                .build();
        webSitemapGenerator.addUrl(webSitemapUrlCookiePolicy);
        WebSitemapUrl webSitemapUrlPrivacyPolicy = new WebSitemapUrl
                .Options("https://carpmap.bg/privacy-policy")
                .lastMod(day)
                .changeFreq(ChangeFreq.MONTHLY)
                .priority(0.8)
                .build();
        webSitemapGenerator.addUrl(webSitemapUrlPrivacyPolicy);
        WebSitemapUrl webSitemapUrlSiteMap = new WebSitemapUrl
                .Options("https://carpmap.bg/site-map")
                .lastMod(day)
                .changeFreq(ChangeFreq.MONTHLY)
                .priority(0.8)
                .build();
        webSitemapGenerator.addUrl(webSitemapUrlSiteMap);
        WebSitemapUrl webSitemapUrlTermsAndConditions = new WebSitemapUrl
                .Options("https://carpmap.bg/terms-and-conditions")
                .lastMod(day)
                .changeFreq(ChangeFreq.MONTHLY)
                .priority(0.8)
                .build();
        webSitemapGenerator.addUrl(webSitemapUrlTermsAndConditions);
        // *************** Policy END ***************

        webSitemapGenerator.write();
        LOGGER.info("UPDATE SITEMAP.XML SUCCESSFUL");
    }

    private static void createFolderForSitemap() {
        String folder = "./sitemap";
        File sitemapDir = new File(folder);
        if (!sitemapDir.exists()) {
            boolean created = sitemapDir.mkdirs();
            if (created) {
                LOGGER.info("Sitemap folder created: {}", folder);
            } else {
                LOGGER.info("Failed to create sitemap folder: {}", folder);
            }
        }
    }

}
