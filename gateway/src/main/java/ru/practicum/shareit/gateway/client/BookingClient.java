package ru.practicum.shareit.gateway.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingRequestDto;

import java.util.List;

@Component
public class BookingClient extends BaseClient {

    public BookingClient(@Value("${shareit-server.url}") String serverUrl,
                         RestTemplateBuilder builder) {
        super(builder.build(), serverUrl);
    }

    public BookingDto create(Long userId, BookingRequestDto dto) {
        return post("/bookings", dto, BookingDto.class, userId);
    }

    public BookingDto approve(Long userId, Long bookingId, Boolean approved) {
        return patch("/bookings/" + bookingId + "?approved=" + approved,
                null, BookingDto.class, userId);
    }

    public BookingDto getById(Long userId, Long bookingId) {
        return get("/bookings/" + bookingId, BookingDto.class, userId);
    }

    public List<BookingDto> getAllByBooker(Long userId, String state) {
        return rest.exchange(
                serverUrl + "/bookings?state=" + state,
                HttpMethod.GET,
                new HttpEntity<>(headersWithUserId(userId)),
                new ParameterizedTypeReference<List<BookingDto>>() {}
        ).getBody();
    }

    public List<BookingDto> getAllByOwner(Long userId, String state) {
        return rest.exchange(
                serverUrl + "/bookings/owner?state=" + state,
                HttpMethod.GET,
                new HttpEntity<>(headersWithUserId(userId)),
                new ParameterizedTypeReference<List<BookingDto>>() {}
        ).getBody();
    }

    private HttpHeaders headersWithUserId(Long userId) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Sharer-User-Id", String.valueOf(userId));
        return headers;
    }
}
