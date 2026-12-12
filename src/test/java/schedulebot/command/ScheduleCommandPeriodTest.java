package schedulebot.command;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Проверяем только расчёт периода, поэтому сервис, выбор группы и форматтер не нужны
class ScheduleCommandPeriodTest {

    // 10 декабря 2026 года — четверг
    private static final LocalDate THURSDAY = LocalDate.of(2026, 12, 10);

    @Test
    void todayIsOneDay() {
        TodayCommand command = new TodayCommand(null, null, null);

        assertEquals(THURSDAY, command.getStartDate(THURSDAY));
        assertEquals(THURSDAY, command.getEndDate(THURSDAY));
    }

    @Test
    void tomorrowIsNextDay() {
        TomorrowCommand command = new TomorrowCommand(null, null, null);

        assertEquals(LocalDate.of(2026, 12, 11), command.getStartDate(THURSDAY));
        assertEquals(LocalDate.of(2026, 12, 11), command.getEndDate(THURSDAY));
    }

    @Test
    void weekIsFromMondayToSunday() {
        WeekCommand command = new WeekCommand(null, null, null);

        assertEquals(LocalDate.of(2026, 12, 7), command.getStartDate(THURSDAY));
        assertEquals(LocalDate.of(2026, 12, 13), command.getEndDate(THURSDAY));
    }

    @Test
    void weekOnSundayStaysInSameWeek() {
        WeekCommand command = new WeekCommand(null, null, null);
        LocalDate sunday = LocalDate.of(2026, 12, 13);

        assertEquals(LocalDate.of(2026, 12, 7), command.getStartDate(sunday));
        assertEquals(sunday, command.getEndDate(sunday));
    }
}