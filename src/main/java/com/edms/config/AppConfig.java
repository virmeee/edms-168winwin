package com.edms.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

/**
 * Đọc cấu hình từ config.properties (nếu có), nếu không sẽ tự động chạy
 * ở chế độ MOCK trên RAM để mở ứng dụng là chạy ngay không cần cài DB.
 */
public final class AppConfig {

    private static final String CONFIG_FILE = "config.properties";
    private static final String EXAMPLE_FILE = "config.properties.example";
    private static final List<String> MODULE_KEYS = List.of(
            "user", "role", "department", "category", "document",
            "version", "permission", "share", "approval", "log"
    );

    private static final Properties PROPS = new Properties();

    static {
        load();
    }

    private AppConfig() {
    }

    public static synchronized void load() {
        PROPS.clear();
        Path configPath = Path.of(CONFIG_FILE);
        Path examplePath = Path.of(EXAMPLE_FILE);

        if (Files.exists(configPath)) {
            loadFrom(configPath);
        } else if (Files.exists(examplePath)) {
            loadFrom(examplePath);
        }
    }

    private static void loadFrom(Path path) {
        try (FileInputStream fis = new FileInputStream(path.toFile())) {
            PROPS.load(fis);
        } catch (IOException ignored) {
            // Giữ mặc định MOCK an toàn
        }
    }

    public static String getAppMode() {
        return PROPS.getProperty("app.mode", "MOCK").trim().toUpperCase();
    }

    public static String getModuleMode(String moduleKey) {
        String key = "module." + moduleKey.toLowerCase();
        String val = PROPS.getProperty(key);
        if (val == null || val.isBlank()) {
            return getAppMode();
        }
        return val.trim().toUpperCase();
    }

    public static boolean isMysqlMode(String moduleKey) {
        return "MYSQL".equalsIgnoreCase(getModuleMode(moduleKey));
    }

    public static String getDbUrl() {
        return PROPS.getProperty("db.url",
                "jdbc:mysql://localhost:3306/edms_168winwin?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Ho_Chi_Minh&characterEncoding=UTF-8");
    }

    public static String getDbUser() {
        return PROPS.getProperty("db.user", "root");
    }

    public static String getDbPassword() {
        return PROPS.getProperty("db.password", "");
    }

    public static String getStorageDir() {
        return PROPS.getProperty("storage.dir", "storage/documents");
    }

    public static String getModeBadgeText() {
        long mysqlCount = MODULE_KEYS.stream().filter(AppConfig::isMysqlMode).count();
        if (mysqlCount == 0) {
            return "CHẾ ĐỘ MOCK";
        }
        if (mysqlCount == MODULE_KEYS.size()) {
            return "MYSQL";
        }
        return "MOCK / MYSQL (" + mysqlCount + "/" + MODULE_KEYS.size() + ")";
    }
}
