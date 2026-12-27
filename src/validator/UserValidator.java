package validator;

import java.util.Locale;
import java.util.regex.Pattern;

public final class UserValidator {
    public static final String MALE = "MALE";
    public static final String FEMALE = "FEMALE";
    private static final Pattern NICKNAME = Pattern.compile("[a-zA-Z0-9_]+");

    private UserValidator() {
    }

    public static String validateNickname(String nickname) {
        if (nickname == null || nickname.trim().isEmpty()) {
            throw new IllegalArgumentException("Никнейм не может быть пустым.");
        }
        String trimmed = nickname.trim();
        if (trimmed.length() < 3 || trimmed.length() > 20) {
            throw new IllegalArgumentException("Длина никнейма должна быть от 3 до 20 символов.");
        }
        if (!NICKNAME.matcher(trimmed).matches()) {
            throw new IllegalArgumentException("Никнейм может содержать только латинские буквы, цифры и '_'.");
        }
        return trimmed;
    }

    public static String validateGender(String genderStr) {
        if (genderStr == null || genderStr.trim().isEmpty()) {
            throw new IllegalArgumentException("Пол не может быть пустым.");
        }
        String normalized = genderStr.trim().toUpperCase(Locale.ROOT);
        return switch (normalized) {
            case "1", "TRUE", "M", "MALE", "М", "МУЖ" -> MALE;
            case "0", "FALSE", "F", "FEMALE", "Ж", "ЖЕН" -> FEMALE;
            default -> throw new IllegalArgumentException("Некорректный пол. Введите 1/M (муж) или 0/F (жен).");
        };
    }

    public static boolean validateMale(String genderStr) {
        return MALE.equals(validateGender(genderStr));
    }

    public static int validateAge(String ageStr) {
        if (ageStr == null || ageStr.trim().isEmpty()) {
            throw new IllegalArgumentException("Возраст не может быть пустым.");
        }
        try {
            int age = Integer.parseInt(ageStr.trim());
            return validateAge(age);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Возраст должен быть целым числом.");
        }
    }

    public static int validateAge(int age) {
        if (age < 0) {
            throw new IllegalArgumentException("Возраст не может быть отрицательным.");
        }
        return age;
    }
}
