package strategy;

import model.User;
import validator.UserValidator;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class RandomFillStrategy implements DataFillStrategy {
    private static final String[] SAMPLE_NAMES = {
            "ShadowComrade", "XavierWolf", "Skade", "BrightonRock", "Scorpion",
            "JudasPriest", "ZZTop", "U2", "IronMaiden", "DreamTheater"
    };
    private final Random random = new Random();

    @Override
    public List<User> fill(int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("Количество элементов должно быть больше 0.");
        }
        return Stream.generate(this::generateRandomUser)
                .limit(count)
                .collect(Collectors.toList());
    }

    private User generateRandomUser() {
        String baseName = SAMPLE_NAMES[random.nextInt(SAMPLE_NAMES.length)];
        String nickname = baseName + "_" + (100 + random.nextInt(900));
        boolean male = random.nextBoolean();
        int age = 14 + random.nextInt(42);

        return User.builder()
                .nickname(UserValidator.validateNickname(nickname))
                .male(male)
                .age(UserValidator.validateAge(age))
                .build();
    }
}
