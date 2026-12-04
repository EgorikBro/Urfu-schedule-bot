package schedulebot.command;

import org.springframework.stereotype.Component;
import schedulebot.formatter.ScheduleFormatter;
import schedulebot.service.ScheduleService;

import java.time.LocalDate;

@Component
public class TomorrowCommand extends ScheduleCommand {

    public TomorrowCommand(ScheduleService scheduleService, GroupSelector groupSelector,
                           ScheduleFormatter formatter) {
        super(scheduleService, groupSelector, formatter);
    }

    @Override
    public String getName() {
        return "tomorrow";
    }

    @Override
    public String getDescription() {
        return "[ГРУППА] — расписание на завтра";
    }

    @Override
    protected String getPeriodName() {
        return "на завтра";
    }

    @Override
    protected LocalDate getStartDate(LocalDate today) {
        return today.plusDays(1);
    }

    @Override
    protected LocalDate getEndDate(LocalDate today) {
        return today.plusDays(1);
    }
}