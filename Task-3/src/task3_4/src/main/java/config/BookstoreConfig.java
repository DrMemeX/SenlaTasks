package config;

import exceptions.config.ConfigException;
import exceptions.config.ConfigFileNotFoundException;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import view.util.ConsoleView;

import jakarta.annotation.PostConstruct;
import java.io.InputStream;
import java.util.Properties;

@Component
public final class BookstoreConfig {

    private static final String CONFIG_FILE = "config.properties";

    private static final int DEFAULT_OLD_BOOK_MONTHS = 6;
    private static final boolean DEFAULT_AUTO_RESOLVE_REQUESTS = true;

    private String oldBookMonthsRaw;
    private String autoResolveRequestsRaw;

    private int oldBookMonths;
    private boolean autoResolveRequestsEnabled;

    public BookstoreConfig() {
    }

    @PostConstruct
    public void init() {
        Properties props = new Properties();

        try {
            ClassPathResource resource = new ClassPathResource(CONFIG_FILE);
            if (!resource.exists()) {
                throw new ConfigFileNotFoundException(CONFIG_FILE);
            }

            try (InputStream in = resource.getInputStream()) {
                props.load(in);
            }

            oldBookMonthsRaw = props.getProperty("bookstore.oldBookMonths");
            autoResolveRequestsRaw = props.getProperty("bookstore.autoResolveRequests");
        } catch (ConfigFileNotFoundException ex) {
            ConsoleView.warn(ex.getMessage());
        } catch (Exception e) {
            ConsoleView.warn("Ошибка чтения " + CONFIG_FILE + ": " + e.getMessage());
        }

        this.oldBookMonths = parseOldBookMonths();
        this.autoResolveRequestsEnabled = parseAutoResolveRequests();
    }

    private int parseOldBookMonths() {
        String raw = oldBookMonthsRaw;

        if (raw == null || raw.isBlank()) {
            ConfigException ex = new ConfigException(
                    "Отсутствует обязательное свойство 'bookstore.oldBookMonths' в " + CONFIG_FILE +
                            ". Используется значение по умолчанию: " + DEFAULT_OLD_BOOK_MONTHS
            );
            ConsoleView.warn(ex.getMessage());
            return DEFAULT_OLD_BOOK_MONTHS;
        }

        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            ConfigException ex = new ConfigException(
                    "Некорректное значение свойства 'bookstore.oldBookMonths': " + raw +
                            ". Ожидается целое число. Используется значение по умолчанию: " +
                            DEFAULT_OLD_BOOK_MONTHS, e
            );
            ConsoleView.warn(ex.getMessage());
            return DEFAULT_OLD_BOOK_MONTHS;
        }
    }

    private boolean parseAutoResolveRequests() {
        String raw = autoResolveRequestsRaw;

        if (raw == null || raw.isBlank()) {
            ConfigException ex = new ConfigException(
                    "Отсутствует обязательное свойство 'bookstore.autoResolveRequests' в " + CONFIG_FILE +
                            ". Используется значение по умолчанию: " + DEFAULT_AUTO_RESOLVE_REQUESTS
            );
            ConsoleView.warn(ex.getMessage());
            return DEFAULT_AUTO_RESOLVE_REQUESTS;
        }

        String normalized = raw.trim().toLowerCase();

        if (normalized.equals("true") || normalized.equals("false")) {
            return Boolean.parseBoolean(normalized);
        }

        ConfigException ex = new ConfigException(
                "Некорректное значение свойства 'bookstore.autoResolveRequests': " + raw +
                        ". Ожидается true/false. Используется значение по умолчанию: " +
                        DEFAULT_AUTO_RESOLVE_REQUESTS
        );
        ConsoleView.warn(ex.getMessage());
        return DEFAULT_AUTO_RESOLVE_REQUESTS;
    }

    public int getOldBookMonths() {
        return oldBookMonths;
    }

    public boolean isAutoResolveRequestsEnabled() {
        return autoResolveRequestsEnabled;
    }
}
