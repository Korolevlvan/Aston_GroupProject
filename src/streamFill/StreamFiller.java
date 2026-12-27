package streamFill;
//кастомная коллекция
//import collection.CustomList;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

public final class StreamFiller {
    private StreamFiller(){
    }

    public static <T> CustomList<T> fromFile(Path path, Function<String, T> parser,int count){
        try(Stream<String> lines = Files.lines(path)){
            return lines
                    .filter(line-> !line.isBlank())
                    .map(line -> tryParse(parser, line))
                    .flatMap(Optional::stream)
                    .limit(count)
                    .collect(CustomList::new, CustomList::add, CustomList::addAll);
        }catch(IOException e){
            throw new UncheckedIOException("Файл не читается: " + path, e);
        }
    }
    // рандомные заведомо подхрдящие
    public static <T> CustomList<T> random(Supplier<T> generator, int count){
        return Stream.generate(generator)
                .limit(count)
                .collect(CustomList::new, CustomList::add, CustomList::addAll);
    }
    //руковвод
    public static <T> CustomList<T> manual(Scanner scanner, Function<String, T> parser, int count) {
        return Stream.generate(scanner::nextLine)
                .map(line -> tryParse(parser, line))
                .flatMap(Optional::stream)
                .limit(count)
                .collect(CustomList::new, CustomList::add, CustomList::addAll);
    }
    private static <T> Optional<T> tryParse(Function<String, T> parser, String line) {
        try {
            return Optional.of(parser.apply(line));
        } catch (IllegalArgumentException e) {
            System.out.println("Пропущена некорректная запись: " + e.getMessage());
            return Optional.empty();
        }
    }
}
