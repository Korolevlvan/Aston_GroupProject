import model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    @TempDir
    Path tempDir;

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

    private String runAppWithCommands(String... commands) {
        String input = String.join(System.lineSeparator(), commands) + System.lineSeparator();
        Scanner scanner = new Scanner(input);
        new Main(scanner).run();
        return outputStream.toString(StandardCharsets.UTF_8);
    }

    @Test
    void exitImmediatelyAndHandleClosedStream() {
        //Штатный выход по команде 0
        String out1 = runAppWithCommands("0");
        assertTrue(out1.contains("Список пуст"));
        assertTrue(out1.contains("Работа завершена."));

        //Внезапное закрытие потока ввода (NoSuchElementException)
        outputStream.reset();
        Scanner emptyScanner = new Scanner("");
        new Main(emptyScanner).run();
        assertTrue(outputStream.toString(StandardCharsets.UTF_8).contains("Поток ввода закрыт."));
    }

    @Test
    void actionsOnEmptyListShowWarningsAndErrors() {
        String out = runAppWithCommands(
                "99", //несуществующий пункт меню
                "2",  //показать пустой список
                "3",  //сортировать пустой список
                "5",  //подсчёт в пустом списке
                "6",  //запись пустого списка в файл
                "7",  //запись результата подсчёта без предварительного подсчёта
                "0"
        );

        assertTrue(out.contains("Выберите пункт от 0 до 7."));
        assertTrue(out.contains("Сначала заполните список в пункте 1."));
        assertTrue(out.contains("Сначала выполните подсчёт в пункте 5."));
    }

    @Test
    void manualFillSortingAndPreviewTruncation() {
        //Заполняем вручную 2 пользователями, проверяем валидацию count и обе сортировки
        String out = runAppWithCommands(
                "1",        //Заполнить список
                "1",        //Вручную
                "abc",      //Ошибка ввода количества
                "-2",       //Ошибка ввода количества (<= 0)
                "2",        //Корректное количество: 2
                "Zoe", "F", "30",
                "Alex", "M", "25",
                "2",        //Показать целиком
                "3",        //Сортировка по всем полям (Alex 25 должен стать первым)
                "4",        //Сортировка только чётных возрастов (Zoe 30 остаётся на месте, Alex 25 нечётный)
                "0"
        );

        assertTrue(out.contains("Введите целое положительное число."));
        assertTrue(out.contains("Количество должно быть больше нуля."));
        assertTrue(out.contains("По никнейму, полу и возрасту. Записей: 2"));
        assertTrue(out.contains("Сортировка по чётному возрасту. Записей: 2"));
    }

    @Test
    void randomFillShowsPreviewLimitWhenMoreThan15Records() {
        String out = runAppWithCommands(
                "1",  //Заполнить список
                "2",  //Случайно
                "17", //Больше PREVIEW_SIZE (15)
                "0"
        );

        assertTrue(out.contains("Показано 15 из 17. Весь список — пункт 2."));
        assertTrue(out.contains("Исходный порядок. Записей: 17"));
    }

    @Test
    void fileFillCountAndSaveResultsToFile() throws IOException {
        Path sourceFile = tempDir.resolve("input_users.txt");
        Files.write(sourceFile, List.of(
                "Ivan;" + User.MALE + ";20",
                "Anna;" + User.FEMALE + ";22",
                "Ivan;" + User.MALE + ";20"
        ), StandardCharsets.UTF_8);

        Path outputFile = tempDir.resolve("results_test.txt");

        String out = runAppWithCommands(
                "1",                        //Заполнить список
                "3",                        //Из файла
                "3",                        //Количество: 3
                sourceFile.toString(),      //Путь к входному файлу
                "5",                        //Подсчитать вхождения
                "Ivan", "M", "20",          //Искомый пользователь (встречается 2 раза)
                "6",                        //Дописать список в файл
                outputFile.toString(),      //Путь для записи
                "7",                        //Дописать результат подсчёта в файл
                outputFile.toString(),      //Путь для записи
                "0"
        );

        assertTrue(out.contains("Количество вхождений элемента [User{nickname='Ivan', gender=MALE, age=20}]: 2"));
        assertTrue(out.contains("Список добавлен в"));
        assertTrue(out.contains("Результат добавлен в"));

        //Проверяем реальное содержимое выходного файла
        assertTrue(Files.exists(outputFile));
        List<String> fileLines = Files.readAllLines(outputFile, StandardCharsets.UTF_8);
        assertTrue(fileLines.contains("# Исходный порядок. Записей: 3"));
        assertTrue(fileLines.contains("Ivan;" + User.MALE + ";20"));
        assertTrue(fileLines.contains("# Ivan;" + User.MALE + ";20 | Количество вхождений: 2"));
    }

    @Test
    void backCommandCancelsOperationAndKeepsPreviousState() {
        String out = runAppWithCommands(
                "1",       //Заполнить список
                "1",       //Вручную
                "1",       //1 пользователь
                "Max", "M", "18",
                "1",       //Повторно заходим в заполнение
                "1",       //Вручную
                "2",       //2 пользователя
                "/back",   //Отмена на вводе никнейма
                "0"
        );

        assertTrue(out.contains("Ввод отменён."));
        //Исходный список из 1 пользователя (Max) не должен перезаписаться
        assertTrue(out.contains("Исходный порядок. Записей: 1"));
    }

    @Test
    void handlesFileErrorsGracefullyWithoutCrashing() {
        Path missingInput = tempDir.resolve("no_such_file.txt");

        String out = runAppWithCommands(
                "1",                     //Заполнить список
                "3",                     //Из файла
                "1",                     //1 запись
                missingInput.toString(), //Несуществующий файл -> IllegalArgumentException
                "0"
        );

        assertTrue(out.contains("Файл не найден или указан каталог:"));
        assertTrue(out.contains("Работа завершена."));
    }
}
