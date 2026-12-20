package com.hexaware.digitalwallet.util;

import java.io.InputStream;
import java.util.Properties;

public final class PropertyUtil {
    private static final Properties PROPERTIES = new Properties();
    static {
        try (InputStream input = PropertyUtil.class.getClassLoader()
                .getResourceAsStream("settings.properties")) {
            if (input == null) throw new IllegalStateException(
                    "settings.properties is missing. Copy settings.properties.example and configure it.");
            PROPERTIES.load(input);
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }
    private PropertyUtil() {}
    public static String get(String key) { return PROPERTIES.getProperty(key); }
}
