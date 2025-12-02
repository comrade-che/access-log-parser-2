public class Main {
    public static void main(String[] args) {
        // Пример строки лога в формате NCSA combined log format
        String logLine1 = "66.249.66.195 - - [01/Apr/2023:10:00:00 +0300] \"GET /robots.txt HTTP/1.1\" 200 450 \"-\" \"Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)\"";
        String logLine2 = "192.168.1.1 - - [01/Apr/2023:11:30:15 +0300] \"POST /submit.php HTTP/1.1\" 302 120 \"http://mysite.com/\" \"Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/111.0.0.0 Safari/537.36 Edg/111.0.1661.41\"";
        String logLine3 = "87.250.250.242 - - [01/Apr/2023:12:00:00 +0300] \"GET /page.html HTTP/1.1\" 200 1500 \"http://yandex.ru/\" \"Mozilla/5.0 (compatible; YandexBot/3.0; +http://yandex.com/bots)\"";

        Statistics stats = new Statistics();

        try {
            LogEntry entry1 = new LogEntry(logLine1);
            LogEntry entry2 = new LogEntry(logLine2);
            LogEntry entry3 = new LogEntry(logLine3);

            stats.addEntry(entry1);
            stats.addEntry(entry2);
            stats.addEntry(entry3);

            // Вывод данных из первого объекта
            System.out.println("--- Детали первой записи ---");
            System.out.println("IP: " + entry1.getIpAddress());
            System.out.println("Время: " + entry1.getDateTime());
            System.out.println("Метод: " + entry1.getMethod());
            System.out.println("Размер: " + entry1.getDataSize());
            System.out.println("ОС: " + entry1.getUserAgent().getOs()); // Googlebot
            System.out.println("Браузер: " + entry1.getUserAgent().getBrowser()); // Other Browser (логично для бота)

            System.out.println("\n--- Детали второй записи (Edge) ---");
            System.out.println("ОС: " + entry2.getUserAgent().getOs()); // Windows
            System.out.println("Браузер: " + entry2.getUserAgent().getBrowser()); // Edge

            System.out.println("\n--- Статистика ---");
            System.out.println("Общий трафик (байты): " + stats.getTotalTraffic());
            System.out.println("Минимальное время: " + stats.getMinTime());
            System.out.println("Максимальное время: " + stats.getMaxTime());

            double trafficRate = stats.getTrafficRate();
            System.out.printf("Средний объем трафика в час: %.2f байт/час%n", trafficRate);

        } catch (Exception e) {
            System.err.println("Ошибка при парсинге лога: " + e.getMessage());
        }
    }
}