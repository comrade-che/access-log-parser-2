public class UserAgent {
    // Регулярные выражения для поиска
    private static final String FIREFOX_PATTERN = "Firefox/(\\d+)";
    private static final String CHROME_PATTERN = "Chrome/(\\d+)";
    private static final String EDGE_PATTERN = "Edg/(\\d+)"; // В новых User-Agent Edge часто 'Edg'
    private static final String OPERA_PATTERN = "OPR/(\\d+)"; // Opera
    private static final String SAFARI_PATTERN = "Safari/(\\d+)";

    private static final String WINDOWS_PATTERN = "Windows NT (\\d+.\\d+)";
    private static final String MAC_PATTERN = "Macintosh|Mac OS X";
    private static final String LINUX_PATTERN = "X11|Linux";

    private final String os;
    private final String browser;

    public UserAgent(String userAgentString) {
        this.os = parseOs(userAgentString);
        this.browser = parseBrowser(userAgentString);
    }

    private String parseOs(String userAgentString) {
        if (userAgentString.contains("Windows")) {
            return "Windows";
        }
        if (userAgentString.contains("Macintosh") || userAgentString.contains("Mac OS")) {
            return "macOS";
        }
        if (userAgentString.contains("Linux") || userAgentString.contains("X11")) {
            return "Linux";
        }
        return "Other OS";
    }

    private String parseBrowser(String userAgentString) {
        if (userAgentString.contains("Edge") || userAgentString.contains("Edg/")) {
            return "Edge";
        }
        if (userAgentString.contains("Chrome") && !userAgentString.contains("Edg/")) {
            // Chrome должен проверяться до Safari, т.к. многие версии Chrome содержат 'Safari'
            return "Chrome";
        }
        if (userAgentString.contains("Firefox")) {
            return "Firefox";
        }
        if (userAgentString.contains("OPR/") || userAgentString.contains("Opera")) {
            return "Opera";
        }
        if (userAgentString.contains("Safari")) {
            return "Safari";
        }
        return "Other Browser";
    }

    // Геттеры
    public final String getOs() {
        return os;
    }

    public final String getBrowser() {
        return browser;
    }
}