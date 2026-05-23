package backend.academy.linktracker.scrapper.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.scrapper")
public class ScrapperProperties {
    private long checkIntervalMs = 60000; // интервал опроса по умолчанию
    private String botBaseUrl;            // URL бота для отправки уведомлений
}
