package schedulebot.bot;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Component
public class BotKeyboard {

    private static final String TODAY = "Сегодня";
    private static final String TOMORROW = "Завтра";
    private static final String WEEK = "Неделя";
    private static final String HELP = "Помощь";

    // Ключи в нижнем регистре, чтобы «сегодня» и «СЕГОДНЯ», написанные вручную, работали как кнопка
    private final Map<String, String> commandsByButton = Map.of(
            TODAY.toLowerCase(Locale.ROOT), "today",
            TOMORROW.toLowerCase(Locale.ROOT), "tomorrow",
            WEEK.toLowerCase(Locale.ROOT), "week",
            HELP.toLowerCase(Locale.ROOT), "help");

    public ReplyKeyboardMarkup create() {
        KeyboardRow firstRow = new KeyboardRow();
        firstRow.add(TODAY);
        firstRow.add(TOMORROW);
        KeyboardRow secondRow = new KeyboardRow();
        secondRow.add(WEEK);
        secondRow.add(HELP);
        ReplyKeyboardMarkup markup = new ReplyKeyboardMarkup(List.of(firstRow, secondRow));
        markup.setResizeKeyboard(true);
        return markup;
    }

    public Optional<String> findCommand(String text) {
        return Optional.ofNullable(commandsByButton.get(text.trim().toLowerCase(Locale.ROOT)));
    }
}
