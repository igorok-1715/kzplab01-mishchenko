package ua.lpnu.kzp;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Пошук і кешування полів з анотацією CsvColumn.
 * Підтримує успадковані поля.
 */
public final class CsvFieldResolver {

    private static final Map<Class<?>, List<Field>> CACHE =
            new ConcurrentHashMap<>();

    private CsvFieldResolver() {
    }

    /**
     * @param type клас об'єкта
     * @return анотовані поля з кешу
     */
    public static List<Field> getFields(Class<?> type) {
        return CACHE.computeIfAbsent(
                type, CsvFieldResolver::getFieldsWithoutCache);
    }

    /**
     * @param type клас об'єкта
     * @return анотовані поля без використання кешу
     */
    public static List<Field> getFieldsWithoutCache(
            Class<?> type) {

        List<Field> fields = new ArrayList<>();

        Class<?> current = type;

        while (current != null && current != Object.class) {

            for (Field field : current.getDeclaredFields()) {

                if (field.isAnnotationPresent(CsvColumn.class)) {
                    field.setAccessible(true);
                    fields.add(field);
                }
            }

            current = current.getSuperclass();
        }

        fields.sort(Comparator.comparing(Field::getName)
                .thenComparing(field ->
                        field.getDeclaringClass().getName()));

        return List.copyOf(fields);
    }

    /**
     * Очищає кеш reflection-полів.
     */
    public static void clearCache() {
        CACHE.clear();
    }
}
