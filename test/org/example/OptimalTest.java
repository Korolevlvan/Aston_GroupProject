package org.example;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class OptimalTest {

    @Test
    void countReturnsZeroForNullOrEmptyCollection() throws InterruptedException {
        assertEquals(0, Optimal.count(null, "A"));
        assertEquals(0, Optimal.count(Collections.emptyList(), "A"));
        assertEquals(0, Optimal.count(new HashSet<>(), "A"));
    }

    @Test
    void countWithRandomAccessList() throws InterruptedException {
        //ArrayList реализует RandomAccess — пойдёт по быстрой ветке
        List<String> list = new ArrayList<>(List.of("apple", "banana", "apple", "cherry", "apple"));

        assertEquals(3, Optimal.count(list, "apple"));
        assertEquals(1, Optimal.count(list, "banana"));
        assertEquals(0, Optimal.count(list, "orange"));
    }

    @Test
    void countWithNonRandomAccessCollection() throws InterruptedException {
        //LinkedList не реализует RandomAccess — сработает ветка с CustomList.copyOf(...)
        List<Integer> linkedList = new LinkedList<>(List.of(10, 20, 10, 30, 10, 10));
        assertEquals(4, Optimal.count(linkedList, 10));

        //Set тоже пойдёт через CustomList.copyOf(...)
        Set<String> set = new HashSet<>(Set.of("one", "two", "three"));
        assertEquals(1, Optimal.count(set, "two"));
        assertEquals(0, Optimal.count(set, "four"));
    }

    @Test
    void countHandlesNullTargetAndNullElements() throws InterruptedException {
        List<String> listWithNulls = Arrays.asList("A", null, "B", null, null);

        assertEquals(3, Optimal.count(listWithNulls, null));
        assertEquals(1, Optimal.count(listWithNulls, "A"));
    }

    @Test
    void countRandomAccessSingleAndMultipleElements() throws InterruptedException {
        //Граничный случай: size < 2 (выполняется в текущем потоке без пула)
        assertEquals(0, Optimal.countRandomAccess(Collections.emptyList(), "X"));
        assertEquals(1, Optimal.countRandomAccess(List.of("X"), "X"));
        assertEquals(0, Optimal.countRandomAccess(List.of("Y"), "X"));

        //Граничный случай: size == 2 и больше (запускается ExecutorService на 2 потока)
        assertEquals(2, Optimal.countRandomAccess(List.of("X", "X"), "X"));
        assertEquals(1, Optimal.countRandomAccess(List.of("X", "Y", "Z"), "Y"));
    }

    @Test
    void countRandomAccessThrowsIllegalStateExceptionWhenTaskFails() {
        //Искусственный список, который бросает исключение при обращении по индексу
        List<String> brokenList = new ArrayList<>(List.of("A", "B", "C")) {
            @Override
            public String get(int index) {
                throw new RuntimeException("Сбой чтения элемента");
            }
        };

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> Optimal.countRandomAccess(brokenList, "A")
        );
        assertEquals("Ошибка в потоке подсчёта", exception.getMessage());
        assertNotNull(exception.getCause());
    }

    @Test
    void countAndPrintOutputsCorrectMessageAndReturnsCount() throws InterruptedException {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputStream));

        try {
            List<String> items = List.of("Java", "Kotlin", "Java");
            long count = Optimal.countAndPrint(items, "Java");

            assertEquals(2, count);
            String expectedOutput = "Количество вхождений элемента [Java]: 2" + System.lineSeparator();
            assertEquals(expectedOutput, outputStream.toString());
        } finally {
            //Обязательно возвращаем стандартный поток вывода
            System.setOut(originalOut);
        }
    }
}
