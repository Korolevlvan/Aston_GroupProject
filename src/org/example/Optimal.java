package org.example;

import streamFill.CustomList;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.RandomAccess;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class Optimal {
    private Optimal() {
    }

    public static <T> long countAndPrint(Collection<T> collection, T target) throws InterruptedException {
        long result = count(collection, target);
        System.out.println("Количество вхождений элемента [" + target + "]: " + result);
        return result;
    }

    public static <T> long count(Collection<T> collection, T target) throws InterruptedException {
        if (collection == null || collection.isEmpty()) {
            return 0;
        }
        if (collection instanceof List<T> list && list instanceof RandomAccess) {
            return countRandomAccess(list, target);
        }
        return countRandomAccess(CustomList.copyOf(collection), target);
    }

    public static <T> long countRandomAccess(List<T> list, T target) throws InterruptedException {
        int size = list.size();
        if (size < 2) {
            return countRange(list, target, 0, size);
        }

        // У каждого потока свои индексы и свой счётчик. Общий результат получаем после обеих задач.
        int middle = size / 2;
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<Long> left = pool.submit(() -> countRange(list, target, 0, middle));
            Future<Long> right = pool.submit(() -> countRange(list, target, middle, size));
            return left.get() + right.get();
        } catch (ExecutionException e) {
            throw new IllegalStateException("Ошибка в потоке подсчёта", e.getCause());
        } finally {
            pool.shutdownNow();
        }
    }

    private static <T> long countRange(List<T> list, T target, int start, int end) {
        long count = 0;
        for (int i = start; i < end; i++) {
            if (Objects.equals(list.get(i), target)) {
                count++;
            }
        }
        return count;
    }
}
