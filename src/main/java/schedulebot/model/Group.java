package schedulebot.model;

// Учебная группа в том виде, в каком её возвращает API расписания УрФУ
public record Group(long id, int course, String title) {
}