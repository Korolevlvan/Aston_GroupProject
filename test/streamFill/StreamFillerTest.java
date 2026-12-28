package streamFill;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class StreamFillerTest {

    @TempDir
    Path tempDir;

    @Test
    void checkCountThrowsWhenCountIsZeroOrNegative() {
        Path dummyFile = tempDir.resolve("dummy.txt");

        for (int invalidCount : List.of(0, -1, -100)) {
            IllegalArgumentException fileEx = assertThrows(
                    IllegalArgumentException.class,
                    () -> StreamFiller.fromFile(dummyFile, s -> s, invalidCount)
            );
            assertEquals("Количество элементов должно быть больше 0.", fileEx.getMessage());

            IllegalArgumentException randomEx = assertThrows(
                    IllegalArgumentException.class,
                    () -> StreamFiller.random(() -> "item", invalidCount)
            );
            assertEquals("Количество элементов должно быть больше 0.", randomEx.getMessage());

            IllegalArgumentException manualEx = assertThrows(
                    IllegalArgumentException.class,
                    () -> StreamFiller.manual(i -> "item_" + i, invalidCount)
            );
            assertEquals("Количество элементов должно быть больше 0.", manualEx.getMessage());
        }
    }

    @Test
    void fromFileThrowsWhenFileMissingOrIsDirectory() {
        Path missingFile = tempDir.resolve("not_exists.txt");

        IllegalArgumentException missingEx = assertThrows(
                IllegalArgumentException.class,
                () -> StreamFiller.fromFile(missingFile, s -> s, 1)
        );
        assertTrue(missingEx.getMessage().startsWith("Файл не найден или указан каталог:"));

        IllegalArgumentException dirEx = assertThrows(
                IllegalArgumentException.class,
                () -> StreamFiller.fromFile(tempDir, s -> s, 1)
        );
        assertTrue(dirEx.getMessage().startsWith("Файл не найден или указан каталог:"));
    }

    @Test
    void fromFileHandlesBomCommentsBlankLinesInvalidLinesAndLimitsCount() throws IOException {
        Path file = tempDir.resolve("data.txt");
        Files.write(file, List.of(
                "\uFEFF  10  ",          //строка с UTF-8 BOM и пробелами
                "",                      //пустая строка
                "   ",                   //пробельная строка
                "# Комментарий",         //комментарий
                "   # Ещё комментарий",  //комментарий с отступом
                "invalid_number",        //битая строка (парсер кинет IllegalArgumentException)
                "20",                    //валидная строка
                "30"                     //лишняя валидная строка (не должна попасть из-за limit(2))
        ), StandardCharsets.UTF_8);

        PrintStream originalOut = System.out;
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputStream, true, StandardCharsets.UTF_8));

        try {
            CustomList<Integer> result = StreamFiller.fromFile(file, line -> {
                try {
                    return Integer.parseInt(line);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Не число");
                }
            }, 2);

            assertEquals(List.of(10, 20), result);

            String consoleOutput = outputStream.toString(StandardCharsets.UTF_8);
            assertTrue(consoleOutput.contains("Пропущена строка [invalid_number]. Не число"));
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    void fromFileThrowsWhenValidRecordsAreLessThanRequestedCount() throws IOException {
        Path file = tempDir.resolve("few_records.txt");
        Files.write(file, List.of(
                "# Только одна валидная запись",
                "valid_item",
                "broken_item"
        ), StandardCharsets.UTF_8);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> StreamFiller.fromFile(file, line -> {
                    if (line.equals("broken_item")) {
                        throw new IllegalArgumentException("Ошибка парсинга");
                    }
                    return line;
                }, 3)
        );

        assertEquals(
                "Запрошено записей: 3. В файле корректных записей: 1. Выберите другой файл или уменьшите количество.",
                exception.getMessage()
        );
    }

    @Test
    void randomGeneratesExactNumberOfElements() {
        AtomicInteger counter = new AtomicInteger(1);
        CustomList<String> result = StreamFiller.random(() -> "val_" + counter.getAndIncrement(), 4);

        assertEquals(4, result.size());
        assertEquals(List.of("val_1", "val_2", "val_3", "val_4"), result);
    }

    @Test
    void manualPassesSequentialIndicesFromZeroToCountMinusOne() {
        CustomList<String> result = StreamFiller.manual(index -> "User_" + index, 3);

        assertEquals(3, result.size());
        assertEquals(List.of("User_0", "User_1", "User_2"), result);
    }
}
