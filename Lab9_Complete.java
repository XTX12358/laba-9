import java.lang.annotation.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.io.IOException;
import java.util.stream.Stream;

// Аннотация с целочисленным параметром
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@interface Repeat {
    int value();
}

// Класс с аннотированными методами
class AnnotatedClass {
    // Публичные методы
    @Repeat(3)
    public void publicMethod1(String message) {
        System.out.println("Public Method 1: " + message);
    }

    public void publicMethod2(int number) {
        System.out.println("Public Method 2: " + number);
    }

    // Защищенные методы
    @Repeat(2)
    protected void protectedMethod1(String text) {
        System.out.println("Protected Method 1: " + text);
    }

    @Repeat(4)
    protected void protectedMethod2(double value) {
        System.out.println("Protected Method 2: " + value);
    }

    // Приватные методы
    @Repeat(1)
    private void privateMethod1(boolean flag) {
        System.out.println("Private Method 1: " + flag);
    }

    private void privateMethod2() {
        System.out.println("Private Method 2 (без аннотации)");
    }

    @Repeat(5)
    private void privateMethod3(int x, int y) {
        System.out.println("Private Method 3: " + x + " + " + y + " = " + (x + y));
    }
}

// Класс для вызова аннотированных методов
class AnnotationProcessor {
    public void processAnnotatedMethods() {
        try {
            AnnotatedClass obj = new AnnotatedClass();
            Class<?> clazz = obj.getClass();
            Method[] methods = clazz.getDeclaredMethods();

            System.out.println("=== ЧАСТЬ 1: РЕФЛЕКСИЯ И АННОТАЦИИ ===");
            System.out.println("ОБРАБОТКА АННОТИРОВАННЫХ МЕТОДОВ");

            for (Method method : methods) {
                if (method.isAnnotationPresent(Repeat.class)) {
                    Repeat annotation = method.getAnnotation(Repeat.class);
                    int repeatCount = annotation.value();

                    System.out.println("\nМетод: " + method.getName() +
                            ", Аннотация @Repeat(" + repeatCount + ")");

                    // Делаем метод доступным, если он приватный или защищенный
                    method.setAccessible(true);

                    // Получаем параметры метода
                    Class<?>[] paramTypes = method.getParameterTypes();
                    Object[] params = new Object[paramTypes.length];

                    // Заполняем параметры значениями по умолчанию
                    for (int i = 0; i < paramTypes.length; i++) {
                        if (paramTypes[i] == String.class) {
                            params[i] = "тест";
                        } else if (paramTypes[i] == int.class) {
                            params[i] = 42;
                        } else if (paramTypes[i] == double.class) {
                            params[i] = 3.14;
                        } else if (paramTypes[i] == boolean.class) {
                            params[i] = true;
                        }
                    }

                    // Вызываем метод указанное количество раз
                    for (int i = 0; i < repeatCount; i++) {
                        System.out.print("Вызов " + (i + 1) + ": ");
                        method.invoke(obj, params);
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

// Главный класс с файловыми операциями
public class Lab9_Complete {

    public static void main(String[] args) {
        // Часть 1: Аннотации и рефлексия
        AnnotationProcessor processor = new AnnotationProcessor();
        processor.processAnnotatedMethods();

        // Часть 2: Работа с файловой системой
        System.out.println("\n\n=== ЧАСТЬ 2: РАБОТА С ФАЙЛОВОЙ СИСТЕМОЙ ===");
        performFileOperations();
    }

    public static void performFileOperations() {
        try {
            // a. Создайте директорию <surname>
            Path surnameDir = Paths.get("Ivanov");
            if (!Files.exists(surnameDir)) {
                Files.createDirectories(surnameDir);
                System.out.println("a. Создана директория: " + surnameDir.toAbsolutePath());
            } else {
                System.out.println("a. Директория уже существует: " + surnameDir.toAbsolutePath());
            }

            // b. Внутри директории <surname> создайте файл с названием <name>
            Path nameFile = surnameDir.resolve("Ivan");
            if (!Files.exists(nameFile)) {
                Files.createFile(nameFile);
                System.out.println("b. Создан файл: " + nameFile);
            } else {
                System.out.println("b. Файл уже существует: " + nameFile);
            }

            // c. Создайте вложенные директории dir1/dir2/dir3 и скопируйте туда ваш файл
            Path dir1 = surnameDir.resolve("dir1");
            Path dir2 = dir1.resolve("dir2");
            Path dir3 = dir2.resolve("dir3");

            if (!Files.exists(dir3)) {
                Files.createDirectories(dir3);
                System.out.println("c. Созданы вложенные директории: dir1/dir2/dir3");
            } else {
                System.out.println("c. Вложенные директории уже существуют: dir1/dir2/dir3");
            }

            Path copiedFile = dir3.resolve("Ivan_copy");
            Files.copy(nameFile, copiedFile, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("   Файл скопирован в: " + copiedFile);

            // d. Внутри директории dir1 создайте файл file1
            Path file1 = dir1.resolve("file1");
            if (!Files.exists(file1)) {
                Files.createFile(file1);
                System.out.println("d. Создан файл: " + file1);
            } else {
                System.out.println("d. Файл уже существует: " + file1);
            }

            // e. Внутри директории dir2 создайте файл file2
            Path file2 = dir2.resolve("file2");
            if (!Files.exists(file2)) {
                Files.createFile(file2);
                System.out.println("e. Создан файл: " + file2);
            } else {
                System.out.println("e. Файл уже существует: " + file2);
            }

            // f. Выполните рекурсивный обход вашей директории <surname>
            System.out.println("f. Рекурсивный обход директории " + surnameDir.getFileName() + ":");
            listDirectoryContents(surnameDir, "");

            // g. Удалите директорию dir1 со всем ее содержимым
            System.out.println("g. Удаление директории dir1...");
            deleteDirectoryRecursively(dir1);
            System.out.println("   Директория dir1 удалена со всем содержимым");

            // Финальный обход после удаления
            System.out.println("\nФинальное состояние директории " + surnameDir.getFileName() + ":");
            listDirectoryContents(surnameDir, "");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Метод для рекурсивного обхода директории
    private static void listDirectoryContents(Path directory, String indent) throws IOException {
        try (Stream<Path> paths = Files.list(directory)) {
            paths.forEach(path -> {
                try {
                    if (Files.isDirectory(path)) {

                        System.out.println(indent + "D " + path.getFileName());
                        listDirectoryContents(path, indent + "  ");
                    } else {
                        System.out.println(indent + "F " + path.getFileName());
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
        }
    }

    // Метод для рекурсивного удаления директории
    private static void deleteDirectoryRecursively(Path directory) throws IOException {
        if (Files.exists(directory)) {
            Files.walk(directory)
                    .sorted((p1, p2) -> -p1.compareTo(p2)) // удаляем в обратном порядке
                    .forEach(path -> {
                        try {
                            Files.delete(path);
                            System.out.println("   Удален: " + path);
                        } catch (IOException e) {
                            System.err.println("   Ошибка удаления: " + path + " - " + e.getMessage());
                        }
                    });
        }
    }
}