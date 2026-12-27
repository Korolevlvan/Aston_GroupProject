package streamFill;

import java.util.AbstractList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Objects;
import java.util.RandomAccess;
import java.util.stream.Collectors;

public class CustomList<E> extends AbstractList<E> implements RandomAccess {
    private static final int INITIAL_CAPACITY = 10;

    private Object[] elements = new Object[INITIAL_CAPACITY];
    private int size;

    public static <T> CustomList<T> copyOf(Collection<? extends T> source) {
        return source.stream().collect(Collectors.toCollection(CustomList::new));
    }

    @Override
    public void add(int index, E element) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Индекс " + index + ", размер " + size);
        }
        if (size == elements.length) {
            elements = Arrays.copyOf(elements, elements.length * 2);
        }
        if (index < size) {
            System.arraycopy(elements, index, elements, index + 1, size - index);
        }
        elements[index] = element;
        size++;
        modCount++;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E get(int index) {
        Objects.checkIndex(index, size);
        return (E) elements[index];
    }

    @Override
    public E set(int index, E element) {
        E previous = get(index);
        elements[index] = element;
        return previous;
    }

    @Override
    public E remove(int index) {
        E previous = get(index);
        System.arraycopy(elements, index + 1, elements, index, size - index - 1);
        elements[--size] = null;
        modCount++;
        return previous;
    }

    @Override
    public int size() {
        return size;
    }
}
