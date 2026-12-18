package ir.platform.migrator;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

final class MigratorMessages {

    private static final Properties MESSAGES = load();

    private MigratorMessages() {
    }

    private static Properties load() {
        Properties properties = new Properties();
        try (InputStream stream = MigratorMessages.class.getClassLoader()
                .getResourceAsStream("messages/migrator_fa.properties")) {
            if (stream != null) {
                try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                    properties.load(reader);
                }
            }
        } catch (Exception ignored) {
        }
        return properties;
    }

    static String get(String key, Object... args) {
        String value = MESSAGES.getProperty(key);
        if (value == null) {
            return key;
        }
        if (args != null) {
            for (int index = 0; index < args.length; index++) {
                value = value.replace("{" + index + "}", String.valueOf(args[index]));
            }
        }
        return value;
    }
}
