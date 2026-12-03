package schedulebot.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.ZoneId;

@ConfigurationProperties(prefix = "urfu")
public record UrfuProperties(String apiUrl, int timeoutSeconds, ZoneId timeZone, int maxGroups) {

    public UrfuProperties {
        if (apiUrl == null || apiUrl.isBlank()) {
            throw new IllegalStateException("В application.yaml не указан адрес API urfu.api-url");
        }
        if (timeoutSeconds <= 0) {
            throw new IllegalStateException("Параметр urfu.timeout-seconds должен быть больше нуля");
        }
        if (timeZone == null) {
            throw new IllegalStateException("В application.yaml не указан часовой пояс urfu.time-zone");
        }
        if (maxGroups <= 0) {
            throw new IllegalStateException("Параметр urfu.max-groups должен быть больше нуля");
        }
    }
}