import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;

// Собственный класс исключения для строки, превышающей 1024 символа
class TooLongLineException extends RuntimeException {
    public TooLongLineException(String message) {
        super(message);
    }
}

public class Main {
    // Константа для максимальной допустимой длины строки
    private static final int MAX_LINE_LENGTH = 1024;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int correctFileCount = 0; // Счётчик корректных файлов

        while (true) {
            System.out.println("Введите путь к файлу:");
            String path = sc.nextLine(); // Ввод пути с консоли

            File file = new File(path); // Создаём объект файла
            boolean fileExists = file.exists(); // Проверяем, существует ли файл
            boolean isDirectory = file.isDirectory(); // Проверяем, не папка ли это

            if (!fileExists) {
                System.out.println("Ошибка: файл не существует!");
                continue; // Продолжаем цикл
            }

            if (isDirectory) {
                System.out.println("Ошибка: указанный путь ведёт к папке, а не к файлу!");
                continue; // Продолжаем цикл
            }

            // Если путь верный и это файл
            correctFileCount++;
            System.out.println("Путь указан верно.");
            System.out.println("Это файл #" + correctFileCount);

            // --- Секция чтения файла и обработки статистики ---

            // Переменные для сбора статистики
            int totalLines = 0;
            int yandexBotCount = 0; // Счётчик для YandexBot
            int googleBotCount = 0; // Счётчик для Googlebot

            try (FileReader fileReader = new FileReader(path);
                 BufferedReader reader = new BufferedReader(fileReader)) {

                String line;
                while ((line = reader.readLine()) != null) {
                    int length = line.length();

                    // 1. Проверка на превышение максимальной длины
                    if (length > MAX_LINE_LENGTH) {
                        throw new TooLongLineException("Строка в файле превышает максимально допустимую длину в " + MAX_LINE_LENGTH + " символов. Длина: " + length);
                    }

                    // 2. Сбор статистики
                    totalLines++;

                    // 3. Логика парсинга User-Agent и подсчёта ботов

                    // Предполагаем, что строка User-Agent заключена в последние двойные кавычки в логе.
                    int lastQuote = line.lastIndexOf('"');
                    int secondLastQuote = line.lastIndexOf('"', lastQuote - 1);
                    String userAgentString = (secondLastQuote != -1) ? line.substring(secondLastQuote + 1, lastQuote) : "";

                    // Выделяем часть, находящуюся в первых скобках: (compatible: ...)
                    int openParen = userAgentString.indexOf('(');
                    int closeParen = userAgentString.indexOf(')');

                    if (openParen != -1 && closeParen != -1 && closeParen > openParen) {
                        String firstBrackets = userAgentString.substring(openParen + 1, closeParen);

                        // Разделяем эту часть по точке с запятой
                        String[] parts = firstBrackets.split(";");

                        if (parts.length >= 2) {
                            // Берем второй фрагмент, очищаем от пробелов
                            String fragment = parts[1].trim();

                            // Отделяем часть до слэша
                            int slashIndex = fragment.indexOf('/');
                            if (slashIndex != -1) {
                                fragment = fragment.substring(0, slashIndex).trim();
                            }

                            // Определяем бота и подсчитываем
                            if (fragment.equalsIgnoreCase("Googlebot")) {
                                googleBotCount++;
                            } else if (fragment.equalsIgnoreCase("YandexBot")) {
                                yandexBotCount++;
                            }
                        }
                    }
                }

                // 4. Вывод результатов
                if (totalLines > 0) {
                    System.out.println("\nСтатистика файла:");
                    System.out.println("  - Общее количество строк (запросов): " + totalLines);

                    // Расчет долей
                    double yandexShare = (double) yandexBotCount / totalLines;
                    double googleShare = (double) googleBotCount / totalLines;

                    System.out.println("  - Количество запросов от YandexBot: " + yandexBotCount);
                    System.out.printf("  - Доля запросов от YandexBot: %.2f%%%n", yandexShare * 100);

                    System.out.println("  - Количество запросов от Googlebot: " + googleBotCount);
                    System.out.printf("  - Доля запросов от Googlebot: %.2f%%%n", googleShare * 100);

                } else {
                    System.out.println("Файл пуст, статистика не собрана.");
                }

            } catch (TooLongLineException ex) {
                // Обработка нашего собственного исключения
                System.out.println("\nКритическая ошибка чтения файла:");
                System.out.println("    " + ex.getMessage());

            } catch (IOException ex) {
                // Обработка исключений ввода/вывода (например, проблемы с чтением)
                System.out.println("\nОшибка ввода/вывода при работе с файлом:");
                System.out.println("    " + ex.getMessage());
            } catch (Exception ex) {
                // Обработка любых других непредвиденных исключений
                System.out.println("\nПроизошла непредвиденная ошибка:");
                System.out.println("    " + ex.getMessage());
                ex.printStackTrace();
            }

            System.out.println("\n---"); // Разделитель для следующего ввода
        }
    }
}