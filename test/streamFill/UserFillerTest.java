package streamFill;

import model.User;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UserFillerTest {

    @Test
    void parseValidLinesCreatesCorrectUser() {
        User maleUser = UserFiller.parse("Alex_123;" + User.MALE + ";25");
        assertEquals("Alex_123", maleUser.getNickname());
        assertEquals(User.MALE, maleUser.getGender());
        assertEquals(25, maleUser.getAge());

        //Проверка альтернативных форматов пола, поддерживаемых UserValidator
        User femaleUser = UserFiller.parse("Elena;F;0");
        assertEquals("Elena", femaleUser.getNickname());
        assertEquals(User.FEMALE, femaleUser.getGender());
        assertEquals(0, femaleUser.getAge());
    }

    @Test
    void parseThrowsWhenPartsCountIsNotThree() {
        //Меньше 3 частей
        IllegalArgumentException tooFewEx = assertThrows(
                IllegalArgumentException.class,
                () -> UserFiller.parse("Alex;M")
        );
        assertEquals("Ожидается формат никнейм;пол;возраст.", tooFewEx.getMessage());

        //Больше 3 частей (включая пустой хвост после лишней точки с запятой)
        IllegalArgumentException tooManyEx = assertThrows(
                IllegalArgumentException.class,
                () -> UserFiller.parse("Alex;M;25;")
        );
        assertEquals("Ожидается формат никнейм;пол;возраст.", tooManyEx.getMessage());

        //Строка без разделителей
        IllegalArgumentException noDelimitersEx = assertThrows(
                IllegalArgumentException.class,
                () -> UserFiller.parse("InvalidLine")
        );
        assertEquals("Ожидается формат никнейм;пол;возраст.", noDelimitersEx.getMessage());
    }

    @Test
    void parseThrowsWhenFieldValuesAreInvalid() {
        //Некорректный возраст (не число)
        assertThrows(IllegalArgumentException.class, () -> UserFiller.parse("Alex;M;twenty"));
        //Отрицательный возраст
        assertThrows(IllegalArgumentException.class, () -> UserFiller.parse("Alex;M;-1"));
        //Некорректный никнейм
        assertThrows(IllegalArgumentException.class, () -> UserFiller.parse("ab;M;25"));
        //Некорректный пол
        assertThrows(IllegalArgumentException.class, () -> UserFiller.parse("Alex;UNKNOWN;25"));
    }

    @Test
    void randomGeneratesUsersWithinExpectedRanges() {
        Set<String> expectedPrefixes = Set.of(
                "ShadowComrade", "XavierWolf", "Skade", "BrightonRock", "Scorpion",
                "JudasPriest", "ZZTop", "U2", "IronMaiden", "DreamTheater"
        );

        //Проверяем 100 генераций, чтобы покрыть случайный разброс значений
        for (int i = 0; i < 100; i++) {
            User user = UserFiller.random();

            assertNotNull(user);
            assertTrue(Set.of(User.MALE, User.FEMALE).contains(user.getGender()));

            //Возраст генерируется по формуле 14 + nextInt(42), то есть от 14 до 55 включительно
            assertTrue(user.getAge() >= 14 && user.getAge() <= 55,
                    "Возраст вышел за пределы [14..55]: " + user.getAge());

            //Никнейм имеет формат <Имя>_<Число от 100 до 999>
            String[] nickParts = user.getNickname().split("_");
            assertEquals(2, nickParts.length);
            assertTrue(expectedPrefixes.contains(nickParts[0]));

            int suffix = Integer.parseInt(nickParts[1]);
            assertTrue(suffix >= 100 && suffix <= 999,
                    "Суффикс никнейма вышел за пределы [100..999]: " + suffix);
        }
    }
}
