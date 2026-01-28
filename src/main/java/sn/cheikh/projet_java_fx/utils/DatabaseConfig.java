package sn.cheikh.projet_java_fx.utils;

import java.io.InputStream;
import java.util.Properties;

public class DatabaseConfig {
    private static Properties properties = new Properties();

    static {
        try (InputStream input = DatabaseConfig.class.getClassLoader().getResourceAsStream("database.properties")) {
            if (input != null) {
                properties.load(input);
            } else {
                // Configuration par défaut pour XAMPP
                properties.setProperty("db.url", "jdbc:mysql://localhost:8090/gestion_db?useSSL=false&serverTimezone=UTC");
                properties.setProperty("db.username", "root");
                properties.setProperty("db.password", "");
                properties.setProperty("db.driver", "com.mysql.cj.jdbc.Driver");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String getUrl() {
        return properties.getProperty("db.url");
    }

    public static String getUsername() {
        return properties.getProperty("db.username");
    }

    public static String getPassword() {
        return properties.getProperty("db.password");
    }

    public static String getDriver() {
        return properties.getProperty("db.driver");
    }
}