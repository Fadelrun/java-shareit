package ru.practicum.shareit.request;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ItemRequestServiceImpl implements ItemRequestService {

    private final ItemRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;


    @Override
    @Transactional
    public ItemRequestDto create(Long userId, ItemRequestDto dto) {
        User requestor = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));

        ItemRequest request = new ItemRequest();
        request.setDescription(dto.getDescription());
        request.setRequestor(requestor);
        request.setCreated(LocalDateTime.now());

        return ItemRequestMapper.toDto(requestRepository.save(request));
    }

    @Override
    public List<ItemRequestDto> getAllByRequestor(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new NotFoundException("Пользователь не найден");
        }

        List<ItemRequest> requests = requestRepository
                .findAllByRequestorIdOrderByCreatedDesc(userId);

        List<Long> requestIds = requests.stream().map(ItemRequest::getId).toList();

        Map<Long, List<Item>> itemsByRequest = requestIds.isEmpty()
                ? Map.of()
                : itemRepository.findAllByRequestIdIn(requestIds).stream()
                .collect(Collectors.groupingBy(i -> i.getRequest().getId()));

        return requests.stream()
                .map(r -> ItemRequestMapper.toDto(
                        r,
                        itemsByRequest.getOrDefault(r.getId(), List.of())
                ))
                .toList();
    }

    @Override
    public List<ItemRequestDto> getAllByOthers(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new NotFoundException("Пользователь не найден");
        }

        List<ItemRequest> requests = requestRepository.findAllByRequestorIdNot(userId);

        List<Long> requestIds = requests.stream().map(ItemRequest::getId).toList();
        Map<Long, List<Item>> itemsByRequest = requestIds.isEmpty()
                ? Map.of()
                : itemRepository.findAllByRequestIdIn(requestIds).stream()
                .collect(Collectors.groupingBy(i -> i.getRequest().getId()));

        return requests.stream()
                .map(r -> ItemRequestMapper.toDto(
                        r,
                        itemsByRequest.getOrDefault(r.getId(), List.of())
                ))
                .toList();
    }

    @Override
    public ItemRequestDto getById(Long requestId) {
        ItemRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Запрос не найден"));

        List<Item> items = itemRepository.findAllByRequestId(requestId);

        return ItemRequestMapper.toDto(request, items);
    }
}
