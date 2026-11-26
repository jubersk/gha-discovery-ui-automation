package com.gha.qa.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class Settings {
    private static final Properties CONFIG = new Properties();
    static {
        try (InputStream input = Settings.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) throw new IllegalStateException("config.properties was not found");
            CONFIG.load(input);
        } catch (IOException e) { throw new IllegalStateException("Cannot load configuration", e); }
    }
    private Settings() { }
    public static String get(String key) {
        String value = System.getProperty(key, CONFIG.getProperty(key));
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Missing setting: " + key);
        return value.trim();
    }
}
