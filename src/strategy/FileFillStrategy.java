package strategy;

import model.User;
import validator.UserValidator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FileFillStrategy implements DataFillStrategy {
    private final Path filePath;

    public FileFillStrategy(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Путь к файлу не может быть пустым.");
        }
        this.filePath = Path.of(filePath.trim());
    }

    @Override
    public List<User> fill(int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("Количество элементов должно быть больше 0.");
        }
        if (!Files.exists(filePath)) {
            throw new IllegalArgumentException("Файл не найден: " + filePath.toAbsolutePath());
        }

        try (Stream<String> lines = Files.lines(filePath)) {
            List<User> users = lines
                    .map(String::trim)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                    .map(this::parseLineSafe)
                    .filter(Objects::nonNull)
                    .limit(count)
                    .collect(Collectors.toList());

            if (users.size() < count) {
                System.out.printf("Внимание: запрошено %d записей, но валидных в файле оказалось только %d.%n",
                        count, users.size());
            }
            return users;
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при чтении файла: " + e.getMessage(), e);
        }
    }

    private User parseLineSafe(String line) {
        String[] parts = line.split(";");
        if (parts.length != 3) {
            System.err.println("Пропущена строка (ожидается ник;пол;возраст): " + line);
            return null;
        }
        try {
            String nickname = UserValidator.validateNickname(parts[0]);
            boolean male = UserValidator.validateMale(parts[1]);
            int age = UserValidator.validateAge(parts[2]);

            return User.builder()
                    .nickname(nickname)
                    .male(male)
                    .age(age)
                    .build();
        } catch (IllegalArgumentException e) {
            System.err.println("Пропущена строка [" + line + "] -> " + e.getMessage());
            return null;
        }
    }
}

