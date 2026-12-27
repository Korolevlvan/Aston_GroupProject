package strategy;

import model.User;

import java.util.List;

public interface DataFillStrategy {
    List<User> fill(int count);
}
