package ru.practicum.shareit.gateway.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import ru.practicum.shareit.request.dto.ItemRequestDto;

import java.util.List;

@Component
public class ItemRequestClient extends BaseClient {

    public ItemRequestClient(@Value("${shareit-server.url}") String serverUrl,
                             RestTemplateBuilder builder) {
        super(builder.build(), serverUrl);
    }

    public ItemRequestDto create(Long userId, ItemRequestDto dto) {
        return post("/requests", dto, ItemRequestDto.class, userId);
    }

    public List<ItemRequestDto> getAllByRequestor(Long userId) {
        return rest.exchange(
                serverUrl + "/requests",
                HttpMethod.GET,
                new HttpEntity<>(headersWithUserId(userId)),
                new ParameterizedTypeReference<List<ItemRequestDto>>() {}
        ).getBody();
    }

    public List<ItemRequestDto> getAllByOthers(Long userId) {
        return rest.exchange(
                serverUrl + "/requests/all",
                HttpMethod.GET,
                new HttpEntity<>(headersWithUserId(userId)),
                new ParameterizedTypeReference<List<ItemRequestDto>>() {}
        ).getBody();
    }

    public ItemRequestDto getById(Long userId, Long requestId) {
        return get("/requests/" + requestId, ItemRequestDto.class, userId);
    }

    private HttpHeaders headersWithUserId(Long userId) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Sharer-User-Id", String.valueOf(userId));
        return headers;
    }
}