package schedulebot.bot;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import schedulebot.command.CommandDispatcher;
import schedulebot.config.TelegramProperties;
import schedulebot.exception.ScheduleApiException;

import java.util.ArrayList;
import java.util.List;

@Component
public class ScheduleBot implements SpringLongPollingBot, LongPollingSingleThreadUpdateConsumer {

    private static final Logger log = LoggerFactory.getLogger(ScheduleBot.class);
    private static final int MAX_MESSAGE_LENGTH = 4096;

    private final TelegramProperties properties;
    private final TelegramClient telegramClient;
    private final CommandDispatcher dispatcher;
    private final BotKeyboard keyboard;

    public ScheduleBot(TelegramProperties properties, TelegramClient telegramClient,
                       CommandDispatcher dispatcher, BotKeyboard keyboard) {
        this.properties = properties;
        this.telegramClient = telegramClient;
        this.dispatcher = dispatcher;
        this.keyboard = keyboard;
        log.info("Бот @{} запускается", properties.botName());
    }

    @Override
    public String getBotToken() {
        return properties.token();
    }

    @Override
    public LongPollingUpdateConsumer getUpdatesConsumer() {
        return this;
    }

    @Override
    public void consume(Update update) {
        if (!update.hasMessage()) {
            return;
        }
        Message message = update.getMessage();
        long chatId = message.getChatId();
        String reply;
        if (message.hasText()) {
            reply = createReply(chatId, message.getText());
        } else {
            reply = "Я понимаю только текстовые команды. Список команд: /help";
        }
        send(chatId, reply);
    }

    // Любая ошибка превращается в сообщение пользователю, чтобы бот продолжал работать
    private String createReply(long chatId, String text) {
        try {
            return dispatcher.handle(chatId, text);
        } catch (ScheduleApiException e) {
            log.warn("Ошибка API расписания: {}", e.getMessage(), e);
            return e.getMessage();
        } catch (RuntimeException e) {
            log.error("Ошибка при обработке сообщения «{}»", text, e);
            return "Произошла внутренняя ошибка. Попробуйте ещё раз позже";
        }
    }

    private void send(long chatId, String text) {
        for (String part : splitMessage(text)) {
            SendMessage message = SendMessage.builder()
                    .chatId(chatId)
                    .text(part)
                    .replyMarkup(keyboard.create())
                    .build();
            try {
                telegramClient.execute(message);
            } catch (TelegramApiException e) {
                log.error("Не удалось отправить сообщение в чат {}", chatId, e);
                return;
            }
        }
    }

    // Telegram не принимает сообщения длиннее 4096 символов, поэтому длинный ответ делится по строкам
    private List<String> splitMessage(String text) {
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String line : text.split("\n")) {
            if (current.length() + line.length() + 1 > MAX_MESSAGE_LENGTH && !current.isEmpty()) {
                parts.add(current.toString());
                current.setLength(0);
            }
            current.append(line).append("\n");
        }
        if (!current.isEmpty()) {
            parts.add(current.toString());
        }
        return parts;
    }
}
