package ru.practicum.shareit.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class UserRepositoryTest {

    @Autowired private UserRepository userRepository;

    @Test
    void existsByEmail_shouldReturnTrue() {
        User user = new User();
        user.setName("Иван");
        user.setEmail("ivan@mail.ru");
        userRepository.save(user);

        assertTrue(userRepository.existsByEmail("ivan@mail.ru"));
    }

    @Test
    void existsByEmail_shouldReturnFalse() {
        assertFalse(userRepository.existsByEmail("none@mail.ru"));
    }
}