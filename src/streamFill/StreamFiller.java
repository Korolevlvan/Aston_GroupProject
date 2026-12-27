package streamFill;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class StreamFiller {
    private StreamFiller() {
    }

    public static <T> CustomList<T> fromFile(Path path, Function<String, T> parser, int count) {
        checkCount(count);
        if (!Files.isRegularFile(path)) {
            throw new IllegalArgumentException("Файл не найден или указан каталог: " + path);
        }
        try (Stream<String> lines = Files.lines(path)) {
            CustomList<T> result = lines
                    .map(line -> line.startsWith("\uFEFF") ? line.substring(1) : line)
                    .map(String::trim)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                    .map(line -> tryParse(parser, line))
                    .filter(Objects::nonNull)
                    .limit(count)
                    .collect(Collectors.toCollection(CustomList::new));

            if (result.size() < count) {
                throw new IllegalArgumentException("Запрошено записей: " + count
                        + ". В файле корректных записей: " + result.size()
                        + ". Выберите другой файл или уменьшите количество.");
            }
            return result;
        } catch (IOException e) {
            throw new UncheckedIOException("Ошибка чтения файла " + path, e);
        }
    }

    public static <T> CustomList<T> random(Supplier<T> generator, int count) {
        checkCount(count);
        return Stream.generate(generator)
                .limit(count)
                .collect(Collectors.toCollection(CustomList::new));
    }

    public static <T> CustomList<T> manual(IntFunction<T> reader, int count) {
        checkCount(count);
        return IntStream.range(0, count)
                .mapToObj(reader)
                .collect(Collectors.toCollection(CustomList::new));
    }

    private static void checkCount(int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("Количество элементов должно быть больше 0.");
        }
    }

    private static <T> T tryParse(Function<String, T> parser, String line) {
        try {
            return parser.apply(line);
        } catch (IllegalArgumentException e) {
            System.out.println("Пропущена строка [" + line + "]. " + e.getMessage());
            return null;
        }
    }
}
