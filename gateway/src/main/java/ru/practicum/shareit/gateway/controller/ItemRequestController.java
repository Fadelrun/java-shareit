package ru.practicum.shareit.gateway.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.gateway.client.ItemRequestClient;
import ru.practicum.shareit.request.dto.ItemRequestDto;

import java.util.List;

@RestController
@RequestMapping("/requests")
@RequiredArgsConstructor
public class ItemRequestController {

    private final ItemRequestClient client;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ItemRequestDto create(@RequestHeader("X-Sharer-User-Id") Long userId,
                                 @Valid @RequestBody ItemRequestDto dto) {
        return client.create(userId, dto);
    }

    @GetMapping
    public List<ItemRequestDto> getAllByRequestor(
            @RequestHeader("X-Sharer-User-Id") Long userId) {
        return client.getAllByRequestor(userId);
    }

    @GetMapping("/all")
    public List<ItemRequestDto> getAllByOthers(
            @RequestHeader("X-Sharer-User-Id") Long userId) {
        return client.getAllByOthers(userId);
    }

    @GetMapping("/{requestId}")
    public ItemRequestDto getById(@RequestHeader("X-Sharer-User-Id") Long userId,
                                  @PathVariable Long requestId) {
        return client.getById(userId, requestId);
    }
}