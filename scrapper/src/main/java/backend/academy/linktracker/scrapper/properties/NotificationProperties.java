package backend.academy.linktracker.scrapper.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties("app.notification")
public class NotificationProperties {

    private Transport transport = Transport.KAFKA;

    public enum Transport {
        KAFKA,
        HTTP
    }
}
