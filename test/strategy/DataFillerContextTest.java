package strategy;

import model.User;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class DataFillerContextTest {

    @Test
    void setStrategyThrowsNullPointerExceptionWhenStrategyIsNull() {
        DataFillerContext context = new DataFillerContext();

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> context.setStrategy(null)
        );
        assertEquals("Стратегия не может быть null", exception.getMessage());
    }

    @Test
    void executeFillThrowsIllegalStateExceptionWhenStrategyIsNotSet() {
        DataFillerContext context = new DataFillerContext();

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> context.executeFill(5)
        );
        assertEquals("Стратегия заполнения не установлена!", exception.getMessage());
    }

    @Test
    void executeFillDelegatesToSetStrategyAndPassesCount() {
        DataFillerContext context = new DataFillerContext();
        AtomicInteger receivedCount = new AtomicInteger(-1);

        List<User> expectedUsers = List.of(
                User.builder().nickname("Alex").gender(User.MALE).age(25).build(),
                User.builder().nickname("Anna").gender(User.FEMALE).age(22).build()
        );

        DataFillStrategy stubStrategy = count -> {
            receivedCount.set(count);
            return expectedUsers;
        };

        context.setStrategy(stubStrategy);
        List<User> actualUsers = context.executeFill(2);

        assertEquals(2, receivedCount.get());
        assertSame(expectedUsers, actualUsers);
    }

    @Test
    void setStrategyCanSwitchStrategiesDynamically() {
        DataFillerContext context = new DataFillerContext();

        User firstUser = User.builder().nickname("First").gender(User.MALE).age(20).build();
        User secondUser = User.builder().nickname("Second").gender(User.FEMALE).age(30).build();

        context.setStrategy(count -> List.of(firstUser));
        assertEquals(List.of(firstUser), context.executeFill(1));

        //Переключаем стратегию на лету
        context.setStrategy(count -> List.of(secondUser));
        assertEquals(List.of(secondUser), context.executeFill(1));
    }
}
