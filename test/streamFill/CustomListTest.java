package streamFill;

import org.junit.jupiter.api.Test;

import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.RandomAccess;

import static org.junit.jupiter.api.Assertions.*;

class CustomListTest {

    @Test
    void newListIsEmptyAndImplementsRandomAccess() {
        CustomList<String> list = new CustomList<>();

        assertTrue(list instanceof RandomAccess);
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());
    }

    @Test
    void copyOfCreatesIndependentCopyWithSameElements() {
        List<String> source = List.of("A", "B", "C");
        CustomList<String> copy = CustomList.copyOf(source);

        assertEquals(3, copy.size());
        assertEquals(List.of("A", "B", "C"), copy);

        //Изменение копии не влияет на исходную коллекцию
        copy.add("D");
        assertEquals(4, copy.size());
        assertEquals(3, source.size());
    }

    @Test
    void copyOfThrowsNullPointerExceptionWhenSourceIsNull() {
        assertThrows(NullPointerException.class, () -> CustomList.copyOf(null));
    }

    @Test
    void addAtEndAndByIndexShiftsElementsCorrectly() {
        CustomList<String> list = new CustomList<>();
        list.add("B");       // [B]
        list.add(0, "A");    //вставка в начало -> [A, B]
        list.add(2, "D");    //вставка в конец -> [A, B, D]
        list.add(2, "C");    //вставка в середину -> [A, B, C, D]

        assertEquals(4, list.size());
        assertEquals(List.of("A", "B", "C", "D"), list);
    }

    @Test
    void addGrowsCapacityBeyondInitialLimit() {
        CustomList<Integer> list = new CustomList<>();

        //Добавляем больше элементов, чем INITIAL_CAPACITY (10)
        for (int i = 0; i < 25; i++) {
            list.add(i);
        }

        assertEquals(25, list.size());
        for (int i = 0; i < 25; i++) {
            assertEquals(i, list.get(i));
        }
    }

    @Test
    void addThrowsIndexOutOfBoundsExceptionOnInvalidIndex() {
        CustomList<String> list = new CustomList<>();
        list.add("One");

        IndexOutOfBoundsException negativeEx = assertThrows(
                IndexOutOfBoundsException.class,
                () -> list.add(-1, "Zero")
        );
        assertEquals("Индекс -1, размер 1", negativeEx.getMessage());

        IndexOutOfBoundsException tooLargeEx = assertThrows(
                IndexOutOfBoundsException.class,
                () -> list.add(2, "Two")
        );
        assertEquals("Индекс 2, размер 1", tooLargeEx.getMessage());
    }

    @Test
    void getAndSetWorkProperlyAndCheckBounds() {
        CustomList<String> list = new CustomList<>();
        list.add("First");
        list.add(null); //проверка поддержки null

        assertEquals("First", list.get(0));
        assertNull(list.get(1));

        String previous = list.set(0, "Updated");
        assertEquals("First", previous);
        assertEquals("Updated", list.get(0));

        assertThrows(IndexOutOfBoundsException.class, () -> list.get(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(2));
        assertThrows(IndexOutOfBoundsException.class, () -> list.set(2, "Fail"));
    }

    @Test
    void removeDeletesElementShiftsTailAndReturnsPrevious() {
        CustomList<String> list = CustomList.copyOf(List.of("A", "B", "C", "D"));

        //Удаление из середины
        String removedMiddle = list.remove(1);
        assertEquals("B", removedMiddle);
        assertEquals(List.of("A", "C", "D"), list);

        //Удаление первого элемента
        String removedFirst = list.remove(0);
        assertEquals("A", removedFirst);
        assertEquals(List.of("C", "D"), list);

        //Удаление последнего элемента
        String removedLast = list.remove(1);
        assertEquals("D", removedLast);
        assertEquals(List.of("C"), list);
        assertEquals(1, list.size());

        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(1));
    }

    @Test
    void iteratorDetectsConcurrentModification() {
        CustomList<String> list = CustomList.copyOf(List.of("A", "B", "C"));
        Iterator<String> iterator = list.iterator();

        assertEquals("A", iterator.next());
        list.add("D"); //модификация списка в обход итератора увеличивает modCount

        assertThrows(ConcurrentModificationException.class, iterator::next);
    }
}
