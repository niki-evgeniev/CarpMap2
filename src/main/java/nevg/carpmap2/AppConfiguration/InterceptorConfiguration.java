package nevg.carpmap2.AppConfiguration;

import nevg.carpmap2.Interceptor.BannedUserInterceptor;
import nevg.carpmap2.Interceptor.LinkStatisticsInterceptor;
import nevg.carpmap2.Interceptor.SiteNoticeInterceptor;
import nevg.carpmap2.Interceptor.SeoInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class InterceptorConfiguration implements WebMvcConfigurer {

    private final BannedUserInterceptor bannedUserInterceptor;
    private final LinkStatisticsInterceptor linkStatisticsInterceptor;
    private final SiteNoticeInterceptor siteNoticeInterceptor;
    private final SeoInterceptor seoInterceptor;

    public InterceptorConfiguration(BannedUserInterceptor bannedUserInterceptor, LinkStatisticsInterceptor linkStatisticsInterceptor, SiteNoticeInterceptor siteNoticeInterceptor, SeoInterceptor seoInterceptor) {
        this.bannedUserInterceptor = bannedUserInterceptor;
        this.linkStatisticsInterceptor = linkStatisticsInterceptor;
        this.siteNoticeInterceptor = siteNoticeInterceptor;
        this.seoInterceptor = seoInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(bannedUserInterceptor);
        registry.addInterceptor(linkStatisticsInterceptor);
        registry.addInterceptor(siteNoticeInterceptor);
        registry.addInterceptor(seoInterceptor);
        WebMvcConfigurer.super.addInterceptors(registry);
    }
}
