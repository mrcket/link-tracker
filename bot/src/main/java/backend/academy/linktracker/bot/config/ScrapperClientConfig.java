package backend.academy.linktracker.bot.config;

import backend.academy.linktracker.bot.properties.ScrapperProperties;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Configuration
public class ScrapperClientConfig {

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder, ScrapperProperties scrapperProperties) {
        return builder
            .connectTimeout(Duration.ofMillis(scrapperProperties.getConnectTimeoutMs()))
            .readTimeout(Duration.ofMillis(scrapperProperties.getReadTimeoutMs()))
            .build();
    }
}
