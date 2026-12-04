package schedulebot.command;

import org.springframework.stereotype.Component;
import schedulebot.model.Group;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

// Запоминает, какую группу выбрал каждый пользователь. Хранится в памяти, после перезапуска бота сбрасывается
@Component
public class UserGroupStorage {

    private final Map<Long, Group> groups = new ConcurrentHashMap<>();

    public void save(long chatId, Group group) {
        groups.put(chatId, group);
    }

    public Optional<Group> find(long chatId) {
        return Optional.ofNullable(groups.get(chatId));
    }
}