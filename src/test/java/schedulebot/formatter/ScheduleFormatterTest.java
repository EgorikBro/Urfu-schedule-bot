package schedulebot.formatter;

import org.junit.jupiter.api.Test;
import schedulebot.model.Group;
import schedulebot.model.Lesson;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScheduleFormatterTest {

    private static final Group GROUP = new Group(1, 1, "РИ-250901");
    private static final LocalDate MONDAY = LocalDate.of(2026, 12, 7);

    private final ScheduleFormatter formatter = new ScheduleFormatter();

    @Test
    void periodOfOneDayShowsOneDate() {
        assertEquals("7 декабря", formatter.formatPeriod(MONDAY, MONDAY));
    }

    @Test
    void periodOfSeveralDaysShowsBothDates() {
        assertEquals("7 декабря – 13 декабря", formatter.formatPeriod(MONDAY, MONDAY.plusDays(6)));
    }

    @Test
    void groupsAreListedWithCourse() {
        String text = formatter.formatGroups(List.of(GROUP, new Group(2, 2, "РИ-240901")));

        assertEquals("Найденные группы:\n• РИ-250901 (1 курс)\n• РИ-240901 (2 курс)", text);
    }

    @Test
    void emptyScheduleSaysNoLessons() {
        String text = formatter.formatSchedule(GROUP, "на сегодня", List.of());

        assertEquals("Расписание РИ-250901 на сегодня\n\nЗанятий нет", text);
    }

    @Test
    void lessonShowsTimeAuditoryAndTeacher() {
        Lesson lesson = new Lesson("Программирование", "Лекция", MONDAY,
                LocalTime.of(8, 30), LocalTime.of(10, 0), 1,
                "Р-237", "Мира, 32", "Иванов И. И.", null);

        String text = formatter.formatSchedule(GROUP, "на сегодня", List.of(lesson));

        assertTrue(text.contains("Понедельник, 7 декабря"), text);
        assertTrue(text.contains("1 пара, 08:30–10:00"), text);
        assertTrue(text.contains("Программирование (Лекция)"), text);
        assertTrue(text.contains("Аудитория: Р-237, Мира, 32"), text);
        assertTrue(text.contains("Преподаватель: Иванов И. И."), text);
        assertTrue(!text.contains("Комментарий"), text);
    }

    @Test
    void lessonWithoutTimeIsMarked() {
        Lesson lesson = new Lesson("Физкультура", null, MONDAY, null, null, 0, null, null, null, null);

        String text = formatter.formatSchedule(GROUP, "на сегодня", List.of(lesson));

        assertTrue(text.contains("Без времени\n  Физкультура"), text);
    }
}