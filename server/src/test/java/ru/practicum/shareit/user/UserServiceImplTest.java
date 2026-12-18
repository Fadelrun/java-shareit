package ru.practicum.shareit.user;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.user.dto.UserDto;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock private UserRepository userRepository;
    @InjectMocks private UserServiceImpl userService;

    @Test
    void create_shouldCreateUser() {
        when(userRepository.save(any())).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });

        UserDto dto = new UserDto();
        dto.setName("Иван");
        dto.setEmail("ivan@mail.ru");

        UserDto result = userService.create(dto);
        assertEquals("Иван", result.getName());
        assertEquals(1L, result.getId());
    }

    @Test
    void create_shouldThrow_whenEmailExists() {
        when(userRepository.existsByEmail("ivan@mail.ru")).thenReturn(true);

        UserDto dto = new UserDto();
        dto.setName("Иван");
        dto.setEmail("ivan@mail.ru");

        assertThrows(RuntimeException.class, () -> userService.create(dto));
    }

    @Test
    void update_shouldUpdateUser() {
        User existing = new User();
        existing.setId(1L);
        existing.setName("Старое");
        existing.setEmail("old@mail.ru");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        UserDto dto = new UserDto();
        dto.setName("Новое");

        UserDto result = userService.update(1L, dto);
        assertEquals("Новое", result.getName());
    }

    @Test
    void update_shouldThrow404_whenNotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> userService.update(999L, new UserDto()));
    }

    @Test
    void getById_shouldReturnUser() {
        User user = new User();
        user.setId(1L);
        user.setName("Иван");
        user.setEmail("ivan@mail.ru");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserDto result = userService.getById(1L);
        assertEquals("Иван", result.getName());
    }

    @Test
    void getById_shouldThrow404_whenNotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> userService.getById(999L));
    }

    @Test
    void getAll_shouldReturnUsers() {
        when(userRepository.findAll()).thenReturn(List.of(new User(), new User()));
        assertEquals(2, userService.getAll().size());
    }

    @Test
    void delete_shouldDeleteUser_whenExists() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(new User()));
        doNothing().when(userRepository).deleteById(1L);

        userService.delete(1L);

        verify(userRepository).deleteById(1L);
    }

    @Test
    void delete_shouldThrowNotFound_whenUserNotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> userService.delete(999L));
        verify(userRepository, never()).deleteById(999L);
    }
}
