package schedulebot.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "telegram")
public record TelegramProperties(String botName, String token) {

    public TelegramProperties {
        if (botName == null || botName.isBlank()) {
            throw new IllegalStateException("В application.yaml не указано имя бота telegram.bot-name");
        }
        if (token == null || token.isBlank()) {
            throw new IllegalStateException("Не задана переменная окружения TELEGRAM_BOT_TOKEN с токеном бота");
        }
    }
}