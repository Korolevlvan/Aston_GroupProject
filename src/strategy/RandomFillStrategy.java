package strategy;

import model.User;
import streamFill.StreamFiller;
import streamFill.UserFiller;

import java.util.List;

public class RandomFillStrategy implements DataFillStrategy {
    @Override
    public List<User> fill(int count) {
        return StreamFiller.random(UserFiller::random, count);
    }
}
