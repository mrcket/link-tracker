package backend.academy.linktracker.bot.properties;

import jakarta.validation.constraints.NotBlank;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;


@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
@Validated
@ConfigurationProperties(prefix = "app.scrapper")
public class ScrapperProperties {
    @NotBlank
    private String baseUrl;
    private int connectTimeoutMs = 5000;
    private int readTimeoutMs = 10000;
}
