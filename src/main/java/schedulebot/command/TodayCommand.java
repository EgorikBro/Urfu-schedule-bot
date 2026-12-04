package schedulebot.command;

import org.springframework.stereotype.Component;
import schedulebot.formatter.ScheduleFormatter;
import schedulebot.service.ScheduleService;

import java.time.LocalDate;

@Component
public class TodayCommand extends ScheduleCommand {

    public TodayCommand(ScheduleService scheduleService, GroupSelector groupSelector, ScheduleFormatter formatter) {
        super(scheduleService, groupSelector, formatter);
    }

    @Override
    public String getName() {
        return "today";
    }

    @Override
    public String getDescription() {
        return "[ГРУППА] — расписание на сегодня";
    }

    @Override
    protected String getPeriodName() {
        return "на сегодня";
    }

    @Override
    protected LocalDate getStartDate(LocalDate today) {
        return today;
    }

    @Override
    protected LocalDate getEndDate(LocalDate today) {
        return today;
    }
}