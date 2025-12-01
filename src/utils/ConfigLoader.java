package utils;

import java.io.FileReader;
import java.io.IOException;
import org.json.JSONObject;
import org.json.JSONTokener;

public class ConfigLoader {
    private static final JSONObject config;

    static {
        try (FileReader reader = new FileReader("/opt/smartmoi-web/web/config/config.json")) {
            config = new JSONObject(new JSONTokener(reader));
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.json", e);
        }
    }

    public static String get(String path) {
        // Example: "database.url"
        String[] parts = path.split("\\.");
        JSONObject obj = config;
        for (int i = 0; i < parts.length - 1; i++) {
            obj = obj.getJSONObject(parts[i]);
        }
        return obj.get(parts[parts.length - 1]).toString();
    }

    public static JSONObject getSection(String key) {
        return config.getJSONObject(key);
    }
}
