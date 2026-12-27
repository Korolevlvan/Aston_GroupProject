package streamFill;

import model.User;
import validator.UserValidator;

import java.util.Random;

public final class UserFiller {
    private static final Random RANDOM = new Random();
    private static final String[] SAMPLE_NAMES = {
            "ShadowComrade", "XavierWolf", "Skade", "BrightonRock", "Scorpion",
            "JudasPriest", "ZZTop", "U2", "IronMaiden", "DreamTheater"
    };

    private UserFiller() {
    }

    public static User parse(String line) {
        String[] parts = line.split(";", -1);
        if (parts.length != 3) {
            throw new IllegalArgumentException("Ожидается формат никнейм;пол;возраст.");
        }
        return User.builder()
                .nickname(parts[0])
                .gender(parts[1])
                .age(UserValidator.validateAge(parts[2]))
                .build();
    }

    public static User random() {
        String name = SAMPLE_NAMES[RANDOM.nextInt(SAMPLE_NAMES.length)];
        return User.builder()
                .nickname(name + "_" + (100 + RANDOM.nextInt(900)))
                .gender(RANDOM.nextBoolean() ? User.MALE : User.FEMALE)
                .age(14 + RANDOM.nextInt(42))
                .build();
    }
}
