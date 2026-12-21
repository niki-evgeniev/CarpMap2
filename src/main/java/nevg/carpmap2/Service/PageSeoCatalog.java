package nevg.carpmap2.Service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;

public final class PageSeoCatalog {
    private PageSeoCatalog() {}
    public record Page(String slug, String path, String template, String name, String title, String description, String keywords, String imageUrl) {
        public SeoService.Seo defaults() { return new SeoService.Seo(title, description, keywords, imageUrl, false, null); }
    }
    public static final List<Page> PAGES = List.of(
            new Page("home", "/", "index", "Начало", "Язовирите в България - Carpmap.bg", "Всички язовири и водоеми в България", "website", "https://carpmap.bg/images/seo/vpu9kh8vrmrwhpr8wi2x.jpg"),
            new Page("about", "/about", "about", "За нас", "За нас - Carpmap.bg", "Информация за нас Carpmap.bg", "website", "https://carpmap.bg/images/seo/vg3rri1sgcscizpy1wia.jpg"),
            new Page("contact", "/contact", "contact", "Контакти", "Контакти - Carpmap.bg", "Контакти с нашия екип", "website", "https://carpmap.bg/images/seo/iuwtmtr9h1zxdvulcd8o.jpg"),
            new Page("blog", "/blog", "blog", "Блог", "Блог - Carpmap.bg", "Нашия Блог. Тук ще намерите нашите излети на язовири от Carpoholics", "website", "https://carpmap.bg/images/seo/apflstxyrmvayqmm3d4d.jpg"),
            new Page("announced", "/announced", "announced", "Обяви", "Обяви - Carpmap.bg", "Обяви за риболов в CarpMap.bg. Страницата е в процес на разработка.", "website", "https://carpmap.bg/images/seo/p39fszwndstrcyovmpxk.jpg"),
            new Page("info", "/info", "information", "Ниво и обем", "Състояние и нива на водата в язовирите - Carpmap.bg", "Актуален списък на язовирите с информация за ниво на водата, наличен и максимален обем, санитарен обем и снимка. Разгледайте детайлни данни за всеки водоем.", "язовири, информация за язовири, водоеми, състоянието на язовирите, наличен обем вода, състояние нивата на вода на язовирите, ниво на водата на язовирите, налична вода в язовирите", "https://carpmap.bg/images/seo/p39fszwndstrcyovmpxk.jpg"),
            new Page("reservoirs-all", "/reservoirs/reservoirsByType/reservoirs", "reservoirs", "Всички язовири", "Язовири и водоеми в България - Carpmap.bg", "Намерете информация за всички язовири и водоеми в България. Вижте снимки, видове риба, локации и други полезни детайли.", "язовири, информация за язовири, срещани язовири в българия, частни и държавни язовири,", "https://carpmap.bg/images/seo/p39fszwndstrcyovmpxk.jpg"),
            new Page("reservoirs-popular", "/reservoirs/reservoirsByType/countVisitors", "reservoirs", "Най-посещавани язовири", "Най-посещавани язовири в България - Carpmap.bg", "Най-посещавани язовири в България. Информация за водоемите, снимки, видове риба и локации.", "язовири, информация за язовири, срещани язовири в българия, частни и държавни язовири,", "https://carpmap.bg/images/seo/p39fszwndstrcyovmpxk.jpg"),
            new Page("reservoirs-private", "/reservoirs/reservoirsByType/private_reservoir", "reservoirs", "Частни язовири", "Частни язовири в България - Carpmap.bg", "Частни язовири в България. Информация за водоемите, снимки, видове риба и локации.", "язовири, информация за язовири, срещани язовири в българия, частни и държавни язовири,", "https://carpmap.bg/images/seo/p39fszwndstrcyovmpxk.jpg"),
            new Page("reservoirs-free", "/reservoirs/reservoirsByType/free_reservoir", "reservoirs", "Държавни язовири", "Държавни язовири в България - Carpmap.bg", "Държавни язовири в България. Информация за водоемите, снимки, видове риба и локации.", "язовири, информация за язовири, срещани язовири в българия, частни и държавни язовири,", "https://carpmap.bg/images/seo/p39fszwndstrcyovmpxk.jpg"),
            new Page("fish-list", "/fish-list-type/fishing-type", "fish", "Видове риби", "Видове Риби в България - Carpmap.bg", "Всички видове риби България. Намерете информация и снимки за видовете риби в България", "риба, информация за риба, срещани риби в българия, видове риби,", "https://carpmap.bg/imagesApp/fishList/niki.evgeniev/064dde06-7607-4dfa-8c78-169a7f2372ae.jpg"),
            new Page("cookie-policy", "/cookie-policy", "policy/cookiePolicy2", "Политика за бисквитки", "Политика за бисквитки - Carpmap.bg", "Политика за бисквитки на Carpmap.bg - информация за необходими и аналитични бисквитки, Google Analytics, Cloudflare и управление на съгласие.", "", "https://carpmap.bg/images/seo/p39fszwndstrcyovmpxk.jpg"),
            new Page("privacy-policy", "/privacy-policy", "policy/privacyPolicy2", "Политика за поверителност", "Политика за поверителност - Carpmap.bg", "Политика за поверителност на Carpmap.bg - информация за обработване на лични данни, права на потребителите, Google Analytics, Cloudflare и контакт.", "", "https://carpmap.bg/images/seo/p39fszwndstrcyovmpxk.jpg"),
            new Page("site-map", "/site-map", "policy/siteMap", "Карта на сайта", "Карта на сайта - Carpmap.bg", "Карта на сайта Carpmap.bg - основни страници, водоеми, риби, риболов, информация и правни страници.", "", "https://carpmap.bg/images/seo/p39fszwndstrcyovmpxk.jpg"),
            new Page("terms-and-conditions", "/terms-and-conditions", "policy/termsAndConditions", "Правила и условия", "Правила и условия - Carpmap.bg", "Правила и условия за използване на Carpmap.bg - информация за условията за достъп, съдържание, отговорност, външни връзки и права.", "", "https://carpmap.bg/images/seo/p39fszwndstrcyovmpxk.jpg"),
            new Page("night-fishing", "/fishing/noshten-ribolov-2026", "regulations/nightFishing", "Нощен риболов 2026", "Нощен риболов 2026 в България – разрешени водоеми | CarpMap.bg", "Нощен риболов през 2026 г. в България – периоди, разрешени часове и списък на водоемите по области, в които е разрешен любителският риболов през нощта.", "нощен риболов 2026, разрешен нощен риболов, водоеми за нощен риболов, нощен риболов България, ИАРА нощен риболов 2026", "https://carpmap.bg/images/seo/vpu9kh8vrmrwhpr8wi2x.jpg"),
            new Page("fishing-ban", "/fishing/zabrana-za-ribolov-2026", "regulations/banFishing2026", "Забрана за риболов 2026", "Забрана за риболов 2026 в България - CarpMap.bg", "Забрана за риболов през 2026 г. в България – периоди, разрешени водоеми по области и важна информация за любителския риболов.", "забрана за риболов 2026, риболовна забрана 2026, забрана риболов България, ИАРА забрана 2026, разрешени водоеми по време на забраната", "https://carpmap.bg/images/seo/vpu9kh8vrmrwhpr8wi2x.jpg"),
            new Page("donate", "/donate", "cryptoDonate", "Подкрепи проекта", "Donate - Carpmap.bg", "Подкрепете развитието на проекта CarpMap.bg.", "website", "https://carpmap.bg/images/seo/p39fszwndstrcyovmpxk.jpg")
    );
    public static Page bySlug(String slug) {
        return PAGES.stream().filter(page -> page.slug().equals(slug)).findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    public static Optional<Page> byPath(String path, String template) {
        return PAGES.stream().filter(page -> page.path().equals(path) && page.template().equals(template)).findFirst();
    }
}