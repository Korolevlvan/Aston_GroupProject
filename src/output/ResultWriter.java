package output;

import model.User;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

public final class ResultWriter {
    private ResultWriter() {
    }

    public static void appendUsers(Path path, List<User> users, String order) throws IOException {
        try (BufferedWriter writer = openForAppend(path)) {
            writeHeader(writer, path, order + ". Записей: " + users.size());
            for (User user : users) {
                writer.write(format(user));
                writer.newLine();
            }
        }
    }

    public static void appendCount(Path path, User target, long count) throws IOException {
        try (BufferedWriter writer = openForAppend(path)) {
            // При повторной загрузке файла подсчёт не должен стать лишним пользователем.
            writeHeader(writer, path, format(target) + " | Количество вхождений: " + count);
        }
    }

    private static void writeHeader(BufferedWriter writer, Path path, String text) throws IOException {
        // Чужой файл может заканчиваться без перевода строки.
        if (Files.size(path) > 0) {
            writer.newLine();
        }
        writer.write("# " + text);
        writer.newLine();
    }

    private static String format(User user) {
        return user.getNickname() + ";" + user.getGender() + ";" + user.getAge();
    }

    private static BufferedWriter openForAppend(Path path) throws IOException {
        return Files.newBufferedWriter(path, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}
