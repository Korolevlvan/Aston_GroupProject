package sorting;

import model.User;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SortTest {

    @Test
    void sortHandlesNullEmptyAndSingleElement() {
        assertDoesNotThrow(() -> Sort.sort((List<Integer>) null, Comparator.naturalOrder()));

        List<Integer> empty = new ArrayList<>();
        Sort.sort(empty, Comparator.naturalOrder());
        assertTrue(empty.isEmpty());

        List<Integer> single = new ArrayList<>(List.of(42));
        Sort.sort(single, Comparator.naturalOrder());
        assertEquals(List.of(42), single);
    }

    @Test
    void sortOrdersElementsCorrectly() {
        List<Integer> numbers = new ArrayList<>(List.of(5, 1, 9, 3, 7, 2, 8, 4, 6));
        Sort.sort(numbers, Comparator.naturalOrder());
        assertEquals(List.of(1, 2, 3, 4, 5, 6, 7, 8, 9), numbers);

        //Сортировка в обратном порядке и проверка дубликатов
        List<Integer> withDuplicates = new ArrayList<>(List.of(3, 1, 3, 2, 1));
        Sort.sort(withDuplicates, Comparator.reverseOrder());
        assertEquals(List.of(3, 3, 2, 1, 1), withDuplicates);
    }

    @Test
    void sortIsStable() {
        //Проверка стабильности сортировки слиянием (при равных ключах сохраняется исходный порядок)
        User firstAlex = User.builder().nickname("Alex").gender(User.MALE).age(30).build();
        User bob = User.builder().nickname("Bob").gender(User.MALE).age(20).build();
        User secondAlex = User.builder().nickname("Alex").gender(User.FEMALE).age(25).build();

        List<User> users = new ArrayList<>(List.of(firstAlex, bob, secondAlex));
        Sort.sort(users, Comparator.comparing(User::getNickname));

        assertSame(firstAlex, users.get(0));
        assertSame(secondAlex, users.get(1));
        assertSame(bob, users.get(2));
    }

    @Test
    void sortByEvenFieldHandlesNullEmptyAndSingleElement() {
        assertDoesNotThrow(() -> Sort.<Integer>sortByEvenField(null, Integer::intValue, Comparator.naturalOrder()));

        List<Integer> empty = new ArrayList<>();
        Sort.sortByEvenField(empty, Integer::intValue, Comparator.naturalOrder());
        assertTrue(empty.isEmpty());

        List<Integer> single = new ArrayList<>(List.of(7));
        Sort.sortByEvenField(single, Integer::intValue, Comparator.naturalOrder());
        assertEquals(List.of(7), single);
    }

    @Test
    void sortByEvenFieldSortsOnlyEvenElementsAndKeepsOddsInPlace() {
        //Индексы:  0   1   2   3   4   5   6
        //Значения: 8,  5,  4,  3,  0,  9,  2
        //Чётные (8, 4, 0, 2) должны стать -> (0, 2, 4, 8) на своих же позициях (0, 2, 4, 6)
        //Нечётные (5, 3, 9) должны остаться на индексах 1, 3, 5
        List<Integer> numbers = new ArrayList<>(List.of(8, 5, 4, 3, 0, 9, 2));

        Sort.sortByEvenField(numbers, Integer::intValue, Comparator.naturalOrder());

        assertEquals(List.of(0, 5, 2, 3, 4, 9, 8), numbers);
    }

    @Test
    void sortByEvenFieldHandlesNegativeNumbers() {
        //Проверка отрицательных чётных и нечётных чисел (-4 % 2 == 0, -3 % 2 == -1 != 0)
        List<Integer> numbers = new ArrayList<>(List.of(-2, -3, -4, -1, 2));

        Sort.sortByEvenField(numbers, Integer::intValue, Comparator.naturalOrder());

        assertEquals(List.of(-4, -3, -2, -1, 2), numbers);
    }

    @Test
    void sortByEvenFieldWithUsersByAge() {
        User u1 = User.builder().nickname("Zoe").gender(User.FEMALE).age(30).build();  // чётный -> отсортируется
        User u2 = User.builder().nickname("Max").gender(User.MALE).age(25).build();    // нечётный -> останется на месте
        User u3 = User.builder().nickname("Alex").gender(User.MALE).age(20).build();   // чётный -> отсортируется
        User u4 = User.builder().nickname("Ivan").gender(User.MALE).age(19).build();   // нечётный -> останется на месте
        User u5 = User.builder().nickname("Anna").gender(User.FEMALE).age(24).build(); // чётный -> отсортируется

        List<User> users = new ArrayList<>(List.of(u1, u2, u3, u4, u5));

        //Чётные по возрасту пользователи (30, 20, 24) сортируются по никнейму (Alex, Anna, Zoe)
        Sort.sortByEvenField(users, User::getAge, Comparator.comparing(User::getNickname));

        assertEquals(List.of(u3, u2, u5, u4, u1), users);
    }

    @Test
    void sortByEvenFieldWhenAllElementsAreOdd() {
        List<Integer> oddsOnly = new ArrayList<>(List.of(9, 7, 5, 3, 1));
        Sort.sortByEvenField(oddsOnly, Integer::intValue, Comparator.naturalOrder());

        assertEquals(List.of(9, 7, 5, 3, 1), oddsOnly);
    }
}
