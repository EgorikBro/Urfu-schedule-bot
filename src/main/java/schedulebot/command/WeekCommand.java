package schedulebot.command;

import org.springframework.stereotype.Component;
import schedulebot.formatter.ScheduleFormatter;
import schedulebot.service.ScheduleService;

import java.time.DayOfWeek;
import java.time.LocalDate;

@Component
public class WeekCommand extends ScheduleCommand {

    public WeekCommand(ScheduleService scheduleService, GroupSelector groupSelector, ScheduleFormatter formatter) {
        super(scheduleService, groupSelector, formatter);
    }

    @Override
    public String getName() {
        return "week";
    }

    @Override
    public String getDescription() {
        return "[ГРУППА] — расписание на текущую неделю";
    }

    @Override
    protected String getPeriodName() {
        return "на неделю";
    }

    @Override
    protected LocalDate getStartDate(LocalDate today) {
        return today.with(DayOfWeek.MONDAY);
    }

    @Override
    protected LocalDate getEndDate(LocalDate today) {
        return today.with(DayOfWeek.SUNDAY);
    }
}