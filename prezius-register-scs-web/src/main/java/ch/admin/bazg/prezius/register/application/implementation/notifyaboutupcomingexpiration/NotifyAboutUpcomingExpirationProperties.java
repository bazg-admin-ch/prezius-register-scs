package ch.admin.bazg.prezius.register.application.implementation.notifyaboutupcomingexpiration;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "prezius.expiration")
@Getter
@Setter
class NotifyAboutUpcomingExpirationProperties {

    private int expirationWarningDays = 90;
}
