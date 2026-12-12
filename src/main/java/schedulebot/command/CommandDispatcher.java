package schedulebot.command;

import org.springframework.stereotype.Component;
import schedulebot.bot.BotKeyboard;
import schedulebot.exception.CommandException;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

@Component
public class CommandDispatcher {

    // TreeMap хранит команды отсортированными по имени, поэтому справка всегда выводится в одном порядке
    private final Map<String, BotCommand> commands = new TreeMap<>();
    private final BotKeyboard keyboard;

    public CommandDispatcher(List<BotCommand> commandList, BotKeyboard keyboard) {
        for (BotCommand command : commandList) {
            if (commands.putIfAbsent(command.getName(), command) != null) {
                throw new IllegalStateException("Команда /" + command.getName() + " объявлена дважды");
            }
        }
        this.keyboard = keyboard;
    }

    public String handle(long chatId, String text) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return "Напишите команду. Список команд: /help";
        }
        String buttonCommand = keyboard.findCommand(trimmed).orElse(null);
        if (buttonCommand != null) {
            trimmed = buttonCommand;
        }

        String[] parts = trimmed.split("\\s+", 2);
        String name = normalizeName(parts[0]);
        String argument = parts.length > 1 ? parts[1].trim() : "";

        if (name.equals("start") || name.equals("help")) {
            return getHelp();
        }
        BotCommand command = commands.get(name);
        if (command == null) {
            return "Неизвестная команда «" + parts[0] + "». Список команд: /help";
        }
        try {
            return command.execute(chatId, argument);
        } catch (CommandException e) {
            return e.getMessage();
        }
    }

    // Команду можно писать как /today, today или /today@имя_бота (так Telegram присылает её в группах)
    private String normalizeName(String word) {
        String name = word.startsWith("/") ? word.substring(1) : word;
        int at = name.indexOf('@');
        if (at >= 0) {
            name = name.substring(0, at);
        }
        return name.toLowerCase(Locale.ROOT);
    }

    private String getHelp() {
        StringBuilder text = new StringBuilder("Бот показывает расписание занятий УрФУ.\n\nКоманды:\n");
        for (BotCommand command : commands.values()) {
            text.append("/").append(command.getName()).append(" ").append(command.getDescription()).append("\n");
        }
        text.append("/help — эта справка\n\n");
        text.append("Сначала выберите группу командой /group, потом можно пользоваться кнопками внизу.");
        return text.toString();
    }
}
