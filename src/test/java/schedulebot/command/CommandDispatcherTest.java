package schedulebot.command;

import org.junit.jupiter.api.Test;
import schedulebot.bot.BotKeyboard;
import schedulebot.exception.CommandException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandDispatcherTest {

    private final BotKeyboard keyboard = new BotKeyboard();

    @Test
    void helpListsCommandsSortedByName() {
        CommandDispatcher dispatcher = createDispatcher(
                new FakeCommand("week"), new FakeCommand("find_group"), new FakeCommand("today"));

        String help = dispatcher.handle(1, "/help");

        int findGroup = help.indexOf("/find_group");
        int today = help.indexOf("/today");
        int week = help.indexOf("/week");
        assertTrue(findGroup >= 0 && findGroup < today && today < week, help);
    }

    @Test
    void helpDoesNotDependOnBeanOrder() {
        CommandDispatcher first = createDispatcher(new FakeCommand("week"), new FakeCommand("today"));
        CommandDispatcher second = createDispatcher(new FakeCommand("today"), new FakeCommand("week"));

        assertEquals(first.handle(1, "/help"), second.handle(1, "/help"));
    }

    @Test
    void duplicateCommandNamesAreRejected() {
        assertThrows(IllegalStateException.class,
                () -> createDispatcher(new FakeCommand("today"), new FakeCommand("today")));
    }

    @Test
    void commandReceivesArgument() {
        CommandDispatcher dispatcher = createDispatcher(new FakeCommand("today"));

        assertEquals("today: РИ-250901", dispatcher.handle(1, "/today РИ-250901"));
    }

    @Test
    void commandNameIgnoresSlashCaseAndBotName() {
        CommandDispatcher dispatcher = createDispatcher(new FakeCommand("today"));

        assertEquals("today: ", dispatcher.handle(1, "today"));
        assertEquals("today: ", dispatcher.handle(1, "/TODAY"));
        assertEquals("today: ", dispatcher.handle(1, "/today@urfu_bot"));
    }

    @Test
    void buttonTextWorksInAnyCase() {
        CommandDispatcher dispatcher = createDispatcher(new FakeCommand("today"), new FakeCommand("week"));

        assertEquals("today: ", dispatcher.handle(1, "Сегодня"));
        assertEquals("today: ", dispatcher.handle(1, "сегодня"));
        assertEquals("week: ", dispatcher.handle(1, "  НЕДЕЛЯ "));
    }

    @Test
    void unknownCommandGetsHint() {
        CommandDispatcher dispatcher = createDispatcher(new FakeCommand("today"));

        assertEquals("Неизвестная команда «привет». Список команд: /help", dispatcher.handle(1, "привет"));
    }

    @Test
    void emptyMessageGetsHint() {
        CommandDispatcher dispatcher = createDispatcher(new FakeCommand("today"));

        assertEquals("Напишите команду. Список команд: /help", dispatcher.handle(1, "   "));
    }

    @Test
    void commandExceptionBecomesReply() {
        BotCommand failing = new FakeCommand("group") {
            @Override
            public String execute(long chatId, String argument) {
                throw new CommandException("Укажите название группы");
            }
        };
        CommandDispatcher dispatcher = createDispatcher(failing);

        assertEquals("Укажите название группы", dispatcher.handle(1, "/group"));
    }

    private CommandDispatcher createDispatcher(BotCommand... commands) {
        return new CommandDispatcher(List.of(commands), keyboard);
    }

    // Простая команда для тестов: возвращает своё имя и полученный аргумент
    private static class FakeCommand implements BotCommand {

        private final String name;

        FakeCommand(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getDescription() {
            return "— описание " + name;
        }

        @Override
        public String execute(long chatId, String argument) {
            return name + ": " + argument;
        }
    }
}