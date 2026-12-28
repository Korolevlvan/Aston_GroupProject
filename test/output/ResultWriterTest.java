package output;

import model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ResultWriterTest {

    @TempDir
    Path tempDir;

    @Test
    void appendUsersCreatesNewFileAndWritesFormattedData() throws IOException {
        Path file = tempDir.resolve("users_out.txt");
        List<User> users = List.of(
                User.builder().nickname("Alex").gender(User.MALE).age(25).build(),
                User.builder().nickname("Elena").gender(User.FEMALE).age(30).build()
        );

        ResultWriter.appendUsers(file, users, "Сортировка по возрасту");

        assertTrue(Files.exists(file));
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

        assertEquals(List.of(
                "# Сортировка по возрасту. Записей: 2",
                "Alex;" + User.MALE + ";25",
                "Elena;" + User.FEMALE + ";30"
        ), lines);
    }

    @Test
    void appendUsersWithEmptyListWritesOnlyHeader() throws IOException {
        Path file = tempDir.resolve("empty_users.txt");

        ResultWriter.appendUsers(file, Collections.emptyList(), "Пустой список");

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        assertEquals(List.of("# Пустой список. Записей: 0"), lines);
    }

    @Test
    void appendCountCreatesNewFileAndWritesResult() throws IOException {
        Path file = tempDir.resolve("count_out.txt");
        User target = User.builder().nickname("Ivan").gender(User.MALE).age(40).build();

        ResultWriter.appendCount(file, target, 5L);

        assertTrue(Files.exists(file));
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

        assertEquals(List.of(
                "# Ivan;" + User.MALE + ";40 | Количество вхождений: 5"
        ), lines);
    }

    @Test
    void appendingToExistingNonEmptyFileAddsLeadingNewLine() throws IOException {
        Path file = tempDir.resolve("existing.txt");
        //Записываем строку без переноса в конце (имитируем чужой файл)
        Files.writeString(file, "Existing data without newline", StandardCharsets.UTF_8);

        User target = User.builder().nickname("Max").gender(User.MALE).age(19).build();
        ResultWriter.appendCount(file, target, 2L);

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

        //Проверяем, что перед новым заголовком добавился перенос строки,
        //и заголовок не склеился с предыдущей строкой
        assertEquals(List.of(
                "Existing data without newline",
                "# Max;" + User.MALE + ";19 | Количество вхождений: 2"
        ), lines);
    }

    @Test
    void sequentialAppendsPreserveAllRecords() throws IOException {
        Path file = tempDir.resolve("combined.txt");
        User user1 = User.builder().nickname("Alex").gender(User.MALE).age(25).build();
        User user2 = User.builder().nickname("Anna").gender(User.FEMALE).age(22).build();

        ResultWriter.appendUsers(file, List.of(user1), "Блок 1");
        ResultWriter.appendCount(file, user2, 3L);

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

        assertEquals(List.of(
                "# Блок 1. Записей: 1",
                "Alex;" + User.MALE + ";25",
                "", //пустая строка, добавленная методом writeHeader для непустого файла
                "# Anna;" + User.FEMALE + ";22 | Количество вхождений: 3"
        ), lines);
    }

    @Test
    void throwsIOExceptionWhenPathIsDirectory() {
        //Попытка открыть директорию как файл для записи должна выбросить IOException
        assertThrows(IOException.class, () ->
                ResultWriter.appendCount(tempDir,
                        User.builder().nickname("Alex").gender(User.MALE).age(25).build(),
                        1L)
        );
    }
}
