package validator;

public final class UserValidator {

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
        if (!trimmed.matches("^[a-zA-Z0-9_]+$")) {
            throw new IllegalArgumentException("Никнейм может содержать только латинские буквы, цифры и '_'.");
        }
        return trimmed;
    }

    public static boolean validateMale(String genderStr) {
        if (genderStr == null || genderStr.trim().isEmpty()) {
            throw new IllegalArgumentException("Пол не может быть пустым.");
        }
        String normalized = genderStr.trim().toUpperCase();
        return switch (normalized) {
            case "1", "TRUE", "M", "MALE", "М", "МУЖ" -> true;  // Мужской
            case "0", "FALSE", "F", "FEMALE", "Ж", "ЖЕН" -> false; // Женский
            default -> throw new IllegalArgumentException("Некорректный пол. Введите 1/M (муж) или 0/F (жен).");
        };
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
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("Возраст должен быть в диапазоне от 0 до 120 лет.");
        }
        return age;
    }
}
