package schedulebot.formatter;

import org.springframework.stereotype.Component;
import schedulebot.model.Group;
import schedulebot.model.Lesson;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Component
public class ScheduleFormatter {

    private static final Locale RUSSIAN = Locale.of("ru");
    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("EEEE, d MMMM", RUSSIAN);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("d MMMM", RUSSIAN);
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    public String formatPeriod(LocalDate from, LocalDate to) {
        if (from.equals(to)) {
            return from.format(DATE_FORMAT);
        }
        return from.format(DATE_FORMAT) + " – " + to.format(DATE_FORMAT);
    }

    public String formatGroups(List<Group> groups) {
        StringBuilder text = new StringBuilder("Найденные группы:\n");
        for (Group group : groups) {
            text.append("• ").append(group.title()).append(" (").append(group.course()).append(" курс)\n");
        }
        return text.toString().trim();
    }

    public String formatSchedule(Group group, String period, List<Lesson> lessons) {
        StringBuilder text = new StringBuilder();
        text.append("Расписание ").append(group.title()).append(" ").append(period).append("\n");
        if (lessons.isEmpty()) {
            text.append("\nЗанятий нет");
            return text.toString();
        }
        LocalDate currentDate = null;
        for (Lesson lesson : lessons) {
            if (!lesson.date().equals(currentDate)) {
                currentDate = lesson.date();
                text.append("\n").append(capitalize(currentDate.format(DAY_FORMAT))).append("\n");
            }
            text.append(formatLesson(lesson)).append("\n");
        }
        return text.toString().trim();
    }

    private String formatLesson(Lesson lesson) {
        StringBuilder text = new StringBuilder();
        if (lesson.pairNumber() > 0 && lesson.timeBegin() != null && lesson.timeEnd() != null) {
            text.append(lesson.pairNumber()).append(" пара, ")
                    .append(lesson.timeBegin().format(TIME_FORMAT)).append("–")
                    .append(lesson.timeEnd().format(TIME_FORMAT));
        } else {
            text.append("Без времени");
        }
        text.append("\n  ").append(lesson.title());
        if (hasText(lesson.loadType())) {
            text.append(" (").append(lesson.loadType()).append(")");
        }
        if (hasText(lesson.auditoryTitle())) {
            text.append("\n  Аудитория: ").append(lesson.auditoryTitle());
            if (hasText(lesson.auditoryLocation())) {
                text.append(", ").append(lesson.auditoryLocation());
            }
        }
        if (hasText(lesson.teacherName())) {
            text.append("\n  Преподаватель: ").append(lesson.teacherName());
        }
        if (hasText(lesson.comment())) {
            text.append("\n  Комментарий: ").append(lesson.comment());
        }
        return text.toString();
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String capitalize(String value) {
        return value.substring(0, 1).toUpperCase(RUSSIAN) + value.substring(1);
    }
}
