package nevg.carpmap2.AppConfiguration;

import nevg.carpmap2.Interceptor.BannedUserInterceptor;
import nevg.carpmap2.Interceptor.LinkStatisticsInterceptor;
import nevg.carpmap2.Interceptor.SiteNoticeInterceptor;
import nevg.carpmap2.Interceptor.SeoInterceptor;
import nevg.carpmap2.Interceptor.PollInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class InterceptorConfiguration implements WebMvcConfigurer {

    private final BannedUserInterceptor bannedUserInterceptor;
    private final LinkStatisticsInterceptor linkStatisticsInterceptor;
    private final SiteNoticeInterceptor siteNoticeInterceptor;
    private final SeoInterceptor seoInterceptor;
    private final PollInterceptor pollInterceptor;

    public InterceptorConfiguration(BannedUserInterceptor bannedUserInterceptor, LinkStatisticsInterceptor linkStatisticsInterceptor, SiteNoticeInterceptor siteNoticeInterceptor, SeoInterceptor seoInterceptor, PollInterceptor pollInterceptor) {
        this.bannedUserInterceptor = bannedUserInterceptor;
        this.linkStatisticsInterceptor = linkStatisticsInterceptor;
        this.siteNoticeInterceptor = siteNoticeInterceptor;
        this.seoInterceptor = seoInterceptor;
        this.pollInterceptor = pollInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(bannedUserInterceptor);
        registry.addInterceptor(linkStatisticsInterceptor);
        registry.addInterceptor(siteNoticeInterceptor);
        registry.addInterceptor(seoInterceptor);
        registry.addInterceptor(pollInterceptor);
        WebMvcConfigurer.super.addInterceptors(registry);
    }
}
