package schedulebot.command;

import schedulebot.formatter.ScheduleFormatter;
import schedulebot.model.Group;
import schedulebot.model.Lesson;
import schedulebot.service.ScheduleService;

import java.time.LocalDate;
import java.util.List;

// Общая логика команд today, tomorrow и week: они отличаются только периодом
public abstract class ScheduleCommand implements BotCommand {

    private final ScheduleService scheduleService;
    private final GroupSelector groupSelector;
    private final ScheduleFormatter formatter;

    protected ScheduleCommand(ScheduleService scheduleService, GroupSelector groupSelector,
                              ScheduleFormatter formatter) {
        this.scheduleService = scheduleService;
        this.groupSelector = groupSelector;
        this.formatter = formatter;
    }

    @Override
    public String execute(long chatId, String argument) {
        Group group = groupSelector.select(chatId, argument);
        LocalDate today = scheduleService.today();
        LocalDate from = getStartDate(today);
        LocalDate to = getEndDate(today);
        List<Lesson> lessons = scheduleService.getLessons(group, from, to);
        String period = getPeriodName() + " (" + formatter.formatPeriod(from, to) + ")";
        return formatter.formatSchedule(group, period, lessons);
    }

    // Например «на сегодня»
    protected abstract String getPeriodName();

    protected abstract LocalDate getStartDate(LocalDate today);

    protected abstract LocalDate getEndDate(LocalDate today);
}