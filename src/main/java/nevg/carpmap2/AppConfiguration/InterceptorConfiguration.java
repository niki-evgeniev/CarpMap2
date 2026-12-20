package nevg.carpmap2.AppConfiguration;

import nevg.carpmap2.Interceptor.BannedUserInterceptor;
import nevg.carpmap2.Interceptor.LinkStatisticsInterceptor;
import nevg.carpmap2.Interceptor.SiteNoticeInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class InterceptorConfiguration implements WebMvcConfigurer {

    private final BannedUserInterceptor bannedUserInterceptor;
    private final LinkStatisticsInterceptor linkStatisticsInterceptor;
    private final SiteNoticeInterceptor siteNoticeInterceptor;

    public InterceptorConfiguration(BannedUserInterceptor bannedUserInterceptor, LinkStatisticsInterceptor linkStatisticsInterceptor, SiteNoticeInterceptor siteNoticeInterceptor) {
        this.bannedUserInterceptor = bannedUserInterceptor;
        this.linkStatisticsInterceptor = linkStatisticsInterceptor;
        this.siteNoticeInterceptor = siteNoticeInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(bannedUserInterceptor);
        registry.addInterceptor(linkStatisticsInterceptor);
        registry.addInterceptor(siteNoticeInterceptor);
        WebMvcConfigurer.super.addInterceptors(registry);
    }
}
