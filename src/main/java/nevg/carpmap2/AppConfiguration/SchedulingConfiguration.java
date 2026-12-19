package nevg.carpmap2.AppConfiguration;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "carpmap2.scheduling", havingValue = "true")
public class SchedulingConfiguration {
}