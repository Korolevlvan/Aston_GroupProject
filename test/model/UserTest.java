package model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void builder() {
        User userByGender = User.builder()
                .nickname("Alex")
                .gender(User.MALE)
                .age(25)
                .build();

        assertNotNull(userByGender);
        assertEquals("Alex", userByGender.getNickname());
        assertEquals(User.MALE, userByGender.getGender());
        assertEquals(25, userByGender.getAge());

        User userByMaleFlag = User.builder()
                .nickname("Anna")
                .male(false)
                .age(0) //проверка граничного значения 0
                .build();

        assertEquals("Anna", userByMaleFlag.getNickname());
        assertEquals(User.FEMALE, userByMaleFlag.getGender());
        assertEquals(0, userByMaleFlag.getAge());
    }

    @Test
    void builderThrowsWhenAgeIsMissing() {
        User.Builder builder = User.builder()
                .nickname("Alex")
                .gender(User.MALE);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                builder::build
        );
        assertEquals("Укажите возраст", exception.getMessage());
    }

    @Test
    void builderThrowsOnInvalidFields() {
        //проверка делегирования валидации в UserValidator
        assertThrows(IllegalArgumentException.class, () ->
                User.builder().nickname(null).gender(User.MALE).age(20).build()
        );
        assertThrows(IllegalArgumentException.class, () ->
                User.builder().nickname("Alex").gender("UNKNOWN").age(20).build()
        );
        assertThrows(IllegalArgumentException.class, () ->
                User.builder().nickname("Alex").gender(User.MALE).age(-1).build()
        );
    }

    @Test
    void getNickname() {
        User user = User.builder().nickname("Ivan").gender(User.MALE).age(30).build();
        assertEquals("Ivan", user.getNickname());
    }

    @Test
    void getGender() {
        User maleUser = User.builder().nickname("Ivan").gender(User.MALE).age(30).build();
        User femaleUser = User.builder().nickname("Elena").gender(User.FEMALE).age(28).build();

        assertEquals(User.MALE, maleUser.getGender());
        assertEquals(User.FEMALE, femaleUser.getGender());
    }

    @Test
    void isMale() {
        User maleUser = User.builder().nickname("Ivan").gender(User.MALE).age(30).build();
        User femaleUser = User.builder().nickname("Elena").gender(User.FEMALE).age(28).build();

        assertTrue(maleUser.isMale());
        assertFalse(femaleUser.isMale());
    }

    @Test
    void getAge() {
        User user = User.builder().nickname("Ivan").gender(User.MALE).age(30).build();
        assertEquals(30, user.getAge());
    }

    @Test
    void compareTo() {
        User alexMale20 = User.builder().nickname("Alex").gender(User.MALE).age(20).build();
        User alexMale30 = User.builder().nickname("Alex").gender(User.MALE).age(30).build();
        User alexFemale20 = User.builder().nickname("Alex").gender(User.FEMALE).age(20).build();
        User borisMale20 = User.builder().nickname("Boris").gender(User.MALE).age(20).build();
        User copyAlexMale20 = User.builder().nickname("Alex").gender(User.MALE).age(20).build();

        // 1.Сравнение по nickname
        assertTrue(alexMale20.compareTo(borisMale20) < 0);
        assertTrue(borisMale20.compareTo(alexMale20) > 0);

        // 2.При равных nickname мужчины идут первыми
        assertTrue(alexMale20.compareTo(alexFemale20) < 0);
        assertTrue(alexFemale20.compareTo(alexMale20) > 0);

        // 3.При равных nickname и gender сравнение по age
        assertTrue(alexMale20.compareTo(alexMale30) < 0);
        assertTrue(alexMale30.compareTo(alexMale20) > 0);

        // 4.Полное совпадение
        assertEquals(0, alexMale20.compareTo(copyAlexMale20));
    }

    @Test
    void comparators() {
        User youngerBoris = User.builder().nickname("Boris").gender(User.MALE).age(18).build();
        User olderAlex = User.builder().nickname("Alex").gender(User.MALE).age(40).build();

        // BY_ALL_FIELDS сортирует как compareTo (Alex раньше Boris)
        assertTrue(User.BY_ALL_FIELDS.compare(olderAlex, youngerBoris) < 0);

        // BY_AGE сортирует строго по возрасту (18 раньше 40)
        assertTrue(User.BY_AGE.compare(youngerBoris, olderAlex) < 0);
    }

    @Test
    void testEquals() {
        User user1 = User.builder().nickname("Max").gender(User.MALE).age(22).build();
        User user2 = User.builder().nickname("Max").gender(User.MALE).age(22).build();
        User diffName = User.builder().nickname("Oleg").gender(User.MALE).age(22).build();
        User diffGender = User.builder().nickname("Max").gender(User.FEMALE).age(22).build();
        User diffAge = User.builder().nickname("Max").gender(User.MALE).age(25).build();

        assertEquals(user1, user1);
        assertEquals(user1, user2);
        assertNotEquals(user1, diffName);
        assertNotEquals(user1, diffGender);
        assertNotEquals(user1, diffAge);
        assertNotEquals(user1, null);
        assertNotEquals(user1, "Not a User");
    }

    @Test
    void testHashCode() {
        User user1 = User.builder().nickname("Max").gender(User.MALE).age(22).build();
        User user2 = User.builder().nickname("Max").gender(User.MALE).age(22).build();

        assertEquals(user1.hashCode(), user2.hashCode());
    }

    @Test
    void testToString() {
        User user = User.builder().nickname("Elena").gender(User.FEMALE).age(28).build();
        String expected = "User{nickname='Elena', gender=" + User.FEMALE + ", age=28}";

        assertEquals(expected, user.toString());
    }
}
