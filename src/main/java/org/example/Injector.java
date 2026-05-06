package org.example;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.Properties;

public class Injector {
    private final Properties properties;

    public Injector() {
        properties = new Properties();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            properties.load(is);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties", e);
        }
    }

    public <T> T inject(T object) {
        for (Field field : object.getClass().getDeclaredFields()) {
            if (!field.isAnnotationPresent(AutoInjectable.class)) continue;
            String implName = properties.getProperty(field.getType().getName());
            if (implName == null) continue;
            try {
                Object instance = Class.forName(implName.trim()).getDeclaredConstructor().newInstance();
                field.setAccessible(true);
                field.set(object, instance);
            } catch (Exception e) {
                throw new RuntimeException("Failed to inject field: " + field.getName(), e);
            }
        }
        return object;
    }
}
