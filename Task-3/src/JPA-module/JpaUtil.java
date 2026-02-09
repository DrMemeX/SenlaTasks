package dao.jpa;

import exceptions.dao.DbConnectionException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public final class JpaUtil {

    private static final String PROPS_FILE = "db.properties";

    private static final String KEY_URL = "db.url";
    private static final String KEY_USER = "db.user";
    private static final String KEY_PASSWORD = "db.password";
    private static final String KEY_DRIVER = "db.driver";

    private static final String PU_NAME = "bookstorePU";

    private static final EntityManagerFactory EMF = buildEmf();

    private JpaUtil() {
    }

    public static EntityManager createEntityManager() {
        return EMF.createEntityManager();
    }

    public static void closeEmf() {
        if (EMF != null && EMF.isOpen()) {
            EMF.close();
        }
    }

    private static EntityManagerFactory buildEmf() {
        Properties p = loadProps();

        Map<String, Object> overrides = new HashMap<>();
        overrides.put("jakarta.persistence.jdbc.url", require(p, KEY_URL));
        overrides.put("jakarta.persistence.jdbc.user", require(p, KEY_USER));
        overrides.put("jakarta.persistence.jdbc.password", require(p, KEY_PASSWORD));
        overrides.put("jakarta.persistence.jdbc.driver", require(p, KEY_DRIVER));

        return Persistence.createEntityManagerFactory(PU_NAME, overrides);
    }

    private static Properties loadProps() {
        try (InputStream is = JpaUtil.class.getClassLoader().getResourceAsStream(PROPS_FILE)) {
            if (is == null) {
                throw new DbConnectionException("Файл настроек не найден в ресурсах: " + PROPS_FILE);
            }
            Properties p = new Properties();
            p.load(is);
            return p;
        } catch (Exception e) {
            throw new DbConnectionException("Не удалось загрузить настройки из файла: " + PROPS_FILE, e);
        }
    }

    private static String require(Properties p, String key) {
        String val = p.getProperty(key);
        if (val == null || val.isBlank()) {
            throw new DbConnectionException("Отсутствует настройка в " + PROPS_FILE + ": " + key);
        }
        return val;
    }
}
