package strategy;

import model.User;
import validator.UserValidator;

import java.util.List;
import java.util.Objects;
import java.util.Scanner;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class ManualFillStrategy implements DataFillStrategy {
    private final Scanner scanner;

    public ManualFillStrategy(Scanner scanner) {
        this.scanner = Objects.requireNonNull(scanner, "Scanner не может быть null");
    }

    @Override
    public List<User> fill(int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("Количество элементов должно быть больше 0.");
        }
        return IntStream.range(0, count)
                .mapToObj(this::readSingleUserFromConsole)
                .collect(Collectors.toList());
    }

    private User readSingleUserFromConsole(int index) {
        System.out.println("\n--- Ввод пользователя #" + (index + 1) + " ---");
        String nickname = promptUntilValid(
                "Введите никнейм (3-20 символов, латиница/цифры/_): ",
                UserValidator::validateNickname
        );
        boolean male = promptUntilValid(
                "Введите пол (1/M - муж, 0/F - жен): ",
                UserValidator::validateMale
        );
        int age = promptUntilValid(
                "Введите возраст (0-120): ",
                UserValidator::validateAge
        );

        return User.builder()
                .nickname(nickname)
                .male(male)
                .age(age)
                .build();
    }

    private <T> T promptUntilValid(String prompt, ValidatorFunction<T> validator) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine();
            try {
                return validator.apply(input);
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка ввода: " + e.getMessage() + " Попробуйте снова.");
            }
        }
    }

    @FunctionalInterface
    private interface ValidatorFunction<T> {
        T apply(String input);
    }
}
