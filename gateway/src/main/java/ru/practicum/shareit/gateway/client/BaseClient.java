package ru.practicum.shareit.gateway.client;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import org.springframework.http.HttpHeaders;

public class BaseClient {
    protected final RestTemplate rest;
    protected final String serverUrl;

    public BaseClient(RestTemplate rest, String serverUrl) {
        this.rest = rest;
        this.serverUrl = serverUrl;
    }

    protected <T> T get(String path, Class<T> responseType, Long userId) {
        HttpHeaders headers = new HttpHeaders();

        if (userId != null) {
            headers.set("X-Sharer-User-Id", String.valueOf(userId));
        }

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<T> response = rest.exchange(
                serverUrl + path,
                HttpMethod.GET,
                entity,
                responseType
        );

        return response.getBody();
    }

    protected <T> T post(String path, Object body, Class<T> responseType, Long userId) {
        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(MediaType.APPLICATION_JSON);

        if (userId != null) {
            headers.set("X-Sharer-User-Id", String.valueOf(userId));
        }

        HttpEntity<Object> entity = new HttpEntity<>(body, headers);

        ResponseEntity<T> response = rest.exchange(
                serverUrl + path,
                HttpMethod.POST,
                entity,
                responseType
        );
        return response.getBody();
    }

    protected <T> T patch(String path, Object body, Class<T> responseType, Long userId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        if (userId != null) {
            headers.set("X-Sharer-User-Id", String.valueOf(userId));
        }

        HttpEntity<Object> entity = new HttpEntity<>(body, headers);

        ResponseEntity<T> response = rest.exchange(
                serverUrl + path,
                HttpMethod.PATCH,
                entity,
                responseType
        );
        return response.getBody();
    }
}
