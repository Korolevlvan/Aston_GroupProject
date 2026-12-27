package streamFill;

import model.User;

import java.util.Random;
public final class UserFiller {

    private static final Random RANDOM = new Random();

    private static final String[] MALE_NAMES = {
            "alex", "boris", "ivan", "oleg", "pavel", "roman", "sergey", "timur"
    };
    private static final String[] FEMALE_NAMES = {
            "anna", "dasha", "elena", "irina", "maria", "olga", "sveta", "vera"
    };

    private UserFiller() {
    }

    public static User parse(String line) {
        String[] parts = line.split(";");
        if (parts.length != 3) {
            throw new IllegalArgumentException(
                    "ожидается формат 'никнейм;пол;возраст', получено: " + line.trim());
        }

        String nickname = parts[0].trim();
        boolean male = parseGender(parts[1].trim());
        int age = parseAge(parts[2].trim());

        // Валидация полей — внутри User.Builder.build()
        return User.builder()
                .nickname(nickname)
                .male(male)
                .age(age)
                .build();
    }

    private static boolean parseGender(String value) {
        if (value.equalsIgnoreCase("true")) {
            return true;
        }
        if (value.equalsIgnoreCase("false")) {
            return false;
        }
        throw new IllegalArgumentException("пол должен быть true или false, получено: " + value);
    }

    private static int parseAge(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("возраст должен быть числом, получено: " + value);
        }
    }

    public static User random() {
        boolean male = RANDOM.nextBoolean();
        String nickname = (male ? MALE_NAMES : FEMALE_NAMES)[RANDOM.nextInt(MALE_NAMES.length)]
                + RANDOM.nextInt(100);
        int age = RANDOM.nextInt(80);

        return User.builder()
                .nickname(nickname)
                .male(male)
                .age(age)
                .build();
    }
}
