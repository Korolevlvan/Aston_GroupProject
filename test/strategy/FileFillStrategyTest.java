package strategy;

import model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileFillStrategyTest {

    @TempDir
    Path tempDir;

    @Test
    void constructorThrowsWhenFilePathIsNullOrBlank() {
        IllegalArgumentException nullEx = assertThrows(
                IllegalArgumentException.class,
                () -> new FileFillStrategy(null)
        );
        assertEquals("Путь к файлу не может быть пустым.", nullEx.getMessage());

        IllegalArgumentException emptyEx = assertThrows(
                IllegalArgumentException.class,
                () -> new FileFillStrategy("")
        );
        assertEquals("Путь к файлу не может быть пустым.", emptyEx.getMessage());

        IllegalArgumentException blankEx = assertThrows(
                IllegalArgumentException.class,
                () -> new FileFillStrategy("   \t\n  ")
        );
        assertEquals("Путь к файлу не может быть пустым.", blankEx.getMessage());
    }

    @Test
    void fillReadsUsersFromFileAndRespectsCount() throws IOException {
        Path file = tempDir.resolve("users.txt");
        Files.write(file, List.of(
                "Alex;" + User.MALE + ";25",
                "Elena;" + User.FEMALE + ";30",
                "Ivan;" + User.MALE + ";40"
        ), StandardCharsets.UTF_8);

        //Передаём путь с пробелами по краям, чтобы проверить работу .trim() в конструкторе
        String pathWithSpaces = "  " + file.toAbsolutePath() + "  ";
        FileFillStrategy strategy = new FileFillStrategy(pathWithSpaces);

        List<User> result = strategy.fill(2);

        assertEquals(2, result.size());
        assertEquals(User.builder().nickname("Alex").gender(User.MALE).age(25).build(), result.get(0));
        assertEquals(User.builder().nickname("Elena").gender(User.FEMALE).age(30).build(), result.get(1));
    }

    @Test
    void fillThrowsExceptionWhenFileDoesNotExist() {
        Path nonExistentFile = tempDir.resolve("missing_file.txt");
        FileFillStrategy strategy = new FileFillStrategy(nonExistentFile.toString());

        assertThrows(RuntimeException.class, () -> strategy.fill(5));
    }
}
