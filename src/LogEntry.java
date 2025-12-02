import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class LogEntry {
    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH);

    private final String ipAddress;
    private final LocalDateTime dateTime;
    private final HttpMethod method; // final-поле
    private final String path;
    private final int responseCode;
    private final long dataSize;
    private final String referer;
    private final UserAgent userAgent; // Используем наш класс UserAgent

    // Конструктор, принимающий строку лога и парсящий её
    public LogEntry(String logLine) {
        // --- Локальные переменные для гарантированного присвоения final-полей ---
        // Инициализируем метод по умолчанию, чтобы гарантировать присвоение.
        HttpMethod tempMethod = HttpMethod.UNKNOWN;

        // Объявляем локальные переменные для path, responseCode и dataSize.
        String tempPath;
        int tempResponseCode;
        long tempDataSize;
        String tempReferer;
        UserAgent tempUserAgent;
        // -------------------------------------------------------------------------


        // 1. Извлечение IP-адреса (до первого пробела)
        int firstSpace = logLine.indexOf(' ');
        this.ipAddress = logLine.substring(0, firstSpace);

        // 2. Извлечение даты и времени (между [ и ])
        int openBracket = logLine.indexOf('[');
        int closeBracket = logLine.indexOf(']');
        String dateTimeString = logLine.substring(openBracket + 1, closeBracket);
        this.dateTime = LocalDateTime.parse(dateTimeString, DATE_TIME_FORMATTER);

        // 3. Извлечение запроса (между " и " )
        int firstQuote = logLine.indexOf('"');
        int secondQuote = logLine.indexOf('"', firstQuote + 1);
        String requestString = logLine.substring(firstQuote + 1, secondQuote);

        // Разбор запроса: "МЕТОД /ПУТЬ HTTP/ВЕРСИЯ"
        String[] requestParts = requestString.split(" ");
        if (requestParts.length >= 2) {
            // Метод
            try {
                tempMethod = HttpMethod.valueOf(requestParts[0].toUpperCase()); // Присваиваем локальной переменной
            } catch (IllegalArgumentException e) {
                tempMethod = HttpMethod.UNKNOWN; // Присваиваем локальной переменной
            }
            // Путь
            tempPath = requestParts[1];
        } else {
            tempMethod = HttpMethod.UNKNOWN;
            tempPath = "";
        }

        // * ГАРАНТИРОВАННОЕ ЕДИНОЕ ПРИСВОЕНИЕ final-полю method *
        this.method = tempMethod;
        this.path = tempPath;

        // 4. Извлечение кода ответа, размера, referer и User-Agent
        // Находим часть после запроса
        String remainingPart = logLine.substring(secondQuote + 1).trim();

        // 4.1. Код ответа и размер данных
        String[] parts = remainingPart.split(" ");
        if (parts.length >= 3) {
            // Код ответа
            tempResponseCode = Integer.parseInt(parts[0]);

            // Размер данных (может быть '-' если нет данных)
            tempDataSize = parts[1].equals("-") ? 0 : Long.parseLong(parts[1]);

            // 4.2. Referer (в кавычках)
            String refererWithQuotes = parts[2];
            tempReferer = refererWithQuotes.substring(1, refererWithQuotes.length() - 1);

            // 4.3. User-Agent (в последних кавычках)
            int lastQuote = logLine.lastIndexOf('"');
            int secondLastQuote = logLine.lastIndexOf('"', lastQuote - 1);
            String userAgentString = logLine.substring(secondLastQuote + 1, lastQuote);
            tempUserAgent = new UserAgent(userAgentString);

        } else {
            tempResponseCode = 0;
            tempDataSize = 0;
            tempReferer = "";
            tempUserAgent = new UserAgent("");
        }

        // * ГАРАНТИРОВАННОЕ ЕДИНОЕ ПРИСВОЕНИЕ final-полям *
        this.responseCode = tempResponseCode;
        this.dataSize = tempDataSize;
        this.referer = tempReferer;
        this.userAgent = tempUserAgent;
    }

    // Геттеры для всех final-полей
    public final String getIpAddress() {
        return ipAddress;
    }

    public final LocalDateTime getDateTime() {
        return dateTime;
    }

    public final HttpMethod getMethod() {
        return method;
    }

    public final String getPath() {
        return path;
    }

    public final int getResponseCode() {
        return responseCode;
    }

    public final long getDataSize() {
        return dataSize;
    }

    public final String getReferer() {
        return referer;
    }

    public final UserAgent getUserAgent() {
        return userAgent;
    }
}