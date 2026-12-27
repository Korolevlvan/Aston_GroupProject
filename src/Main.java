import model.User;
import org.example.Optimal;
import output.ResultWriter;
import sorting.Sort;
import strategy.DataFillerContext;
import strategy.FileFillStrategy;
import strategy.ManualFillStrategy;
import strategy.RandomFillStrategy;
import streamFill.CustomList;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {
    private static final int PREVIEW_SIZE = 15;
    private final Scanner scanner;
    private final DataFillerContext context = new DataFillerContext();
    private final ManualFillStrategy manual;

    private List<User> original = new CustomList<>();
    private List<User> users = original;
    private String order = "Исходный порядок";
    private User lastTarget;
    private long lastCount;

    Main(Scanner scanner) {
        this.scanner = scanner;
        this.manual = new ManualFillStrategy(scanner);
    }

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            new Main(scanner).run();
        }
    }

    void run() {
        while (true) {
            printMenu();
            try {
                String choice = readLine("Ваш выбор: ");
                if (choice.equals("0")) {
                    System.out.println("Работа завершена.");
                    return;
                }
                execute(choice);
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println(e.getMessage());
            } catch (UncheckedIOException e) {
                System.out.println("Ошибка чтения файла. Проверьте путь и кодировку UTF-8. "
                        + e.getCause().getMessage());
            } catch (IOException e) {
                System.out.println("Ошибка записи в файл: " + e.getMessage());
            } catch (InterruptedException e) {
                System.out.println("Подсчёт прерван.");
            } catch (NoSuchElementException e) {
                // Ввод закрыт терминалом или закончился файл с командами.
                System.out.println("\nПоток ввода закрыт.");
                return;
            }
        }
    }

    private void printMenu() {
        System.out.println("\n=== Пользователи ===");
        System.out.println(users.isEmpty() ? "Список пуст" : order + ". Записей: " + users.size());
        System.out.println("1. Заполнить новый список");
        System.out.println("2. Показать текущий список целиком");
        System.out.println("3. Сортировать по никнейму, полу и возрасту");
        System.out.println("4. Сортировать чётные значения возраста, оставив нечётные на месте");
        System.out.println("5. Подсчитать вхождения пользователя");
        System.out.println("6. Дописать текущий список в файл");
        System.out.println("7. Дописать последний результат подсчёта в файл");
        System.out.println("0. Выход");
    }

    private void execute(String choice) throws IOException, InterruptedException {
        switch (choice) {
            case "1" -> fillUsers();
            case "2" -> {
                requireUsers();
                printUsers(users.size());
            }
            case "3", "4" -> {
                requireUsers();
                sortUsers(choice.equals("4"));
            }
            case "5" -> {
                requireUsers();
                System.out.println("Введите все три поля для сравнения. Отмена: /back");
                User target = manual.readUser();
                lastCount = Optimal.countAndPrint(users, target);
                lastTarget = target;
            }
            case "6" -> {
                requireUsers();
                Path path = outputPath();
                ResultWriter.appendUsers(path, users, order);
                System.out.println("Список добавлен в " + path.toAbsolutePath());
            }
            case "7" -> {
                if (lastTarget == null) {
                    System.out.println("Сначала выполните подсчёт в пункте 5.");
                    return;
                }
                Path path = outputPath();
                ResultWriter.appendCount(path, lastTarget, lastCount);
                System.out.println("Результат добавлен в " + path.toAbsolutePath());
            }
            default -> System.out.println("Выберите пункт от 0 до 7.");
        }
    }

    private void fillUsers() {
        System.out.println("1. Вручную   2. Случайно   3. Из файла   0. Назад");
        String mode = readLine("Способ заполнения: ");
        if (mode.equals("0")) {
            return;
        }
        if (!mode.equals("1") && !mode.equals("2") && !mode.equals("3")) {
            System.out.println("Неизвестный способ заполнения.");
            return;
        }
        System.out.println("Для отмены введите /back.");
        int count = readCount();
        switch (mode) {
            case "1" -> context.setStrategy(manual);
            case "2" -> context.setStrategy(new RandomFillStrategy());
            case "3" -> context.setStrategy(new FileFillStrategy(readLine("Путь к файлу UTF-8: ")));
        }

        // Заменяем текущие данные только после успешного ввода всех записей.
        original = context.executeFill(count);
        users = original;
        order = "Исходный порядок";
        lastTarget = null;
        printUsers(PREVIEW_SIZE);
    }

    private void sortUsers(boolean onlyEven) {
        // Оба режима начинают с исходного порядка, даже если уже была другая сортировка.
        users = CustomList.copyOf(original);
        if (onlyEven) {
            Sort.sortByEvenField(users, User::getAge, User.BY_AGE);
            order = "Сортировка по чётному возрасту";
        } else {
            Sort.sort(users, User.BY_ALL_FIELDS);
            order = "По никнейму, полу и возрасту";
        }
        printUsers(PREVIEW_SIZE);
    }

    private void printUsers(int limit) {
        System.out.printf("%n%-6s %-20s %-7s %s%n", "№", "Никнейм", "Пол", "Возраст");
        for (int i = 0; i < Math.min(limit, users.size()); i++) {
            User user = users.get(i);
            System.out.printf("%-6d %-20s %-7s %d%n",
                    i + 1, user.getNickname(), user.getGender(), user.getAge());
        }
        if (users.size() > limit) {
            System.out.println("Показано " + limit + " из " + users.size() + ". Весь список — пункт 2.");
        }
    }

    private void requireUsers() {
        if (users.isEmpty()) {
            throw new IllegalStateException("Сначала заполните список в пункте 1.");
        }
    }

    private int readCount() {
        while (true) {
            String input = readLine("Количество пользователей: ");
            try {
                int count = Integer.parseInt(input);
                if (count > 0) {
                    return count;
                }
                System.out.println("Количество должно быть больше нуля.");
            } catch (NumberFormatException e) {
                System.out.println("Введите целое положительное число.");
            }
        }
    }

    private Path outputPath() {
        String input = readLine("Путь для записи (Enter — results.txt, /back — отмена): ");
        return Path.of(input.isEmpty() ? "results.txt" : input);
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        if (input.equals("/back")) {
            throw new IllegalArgumentException("Ввод отменён.");
        }
        return input;
    }
}
