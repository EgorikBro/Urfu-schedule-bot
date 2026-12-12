package schedulebot.bot;

import org.junit.jupiter.api.Test;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BotKeyboardTest {

    private final BotKeyboard keyboard = new BotKeyboard();

    @Test
    void buttonTextIsConvertedToCommand() {
        assertEquals(Optional.of("today"), keyboard.findCommand("Сегодня"));
        assertEquals(Optional.of("tomorrow"), keyboard.findCommand("Завтра"));
        assertEquals(Optional.of("week"), keyboard.findCommand("Неделя"));
        assertEquals(Optional.of("help"), keyboard.findCommand("Помощь"));
    }

    @Test
    void buttonTextIgnoresCaseAndSpaces() {
        assertEquals(Optional.of("today"), keyboard.findCommand("сегодня"));
        assertEquals(Optional.of("week"), keyboard.findCommand("НЕДЕЛЯ"));
        assertEquals(Optional.of("tomorrow"), keyboard.findCommand("  завтра  "));
    }

    @Test
    void otherTextIsNotButton() {
        assertTrue(keyboard.findCommand("/today").isEmpty());
        assertTrue(keyboard.findCommand("сегодня РИ-250901").isEmpty());
    }

    @Test
    void keyboardHasTwoRowsOfTwoButtons() {
        ReplyKeyboardMarkup markup = keyboard.create();

        assertEquals(2, markup.getKeyboard().size());
        assertEquals("Сегодня", markup.getKeyboard().get(0).get(0).getText());
        assertEquals("Помощь", markup.getKeyboard().get(1).get(1).getText());
    }
}