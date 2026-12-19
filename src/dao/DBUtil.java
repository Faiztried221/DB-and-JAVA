package dao;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBUtil {
    private static final Properties CONFIG = new Properties();

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("Driver JDBC tidak ditemukan: " + e.getMessage());
        }

        try (InputStream in = openConfig()) {
            if (in == null) {
                throw new IllegalStateException(
                        "db.properties tidak ditemukan di classpath maupun folder proyek");
            }
            CONFIG.load(in);
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Gagal membaca db.properties: " + e.getMessage());
        }
    }

    private static InputStream openConfig() throws IOException {
        InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties");
        if (in != null) {
            return in;
        }
        Path path = Path.of("db.properties");
        if (Files.exists(path)) {
            return Files.newInputStream(path);
        }
        return null;
    }

    private static String get(String envKey, String propKey) {
        String value = System.getenv(envKey);
        if (value != null && !value.isBlank()) {
            return value;
        }
        return CONFIG.getProperty(propKey);
    }

    public static Connection getConnection() throws SQLException {
        String url = get("DB_URL", "db.url");
        String user = get("DB_USER", "db.user");
        String password = get("DB_PASSWORD", "db.password");
        return DriverManager.getConnection(url, user, password);
    }
}
