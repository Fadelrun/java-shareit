package ru.practicum.shareit.gateway.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;

import java.util.List;

@Component
public class ItemClient extends BaseClient {

    public ItemClient(@Value("${shareit-server.url}") String serverUrl,
                      RestTemplateBuilder builder) {
        super(builder.build(), serverUrl);
    }

    public ItemDto create(Long userId, ItemDto dto) {
        return post("/items", dto, ItemDto.class, userId);
    }

    public ItemDto update(Long userId, Long itemId, ItemDto dto) {
        return patch("/items/" + itemId, dto, ItemDto.class, userId);
    }

    public ItemDto getById(Long userId, Long itemId) {
        return get("/items/" + itemId, ItemDto.class, userId);
    }

    public List<ItemDto> getAllByOwner(Long userId) {
        return rest.exchange(
                serverUrl + "/items",
                HttpMethod.GET,
                new HttpEntity<>(headersWithUserId(userId)),
                new ParameterizedTypeReference<List<ItemDto>>() {}
        ).getBody();
    }

    public List<ItemDto> search(String text) {
        return rest.exchange(
                serverUrl + "/items/search?text=" + text,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<ItemDto>>() {}
        ).getBody();
    }

    public CommentDto addComment(Long userId, Long itemId, CommentDto dto) {
        return post("/items/" + itemId + "/comment", dto, CommentDto.class, userId);
    }

    private HttpHeaders headersWithUserId(Long userId) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Sharer-User-Id", String.valueOf(userId));
        return headers;
    }
}
