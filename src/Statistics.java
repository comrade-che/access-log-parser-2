import java.time.Duration;
import java.time.LocalDateTime;

public class Statistics {
    private long totalTraffic;
    private LocalDateTime minTime;
    private LocalDateTime maxTime;

    // Конструктор без параметров для инициализации
    public Statistics() {
        this.totalTraffic = 0;
        this.minTime = null; // Будет инициализирован первой записью
        this.maxTime = null; // Будет инициализирован первой записью
    }

    /**
     * Добавляет запись лога и обновляет статистику
     * @param entry объект LogEntry
     */
    public void addEntry(LogEntry entry) {
        // 1. Обновляем общий трафик
        this.totalTraffic += entry.getDataSize();

        // 2. Обновляем minTime
        LocalDateTime currentDateTime = entry.getDateTime();
        if (this.minTime == null || currentDateTime.isBefore(this.minTime)) {
            this.minTime = currentDateTime;
        }

        // 3. Обновляем maxTime
        if (this.maxTime == null || currentDateTime.isAfter(this.maxTime)) {
            this.maxTime = currentDateTime;
        }
    }

    /**
     * Вычисляет средний объем трафика в час.
     * @return средняя скорость трафика в байтах/час, или 0.0, если данных недостаточно.
     */
    public double getTrafficRate() {
        if (minTime == null || maxTime == null || minTime.isEqual(maxTime)) {
            return 0.0;
        }

        // Разница во времени
        Duration duration = Duration.between(minTime, maxTime);

        // Переводим разницу в часы
        // totalHours = duration.toMillis() / (1000 * 60 * 60)
        double totalHours = duration.toMillis() / (double) (1000 * 60 * 60);

        if (totalHours == 0) {
            return 0.0; // Избегаем деления на ноль, если продолжительность меньше часа
        }

        // Средний объем трафика в час (totalTraffic / totalHours)
        return (double) totalTraffic / totalHours;
    }

    // Геттеры для статистики
    public final long getTotalTraffic() {
        return totalTraffic;
    }

    public final LocalDateTime getMinTime() {
        return minTime;
    }

    public final LocalDateTime getMaxTime() {
        return maxTime;
    }
}