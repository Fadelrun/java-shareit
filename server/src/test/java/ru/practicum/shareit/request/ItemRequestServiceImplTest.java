package ru.practicum.shareit.request;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemRequestServiceImplTest {

    @Mock private ItemRequestRepository requestRepository;
    @Mock private UserRepository userRepository;
    @Mock private ItemRepository itemRepository;

    @InjectMocks private ItemRequestServiceImpl requestService;

    @Test
    void create_shouldCreateRequest() {
        User requestor = new User();
        requestor.setId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(requestor));
        when(requestRepository.save(any())).thenAnswer(inv -> {
            ItemRequest r = inv.getArgument(0);
            r.setId(10L);
            return r;
        });

        ItemRequestDto dto = new ItemRequestDto();
        dto.setDescription("Нужна дрель");

        ItemRequestDto result = requestService.create(1L, dto);
        assertEquals("Нужна дрель", result.getDescription());
        assertTrue(result.getItems().isEmpty());
    }

    @Test
    void create_shouldThrow404_whenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> requestService.create(1L, new ItemRequestDto()));
    }

    @Test
    void getAllByRequestor_shouldReturnRequestsWithItems() {
        ItemRequest request = new ItemRequest();
        request.setId(10L);
        request.setDescription("Нужна дрель");
        request.setCreated(LocalDateTime.now());

        Item item = new Item();
        item.setId(5L);
        item.setName("Дрель");
        item.setOwner(new User());
        item.setRequest(request);

        when(userRepository.existsById(1L)).thenReturn(true);
        when(requestRepository.findAllByRequestorIdOrderByCreatedDesc(1L))
                .thenReturn(List.of(request));
        when(itemRepository.findAllByRequestIdIn(List.of(10L))).thenReturn(List.of(item));

        List<ItemRequestDto> result = requestService.getAllByRequestor(1L);
        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getItems().size());
    }

    @Test
    void getAllByRequestor_shouldThrow404_whenUserNotFound() {
        when(userRepository.existsById(999L)).thenReturn(false);
        assertThrows(NotFoundException.class, () -> requestService.getAllByRequestor(999L));
    }

    @Test
    void getAllByOthers_shouldReturnOtherRequests() {
        ItemRequest request = new ItemRequest();
        request.setId(10L);
        request.setDescription("Нужна дрель");
        request.setCreated(LocalDateTime.now());

        when(userRepository.existsById(1L)).thenReturn(true);
        when(requestRepository.findAllByRequestorIdNot(1L)).thenReturn(List.of(request));
        when(itemRepository.findAllByRequestIdIn(List.of(10L))).thenReturn(List.of());

        List<ItemRequestDto> result = requestService.getAllByOthers(1L);
        assertEquals(1, result.size());
    }

    @Test
    void getById_shouldReturnRequest() {
        ItemRequest request = new ItemRequest();
        request.setId(10L);
        request.setDescription("Нужна дрель");
        request.setCreated(LocalDateTime.now());

        when(requestRepository.findById(10L)).thenReturn(Optional.of(request));
        when(itemRepository.findAllByRequestId(10L)).thenReturn(List.of());

        ItemRequestDto result = requestService.getById(10L);
        assertEquals("Нужна дрель", result.getDescription());
    }

    @Test
    void getById_shouldThrow404_whenNotFound() {
        when(requestRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> requestService.getById(999L));
    }
}