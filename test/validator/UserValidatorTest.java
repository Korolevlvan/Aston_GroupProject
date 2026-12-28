package validator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class UserValidatorTest {


    @Test
    void validateNicknameAcceptsValidStringsAndTrimsSpaces() {
        assertEquals("abc", UserValidator.validateNickname("abc")); // ровно 3 символа
        assertEquals("a".repeat(20), UserValidator.validateNickname("a".repeat(20))); // ровно 20 символов
        assertEquals("User_123", UserValidator.validateNickname("  User_123  "));
    }

    @Test
    void validateNicknameThrowsWhenNullOrBlank() {
        IllegalArgumentException nullEx = assertThrows(
                IllegalArgumentException.class,
                () -> UserValidator.validateNickname(null)
        );
        assertEquals("Никнейм не может быть пустым.", nullEx.getMessage());

        IllegalArgumentException blankEx = assertThrows(
                IllegalArgumentException.class,
                () -> UserValidator.validateNickname("   ")
        );
        assertEquals("Никнейм не может быть пустым.", blankEx.getMessage());
    }

    @Test
    void validateNicknameThrowsWhenLengthIsOutOfBounds() {
        IllegalArgumentException tooShortEx = assertThrows(
                IllegalArgumentException.class,
                () -> UserValidator.validateNickname("ab")
        );
        assertEquals("Длина никнейма должна быть от 3 до 20 символов.", tooShortEx.getMessage());

        IllegalArgumentException tooLongEx = assertThrows(
                IllegalArgumentException.class,
                () -> UserValidator.validateNickname("a".repeat(21))
        );
        assertEquals("Длина никнейма должна быть от 3 до 20 символов.", tooLongEx.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Иван", "Alex-1", "Alex 1", "user@mail", "nick!"})
    void validateNicknameThrowsOnInvalidCharacters(String invalidNickname) {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> UserValidator.validateNickname(invalidNickname)
        );
        assertEquals("Никнейм может содержать только латинские буквы, цифры и '_'.", ex.getMessage());
    }


    @ParameterizedTest
    @ValueSource(strings = {"1", "true", "TRUE", "m", "M", "male", "MALE", "м", "М", "муж", "МУЖ", "  mAlE  "})
    void validateGenderNormalizesAllMaleVariants(String input) {
        assertEquals(UserValidator.MALE, UserValidator.validateGender(input));
        assertTrue(UserValidator.validateMale(input));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "false", "FALSE", "f", "F", "female", "FEMALE", "ж", "Ж", "жен", "ЖЕН", "  FeMaLe  "})
    void validateGenderNormalizesAllFemaleVariants(String input) {
        assertEquals(UserValidator.FEMALE, UserValidator.validateGender(input));
        assertFalse(UserValidator.validateMale(input));
    }

    @Test
    void validateGenderThrowsWhenNullOrBlank() {
        IllegalArgumentException nullEx = assertThrows(
                IllegalArgumentException.class,
                () -> UserValidator.validateGender(null)
        );
        assertEquals("Пол не может быть пустым.", nullEx.getMessage());

        IllegalArgumentException blankEx = assertThrows(
                IllegalArgumentException.class,
                () -> UserValidator.validateGender("   ")
        );
        assertEquals("Пол не может быть пустым.", blankEx.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"2", "yes", "no", "man", "woman", "unknown"})
    void validateGenderThrowsOnUnsupportedValues(String invalidGender) {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> UserValidator.validateGender(invalidGender)
        );
        assertEquals("Некорректный пол. Введите 1/M (муж) или 0/F (жен).", ex.getMessage());
    }


    @Test
    void validateAgeParsesValidStringsAndNumbers() {
        assertEquals(0, UserValidator.validateAge(0));
        assertEquals(25, UserValidator.validateAge(25));
        assertEquals(0, UserValidator.validateAge("0"));
        assertEquals(42, UserValidator.validateAge("  42  "));
    }

    @Test
    void validateAgeStringThrowsWhenNullOrBlank() {
        IllegalArgumentException nullEx = assertThrows(
                IllegalArgumentException.class,
                () -> UserValidator.validateAge((String) null)
        );
        assertEquals("Возраст не может быть пустым.", nullEx.getMessage());

        IllegalArgumentException blankEx = assertThrows(
                IllegalArgumentException.class,
                () -> UserValidator.validateAge("   ")
        );
        assertEquals("Возраст не может быть пустым.", blankEx.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "12.5", "20 лет", "999999999999999"})
    void validateAgeStringThrowsWhenNotAnInteger(String invalidNumber) {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> UserValidator.validateAge(invalidNumber)
        );
        assertEquals("Возраст должен быть целым числом.", ex.getMessage());
    }

    @Test
    void validateAgeThrowsWhenNegative() {
        IllegalArgumentException intEx = assertThrows(
                IllegalArgumentException.class,
                () -> UserValidator.validateAge(-1)
        );
        assertEquals("Возраст не может быть отрицательным.", intEx.getMessage());

        IllegalArgumentException strEx = assertThrows(
                IllegalArgumentException.class,
                () -> UserValidator.validateAge("-10")
        );
        assertEquals("Возраст не может быть отрицательным.", strEx.getMessage());
    }
}
