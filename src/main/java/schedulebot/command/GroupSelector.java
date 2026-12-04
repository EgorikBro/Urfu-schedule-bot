package schedulebot.command;

import org.springframework.stereotype.Component;
import schedulebot.exception.CommandException;
import schedulebot.model.Group;
import schedulebot.service.ScheduleService;

// Определяет, для какой группы показывать расписание: названную в команде или выбранную раньше
@Component
public class GroupSelector {

    private final ScheduleService scheduleService;
    private final UserGroupStorage storage;

    public GroupSelector(ScheduleService scheduleService, UserGroupStorage storage) {
        this.scheduleService = scheduleService;
        this.storage = storage;
    }

    public Group select(long chatId, String title) {
        if (title.isBlank()) {
            return storage.find(chatId).orElseThrow(() -> new CommandException(
                    "Сначала выберите группу, например: /group РИ-250901\nНайти группу: /find_group РИ-25"));
        }
        Group group = scheduleService.findGroupByTitle(title).orElseThrow(() -> new CommandException(
                "Группа «" + title + "» не найдена. Проверьте название или найдите группу: /find_group " + title));
        storage.save(chatId, group);
        return group;
    }
}