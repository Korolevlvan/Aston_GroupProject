package strategy;

import model.User;

import java.util.List;
import java.util.Objects;

public class DataFillerContext {
    private DataFillStrategy strategy;

    public void setStrategy(DataFillStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "Стратегия не может быть null");
    }

    public List<User> executeFill(int count) {
        if (strategy == null) {
            throw new IllegalStateException("Стратегия заполнения не установлена!");
        }
        return strategy.fill(count);
    }
}
package strategy;

import model.User;

import java.util.List;
import java.util.Objects;

public class DataFillerContext {
    private DataFillStrategy strategy;

    public void setStrategy(DataFillStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "Стратегия не может быть null");
    }

    public List<User> executeFill(int count) {
        if (strategy == null) {
            throw new IllegalStateException("Стратегия заполнения не установлена!");
        }
        return strategy.fill(count);
    }
}
