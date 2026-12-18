package ir.platform.shared.kernel.i18n;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public final class Messages {

    private static final Properties MESSAGES = load();

    private Messages() {
    }

    private static Properties load() {
        Properties properties = new Properties();
        try (InputStream stream = Messages.class.getClassLoader()
                .getResourceAsStream("messages/fa.properties")) {
            if (stream != null) {
                try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                    properties.load(reader);
                }
            }
        } catch (Exception ignored) {
        }
        return properties;
    }

    public static String get(String key) {
        return get(key, new Object[0]);
    }

    public static String get(String key, Object... args) {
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
