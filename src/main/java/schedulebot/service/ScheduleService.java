package schedulebot.service;

import org.springframework.stereotype.Service;
import schedulebot.client.UrfuScheduleClient;
import schedulebot.config.UrfuProperties;
import schedulebot.model.Group;
import schedulebot.model.Lesson;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class ScheduleService {

    private final UrfuScheduleClient client;
    private final ZoneId timeZone;
    private final int maxGroups;

    public ScheduleService(UrfuScheduleClient client, UrfuProperties properties) {
        this.client = client;
        this.timeZone = properties.timeZone();
        this.maxGroups = properties.maxGroups();
    }

    // Возвращает не больше maxGroups групп, чтобы ответ поместился в одно сообщение
    public List<Group> findGroups(String query) {
        List<Group> groups = client.searchGroups(query.trim());
        if (groups.size() > maxGroups) {
            return groups.subList(0, maxGroups);
        }
        return groups;
    }

    public Optional<Group> findGroupByTitle(String title) {
        String trimmed = title.trim();
        for (Group group : client.searchGroups(trimmed)) {
            if (group.title().equalsIgnoreCase(trimmed)) {
                return Optional.of(group);
            }
        }
        return Optional.empty();
    }

    public List<Lesson> getLessons(Group group, LocalDate from, LocalDate to) {
        List<Lesson> lessons = new ArrayList<>(client.getLessons(group.id(), from, to));
        lessons.sort(Comparator.comparing(Lesson::date).thenComparingInt(Lesson::pairNumber));
        return lessons;
    }

    public LocalDate today() {
        return LocalDate.now(timeZone);
    }
}