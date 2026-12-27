package streamFill;

import java.util.AbstractList;
import java.util.Arrays;

public class CustomList<E> extends AbstractList<E> {
    private static final int INITIAL_CAPACITY = 10;

    private Object[] elements = new Object[INITIAL_CAPACITY];
    private int size;

    @Override
    public boolean add(E element) {
        if (size == elements.length) {
            elements = Arrays.copyOf(elements, elements.length * 2);
        }
        elements[size++] = element;
        modCount++;
        return true;
    }

    public void addAll(CustomList<E> other) {
        for (E element : other) {
            add(element);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public E get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Индекс: " + index + ", размер: " + size);
        }
        return (E) elements[index];
    }

    @Override
    @SuppressWarnings("unchecked")
    public E set(int index, E element) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Индекс: " + index + ", размер: " + size);
        }
        E previous = (E) elements[index];
        elements[index] = element;
        return previous;
    }

    @Override
    public int size() {
        return size;
    }
}
