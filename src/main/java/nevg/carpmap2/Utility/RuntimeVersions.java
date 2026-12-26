package nevg.carpmap2.Utility;

import java.util.List;
import java.util.regex.Pattern;

public final class RuntimeVersions {
    private RuntimeVersions() {}

    public record Component(String name, String version) {}
    public record Group(String title, List<Component> components) {}

    public static final List<Group> GROUPS = List.of(
            new Group("Среда и сървър", List.of(
                    new Component("Java", System.getProperty("java.version")),
                    library("Apache Tomcat", "tomcat-embed-core", "org.apache.catalina.Server"),
                    library("Netty", "netty-common", "io.netty.util.Version"),
                    library("Reactor Core", "reactor-core", "reactor.core.publisher.Mono"),
                    library("OSHI", "oshi-core", "oshi.SystemInfo"))),
            new Group("Spring", List.of(
                    library("Spring Boot", "spring-boot", "org.springframework.boot.SpringApplication"),
                    library("Spring Framework", "spring-core", "org.springframework.core.SpringVersion"),
                    library("Spring Security", "spring-security-core", "org.springframework.security.core.Authentication"),
                    library("Spring Data JPA", "spring-data-jpa", "org.springframework.data.jpa.repository.JpaRepository"),
                    library("Spring WebFlux", "spring-webflux", "org.springframework.web.reactive.function.client.WebClient"))),
            new Group("Данни и библиотеки", List.of(
                    library("Hibernate ORM", "hibernate-core", "org.hibernate.Session"),
                    library("MySQL Connector/J", "mysql-connector-j", "com.mysql.cj.jdbc.Driver"),
                    library("Thymeleaf", "thymeleaf", "org.thymeleaf.TemplateEngine"),
                    library("ModelMapper", "modelmapper", "org.modelmapper.ModelMapper"),
                    library("SitemapGen4j", "sitemapgen4j", "com.redfin.sitemapgenerator.WebSitemapGenerator")))
    );

    // Both Gradle and Spring Boot nested JAR URLs contain the resolved artifact filename.
    private static Component library(String name, String artifact, String className) {
        var resource = RuntimeVersions.class.getResource("/" + className.replace('.', '/') + ".class");
        if (resource != null) {
            var match = Pattern.compile("/" + Pattern.quote(artifact) + "-([0-9][^/!]*)\\.jar!/")
                    .matcher(resource.toExternalForm());
            if (match.find()) return new Component(name, match.group(1));
        }
        return new Component(name, "Няма данни");
    }
}
