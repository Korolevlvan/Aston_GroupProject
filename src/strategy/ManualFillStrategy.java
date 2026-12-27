package strategy;

import model.User;
import streamFill.StreamFiller;
import validator.UserValidator;

import java.util.List;
import java.util.Objects;
import java.util.Scanner;
import java.util.function.Function;

public class ManualFillStrategy implements DataFillStrategy {
    private final Scanner scanner;

    public ManualFillStrategy(Scanner scanner) {
        this.scanner = Objects.requireNonNull(scanner, "Scanner не может быть null");
    }

    @Override
    public List<User> fill(int count) {
        return StreamFiller.manual(index -> {
            System.out.println("\nПользователь " + (index + 1) + " из " + count);
            return readUser();
        }, count);
    }

    public User readUser() {
        String nickname = promptUntilValid("Никнейм (3–20 символов, латиница, цифры, _): ",
                UserValidator::validateNickname);
        String gender = promptUntilValid("Пол (М/Ж, M/F или 1/0): ", UserValidator::validateGender);
        int age = promptUntilValid("Возраст (от 0): ", UserValidator::validateAge);
        return User.builder().nickname(nickname).gender(gender).age(age).build();
    }

    private <T> T promptUntilValid(String prompt, Function<String, T> validator) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.equals("/back")) {
                throw new IllegalArgumentException("Ввод отменён.");
            }
            try {
                return validator.apply(input);
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage() + " Попробуйте снова.");
            }
        }
    }
}
