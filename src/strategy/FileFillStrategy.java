package strategy;

import model.User;
import streamFill.StreamFiller;
import streamFill.UserFiller;

import java.nio.file.Path;
import java.util.List;

public class FileFillStrategy implements DataFillStrategy {
    private final Path filePath;

    public FileFillStrategy(String filePath) {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("Путь к файлу не может быть пустым.");
        }
        this.filePath = Path.of(filePath.trim());
    }

    @Override
    public List<User> fill(int count) {
        return StreamFiller.fromFile(filePath, UserFiller::parse, count);
    }
}
