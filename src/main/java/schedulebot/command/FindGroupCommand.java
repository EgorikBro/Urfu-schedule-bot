package schedulebot.command;

import org.springframework.stereotype.Component;
import schedulebot.exception.CommandException;
import schedulebot.formatter.ScheduleFormatter;
import schedulebot.model.Group;
import schedulebot.service.ScheduleService;

import java.util.List;

@Component
public class FindGroupCommand implements BotCommand {

    private static final int MIN_QUERY_LENGTH = 2;

    private final ScheduleService scheduleService;
    private final ScheduleFormatter formatter;

    public FindGroupCommand(ScheduleService scheduleService, ScheduleFormatter formatter) {
        this.scheduleService = scheduleService;
        this.formatter = formatter;
    }

    @Override
    public String getName() {
        return "find_group";
    }

    @Override
    public String getDescription() {
        return "ЗАПРОС — поиск групп по части названия";
    }

    @Override
    public String execute(long chatId, String argument) {
        if (argument.length() < MIN_QUERY_LENGTH) {
            throw new CommandException("Укажите хотя бы " + MIN_QUERY_LENGTH
                    + " символа названия группы, например: /find_group РИ-25");
        }
        List<Group> groups = scheduleService.findGroups(argument);
        if (groups.isEmpty()) {
            return "Группы по запросу «" + argument + "» не найдены";
        }
        return formatter.formatGroups(groups) + "\n\nЧтобы выбрать группу: /group НАЗВАНИЕ";
    }
}