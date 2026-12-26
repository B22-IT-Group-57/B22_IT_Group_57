package lk.uom.qa.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class Config {
    private static final Properties props = load();

    private Config() { }

    private static Properties load() {
        try (InputStream in = Config.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (in == null) {
                throw new IllegalStateException("config.properties not found on the classpath");
            }
            Properties p = new Properties();
            p.load(in);
            return p;
        } catch (IOException e) {
            throw new IllegalStateException("Could not read config.properties", e);
        }
    }

    private static String get(String key) {
        return System.getProperty(key, props.getProperty(key));   // -D wins over the file
    }

    public static String baseUrl()        { return get("base.url"); }
    public static boolean headless()      { return Boolean.parseBoolean(get("headless")); }
    public static int timeoutMs()         { return Integer.parseInt(get("timeout.ms")); }
    public static String adminUsername()  { return get("admin.username"); }
    public static String adminPassword()  { return requiredEnv("ADMIN_PASSWORD"); }
    public static String clientUsername() { return get("client.username"); }
    public static String clientPassword() { return requiredEnv("CLIENT_PASSWORD"); }

    private static String requiredEnv(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Environment variable " + name + " is not set");
        }
        return value;
    }
}