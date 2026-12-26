package org.example;


import java.util.*;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.atomic.LongAdder;

public class Optimal {
    //Многопоточно подсчитывает количество вхождений target в коллекцию
    //с минимальным расходом RAM
    public static <T> void countAndPrint(Collection<T> collection, T target) throws InterruptedException {
        // Быстрая проверка на пустоту
        if (collection == null || collection.isEmpty()) {
            System.out.println("Количество вхождений элемента [" + target + "]: 0");
            return;
        }
        long count;
        //Проверяем является ли коллекция списком
        if (collection instanceof List<T> list && collection instanceof RandomAccess) {
            //Если да — используем наш ручной метод без выделения памяти под итераторы и сплитераторы
            count = countRandomAccess(list, target);
        } else {
            //Если это LinkedList, HashSet или TreeSet (где get(index) работает медленно или отсутствует)
            //используем parallelStream(). Он переиспользует общий системный пул ForkJoinPool.commonPool()
            //не создавая новых потоков в памяти
            count = collection.parallelStream()
                    .filter(element  -> Objects.equals(element, target))
                    .count();
        }
        System.out.println("Количество вхождений элемента [" + target + "]: " + count);
    }

    //Подсчитываем вхождения в списках с быстрым доступом по индексу (RandomAccess)
    //экономит память за счёт передачи в потоки только примитивных индексов (start, end)
    public static <T> long countRandomAccess(List<T> list, T target) throws InterruptedException {
        int size = list.size();
        //Узнаём количество доступных логических ядер процессора
        int cores = Runtime.getRuntime().availableProcessors();

//Порог отсечения: если элементов меньше 10 000 или доступно всего 1 ядро, многопоточность не запускаем
        if (size < 10_000 || cores == 1) {

            return countRange(list, target, 0, size);

        }

        //Вычислительная задача, где нет смысла создавать потоков больше, чем ядер у процессора
        int partitions = Math.min(cores, size);
        //Вычисляем диапазон индексов
        int chunkSize = (size + partitions - 1) / partitions;
        //Используем LongAdder, он снижает конкуренцию за память, распределяя счетчики по ячейкам и суммируя их в конце
        LongAdder totalCount = new LongAdder();

        //Используем StructuredTaskScope.open() для запуска виртуальных потоков
        //Java 25 Structured Concurrency: открываем область видимости для виртуальных потоков
        //виртуальные потоки занимают сотни байт в Heap вместо ~1 МБ нативного стека ОС
        //блок try-with-resources гарантирует, что все ресурсы освободятся сразу после выхода
        try (var scope = StructuredTaskScope.open()) {
            for (int i = 0; i < partitions; i++) {
                //Вычисляем границы индексов для текущего потока (только примитивы int, 0 байт в Heap)
                final int start = i * chunkSize;
                final int end = Math.min(start + chunkSize, size);
                //Если весь список уже распределён по предыдущим потокам, прерываем цикл
                if (start >= end) {
                    break;
                }
                //Запускаем виртуальный поток для обработки своего диапазона [start, end)
                scope.fork(() -> {
                    totalCount.add(countRange(list, target, start, end));
                });
            }
            //Блокируем текущий поток до тех пор, пока все запущенные виртуальные потоки не завершат работу
            scope.join();
        }
        //Собираем итоговую сумму из всех ячеек LongAdder
        return totalCount.sum();
    }

    //Изолированный цикл подсчета, все вычисления идут в регистрах процессора
    private static <T> long countRange(List<T> list, T target, int start, int end) {
        //Локальный примитив хранится в стеке потока, то есть в регистре CPU
        long localCount = 0;
        //Выносим проверку за пределы цикла чтобы не проверять на каждой итерации
    if (target == null) {
        for (int i = start; i < end; i++) {
            if (list.get(i) == null) localCount++;
        }
    } else {
        for (int i = start; i <end; i++){
            if (target.equals(list.get(i))) localCount++;
        }
    }
    return localCount;
    }
    //Запуск и проверка
    public static void main(String[] args) throws InterruptedException {
        List<String> items = new ArrayList<>(1_000_000);
        for (int i = 0; i < 1_000_000; i++) {
            items.add(i % 10 == 0 ? "TARGET" : "OTHER");
        }
        countAndPrint(items,"TARGET"); //Выведет количество вхождений элемента TARGET
    }
}



