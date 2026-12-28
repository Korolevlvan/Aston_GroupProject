package strategy;

import model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class ManualFillStrategyTest {

    private PrintStream originalOut;
    private ByteArrayOutputStream outputStream;

    @BeforeEach
    void setUp() {
        originalOut = System.out;
        outputStream = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputStream, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    private Scanner scannerFromLines(String... lines) {
        String input = String.join(System.lineSeparator(), lines) + System.lineSeparator();
        return new Scanner(input);
    }

    @Test
    void constructorThrowsNullPointerExceptionWhenScannerIsNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new ManualFillStrategy(null)
        );
        assertEquals("Scanner не может быть null", exception.getMessage());
    }

    @Test
    void readUserReadsValidInputWithTrimming() {
        Scanner scanner = scannerFromLines(
                "  Alex_123  ",
                "  M  ",
                "  25  "
        );
        ManualFillStrategy strategy = new ManualFillStrategy(scanner);

        User user = strategy.readUser();

        assertEquals("Alex_123", user.getNickname());
        assertEquals(User.MALE, user.getGender());
        assertEquals(25, user.getAge());
    }

    @Test
    void readUserRetriesUntilAllFieldsAreValid() {
        Scanner scanner = scannerFromLines(
                "ab",           //слишком короткий никнейм -> ошибка
                "ValidUser",    //валидный никнейм
                "unknown",      //неверный пол -> ошибка
                "F",            //валидный пол (или "Ж" / "0")
                "-5",           //отрицательный возраст -> ошибка
                "not_a_number", //не число -> ошибка
                "30"            //валидный возраст
        );
        ManualFillStrategy strategy = new ManualFillStrategy(scanner);

        User user = strategy.readUser();

        assertEquals("ValidUser", user.getNickname());
        assertEquals(User.FEMALE, user.getGender());
        assertEquals(30, user.getAge());

        String consoleOutput = outputStream.toString(StandardCharsets.UTF_8);
        assertTrue(consoleOutput.contains("Попробуйте снова."));
    }

    @Test
    void readUserThrowsWhenBackCommandEnteredAtAnyStep() {
        //Отмена на этапе ввода никнейма
        ManualFillStrategy strategy1 = new ManualFillStrategy(scannerFromLines("/back"));
        IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class, strategy1::readUser);
        assertEquals("Ввод отменён.", ex1.getMessage());

        //Отмена на этапе ввода пола (с пробелами вокруг /back)
        ManualFillStrategy strategy2 = new ManualFillStrategy(scannerFromLines("Alex", "  /back  "));
        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class, strategy2::readUser);
        assertEquals("Ввод отменён.", ex2.getMessage());

        //Отмена на этапе ввода возраста
        ManualFillStrategy strategy3 = new ManualFillStrategy(scannerFromLines("Alex", "M", "/back"));
        IllegalArgumentException ex3 = assertThrows(IllegalArgumentException.class, strategy3::readUser);
        assertEquals("Ввод отменён.", ex3.getMessage());
    }

    @Test
    void fillReadsMultipleUsersAndPrintsProgress() {
        Scanner scanner = scannerFromLines(
                "Alex", "M", "20",
                "Elena", "F", "28"
        );
        ManualFillStrategy strategy = new ManualFillStrategy(scanner);

        List<User> users = strategy.fill(2);

        assertEquals(2, users.size());
        assertEquals(User.builder().nickname("Alex").gender(User.MALE).age(20).build(), users.get(0));
        assertEquals(User.builder().nickname("Elena").gender(User.FEMALE).age(28).build(), users.get(1));

        String consoleOutput = outputStream.toString(StandardCharsets.UTF_8);
        assertTrue(consoleOutput.contains("Пользователь 1 из 2"));
        assertTrue(consoleOutput.contains("Пользователь 2 из 2"));
    }
}
