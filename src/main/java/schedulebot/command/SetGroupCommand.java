package schedulebot.command;

import org.springframework.stereotype.Component;
import schedulebot.exception.CommandException;
import schedulebot.model.Group;

@Component
public class SetGroupCommand implements BotCommand {

    private final GroupSelector groupSelector;

    public SetGroupCommand(GroupSelector groupSelector) {
        this.groupSelector = groupSelector;
    }

    @Override
    public String getName() {
        return "group";
    }

    @Override
    public String getDescription() {
        return "ГРУППА — запомнить группу для кнопок";
    }

    @Override
    public String execute(long chatId, String argument) {
        if (argument.isBlank()) {
            throw new CommandException("Укажите название группы, например: /group РИ-250901");
        }
        Group group = groupSelector.select(chatId, argument);
        return "Группа " + group.title() + " выбрана. Теперь можно нажимать кнопки «Сегодня», «Завтра» и «Неделя»";
    }
}