package sorting;

import streamFill.CustomList;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;

public final class Sort {
    private Sort() {
    }

    public static <T> void sort(List<T> list, Comparator<T> comparator) {
        if (list == null || list.size() < 2) {
            return;
        }
        List<T> buffer = CustomList.copyOf(list);
        mergeSort(list, buffer, 0, list.size() - 1, comparator);
    }

    private static <T> void mergeSort(List<T> list, List<T> buffer, int left, int right,
                                      Comparator<T> comparator) {
        if (left >= right) {
            return;
        }
        int mid = left + (right - left) / 2;
        mergeSort(list, buffer, left, mid, comparator);
        mergeSort(list, buffer, mid + 1, right, comparator);
        merge(list, buffer, left, mid, right, comparator);
    }

    private static <T> void merge(List<T> list, List<T> buffer, int left, int mid, int right,
                                  Comparator<T> comparator) {
        for (int i = left; i <= right; i++) {
            buffer.set(i, list.get(i));
        }
        int i = left;
        int j = mid + 1;
        for (int k = left; k <= right; k++) {
            if (i > mid) {
                list.set(k, buffer.get(j++));
            } else if (j > right || comparator.compare(buffer.get(i), buffer.get(j)) <= 0) {
                list.set(k, buffer.get(i++));
            } else {
                list.set(k, buffer.get(j++));
            }
        }
    }

    public static <T> void sortByEvenField(List<T> list, ToIntFunction<T> fieldExtractor,
                                            Comparator<T> comparator) {
        if (list == null || list.size() < 2) {
            return;
        }
        List<T> evens = list.stream()
                .filter(item -> fieldExtractor.applyAsInt(item) % 2 == 0)
                .collect(Collectors.toCollection(CustomList::new));
        sort(evens, comparator);

        // Возвращаем отсортированные элементы только на места с чётными значениями.
        Iterator<T> sorted = evens.iterator();
        for (int i = 0; i < list.size(); i++) {
            if (fieldExtractor.applyAsInt(list.get(i)) % 2 == 0) {
                list.set(i, sorted.next());
            }
        }
    }
}
