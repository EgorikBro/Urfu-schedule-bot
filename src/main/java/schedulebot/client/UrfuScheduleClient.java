package schedulebot.client;

import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import schedulebot.config.UrfuProperties;
import schedulebot.exception.ScheduleApiException;
import schedulebot.model.Group;
import schedulebot.model.Lesson;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Supplier;

@Component
public class UrfuScheduleClient {

    private final RestClient restClient;

    public UrfuScheduleClient(UrfuProperties properties, RestClient.Builder builder) {
        // Без таймаутов бот может бесконечно ждать ответа, если сайт УрФУ завис
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(properties.timeoutSeconds()));
        requestFactory.setReadTimeout(Duration.ofSeconds(properties.timeoutSeconds()));
        this.restClient = builder
                .baseUrl(properties.apiUrl())
                // Сайт УрФУ блокирует запросы со стандартным заголовком Java, поэтому бот представляется своим именем
                .defaultHeader("User-Agent", properties.userAgent())
                .requestFactory(requestFactory)
                .build();
    }

    public List<Group> searchGroups(String query) {
        Group[] groups = request(() -> restClient.get()
                .uri(uri -> uri.path("/groups").queryParam("search", query).build())
                .retrieve()
                .body(Group[].class));
        return groups == null ? List.of() : List.of(groups);
    }

    public List<Lesson> getLessons(long groupId, LocalDate from, LocalDate to) {
        ScheduleResponse response = request(() -> restClient.get()
                .uri(uri -> uri.path("/groups/{id}/schedule")
                        .queryParam("date_gte", from)
                        .queryParam("date_lte", to)
                        .build(groupId))
                .retrieve()
                .body(ScheduleResponse.class));
        if (response == null || response.events() == null) {
            return List.of();
        }
        return response.events();
    }

    // Переводит любые ошибки HTTP-клиента в ScheduleApiException с понятным текстом
    private <T> T request(Supplier<T> call) {
        try {
            return call.get();
        } catch (RestClientResponseException e) {
            throw new ScheduleApiException("Сайт расписания УрФУ ответил ошибкой " + e.getStatusCode().value()
                    + ". Попробуйте позже", e);
        } catch (RestClientException e) {
            throw new ScheduleApiException("Не удалось получить данные с сайта расписания УрФУ. Попробуйте позже", e);
        }
    }

    // Ответ на запрос расписания: группа и список занятий
    private record ScheduleResponse(Group group, List<Lesson> events) {
    }
}