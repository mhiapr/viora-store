package ir.platform.inventory.application;

import jakarta.persistence.PrePersist;

import java.lang.reflect.Method;

final class TestEntityInitializer {

    private TestEntityInitializer() {
    }

    static void initialize(Object entity) {
        for (Method method : entity.getClass().getDeclaredMethods()) {
            if (method.isAnnotationPresent(PrePersist.class)) {
                method.setAccessible(true);
                try {
                    method.invoke(entity);
                } catch (ReflectiveOperationException exception) {
                    throw new IllegalStateException("Cannot initialize test entity", exception);
                }
                return;
            }
        }
    }
}
