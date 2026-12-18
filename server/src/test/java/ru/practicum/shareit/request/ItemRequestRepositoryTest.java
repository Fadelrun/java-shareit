package ru.practicum.shareit.request;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class ItemRequestRepositoryTest {

    @Autowired
    private ItemRequestRepository itemRequestRepository;

    @Autowired
    private UserRepository userRepository;

    private User saveUser(String name, String email) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        return userRepository.save(user);
    }

    @Test
    void findAllByRequestorIdOrderByCreatedDesc_shouldReturnNewestFirst() {
        User requestor = saveUser("Иван", "ivan@mail.ru");
        User other = saveUser("Петр", "petr@mail.ru");

        ItemRequest older = new ItemRequest();
        older.setDescription("Старый запрос");
        older.setRequestor(requestor);
        older.setCreated(LocalDateTime.now().minusDays(2));
        itemRequestRepository.save(older);

        ItemRequest newer = new ItemRequest();
        newer.setDescription("Новый запрос");
        newer.setRequestor(requestor);
        newer.setCreated(LocalDateTime.now());
        itemRequestRepository.save(newer);

        ItemRequest foreign = new ItemRequest();
        foreign.setDescription("Чужой запрос");
        foreign.setRequestor(other);
        foreign.setCreated(LocalDateTime.now());
        itemRequestRepository.save(foreign);

        List<ItemRequest> result =
                itemRequestRepository.findAllByRequestorIdOrderByCreatedDesc(requestor.getId());

        assertEquals(2, result.size());
        assertEquals("Новый запрос", result.get(0).getDescription());
        assertEquals("Старый запрос", result.get(1).getDescription());
    }

    @Test
    void findAllByRequestorIdNot_shouldReturnOnlyOtherUsersRequests() {
        User first = saveUser("Иван", "ivan@mail.ru");
        User second = saveUser("Петр", "petr@mail.ru");

        ItemRequest own = new ItemRequest();
        own.setDescription("Мой запрос");
        own.setRequestor(first);
        own.setCreated(LocalDateTime.now());
        itemRequestRepository.save(own);

        ItemRequest foreign = new ItemRequest();
        foreign.setDescription("Чужой запрос");
        foreign.setRequestor(second);
        foreign.setCreated(LocalDateTime.now());
        itemRequestRepository.save(foreign);

        List<ItemRequest> result =
                itemRequestRepository.findAllByRequestorIdNot(first.getId());

        assertEquals(1, result.size());
        assertEquals("Чужой запрос", result.get(0).getDescription());
    }
}