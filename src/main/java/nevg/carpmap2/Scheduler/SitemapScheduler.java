package nevg.carpmap2.Scheduler;

import nevg.carpmap2.Service.LinkStatisticsService;
import nevg.carpmap2.Service.LlmsService;
import nevg.carpmap2.Service.PublicPageCatalog;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import com.redfin.sitemapgenerator.ChangeFreq;
import com.redfin.sitemapgenerator.WebSitemapGenerator;
import com.redfin.sitemapgenerator.WebSitemapUrl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.ParseException;

@Component
public class SitemapScheduler {

    private static final Logger LOGGER = LoggerFactory.getLogger(SitemapScheduler.class);
    private final PublicPageCatalog catalog;
    private final LinkStatisticsService statistics;

    private final LlmsService llms;

    public SitemapScheduler(PublicPageCatalog catalog, LinkStatisticsService statistics, LlmsService llms) {
        this.llms = llms;
        this.catalog = catalog;
        this.statistics = statistics;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void initializeLinks() {
        statistics.initialize();
        llms.refresh(catalog.synchronize());
    }

//                @Scheduled(cron = "0 */1 * * * *")
    @Scheduled(cron = "0 0 */4 * * *")
    public void createSitemap() throws IOException, ParseException {
        writeSitemap(Path.of("sitemap"));
    }

    public void writeSitemap(Path folder) throws IOException, ParseException {
        var pages = catalog.synchronize();
        llms.refresh(pages);
        Files.createDirectories(folder);
        var generator = WebSitemapGenerator.builder(PublicPageCatalog.ORIGIN + "/", folder.toFile()).build();
        for (var page : pages) {
            generator.addUrl(new WebSitemapUrl.Options(PublicPageCatalog.ORIGIN + page.path())
                    .lastMod(page.modified().toString())
                    .changeFreq(page.monthly() ? ChangeFreq.MONTHLY : ChangeFreq.DAILY)
                    .priority(page.priority())
                    .build());
        }
        generator.write();
        LOGGER.info("UPDATE SITEMAP.XML SUCCESSFUL");
    }

}
