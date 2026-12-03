package schedulebot.model;

import java.time.LocalDate;
import java.time.LocalTime;

// Одно занятие из расписания. Имена полей совпадают с полями JSON-ответа API УрФУ
public record Lesson(
        String title,
        String loadType,
        LocalDate date,
        LocalTime timeBegin,
        LocalTime timeEnd,
        int pairNumber,
        String auditoryTitle,
        String auditoryLocation,
        String teacherName,
        String comment) {
}