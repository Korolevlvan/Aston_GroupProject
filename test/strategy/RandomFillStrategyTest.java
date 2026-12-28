package strategy;

import model.User;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RandomFillStrategyTest {

    private final RandomFillStrategy strategy = new RandomFillStrategy();

    @Test
    void fillGeneratesRequestedNumberOfValidUsers() {
        int requestedCount = 15;
        List<User> users = strategy.fill(requestedCount);

        assertNotNull(users);
        assertEquals(requestedCount, users.size());

        for (User user : users) {
            assertNotNull(user);
            assertNotNull(user.getNickname());
            assertFalse(user.getNickname().isBlank());
            assertTrue(Set.of(User.MALE, User.FEMALE).contains(user.getGender()),
                    "Неожиданное значение пола: " + user.getGender());
            assertTrue(user.getAge() >= 0,
                    "Возраст не может быть отрицательным: " + user.getAge());
        }
    }

    @Test
    void fillWithZeroCountReturnsEmptyList() {
        List<User> users = strategy.fill(0);

        assertNotNull(users);
        assertTrue(users.isEmpty());
    }

    @Test
    void fillThrowsExceptionWhenCountIsNegative() {
        assertThrows(IllegalArgumentException.class, () -> strategy.fill(-1));
    }
}
