package ru.practicum.shareit.gateway.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import ru.practicum.shareit.user.dto.UserDto;

import java.util.List;

@Component
public class UserClient extends BaseClient {

    public UserClient(@Value("${shareit-server.url}") String serverUrl,
                      RestTemplateBuilder builder) {
        super(builder.build(), serverUrl);
    }

    public UserDto create(UserDto dto) {
        return post("/users", dto, UserDto.class, null);
    }

    public UserDto update(Long userId, UserDto dto) {
        return patch("/users/" + userId, dto, UserDto.class, userId);
    }

    public UserDto getById(Long userId) {
        return get("/users/" + userId, UserDto.class, userId);
    }

    public List<UserDto> getAll() {
        return rest.exchange(
                serverUrl + "/users",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<UserDto>>() {}
        ).getBody();
    }

    public void delete(Long userId) {
        rest.exchange(
                serverUrl + "/users/" + userId,
                HttpMethod.DELETE,
                null,
                Void.class
        );
    }
}
