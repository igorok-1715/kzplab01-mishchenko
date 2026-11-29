
package ua.lpnu.kzp;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Універсальний JSON-експортер на основі Reflection API
 * з підтримкою кешування та успадкованих полів.
 */
public final class JsonExporter<T> implements Exporter<T> {

    private final Class<T> type;
    private final boolean useCache;

    /**
     * Створює експортер з увімкненим кешуванням.
     */
    public JsonExporter(Class<T> type) {
        this(type, true);
    }

    /**
     * Дозволяє вибрати режим кешування.
     */
    public JsonExporter(Class<T> type, boolean useCache) {
        this.type = type;
        this.useCache = useCache;
    }

    /**
     * Отримує анотовані поля з кешем або без нього.
     */
    private List<Field> getFields() {
        if (useCache) {
            return CsvFieldResolver.getFields(type);
        }

        return CsvFieldResolver.getFieldsWithoutCache(type);
    }

    /**
     * Екранує спеціальні символи JSON.
     */
    private String escape(String value) {
        StringBuilder result = new StringBuilder();

        for (char ch : value.toCharArray()) {
            switch (ch) {
                case '"' -> result.append("\\\"");
                case '\\' -> result.append("\\\\");
                case '\n' -> result.append("\\n");
                case '\r' -> result.append("\\r");
                case '\t' -> result.append("\\t");
                case '\b' -> result.append("\\b");
                case '\f' -> result.append("\\f");

                default -> {
                    if (ch < 32) {
                        result.append(
                                String.format("\\u%04x", (int) ch));
                    } else {
                        result.append(ch);
                    }
                }
            }
        }

        return result.toString();
    }

    /**
     * Отримує значення поля через Reflection API.
     */
    private String getValue(Field field, T item) {
        try {
            Object value = field.get(item);

            if (value == null) {
                return "null";
            }

            if ((value instanceof Double d && !Double.isFinite(d))
                    || (value instanceof Float f && !Float.isFinite(f))) {
                throw new DataStorageException(
                        "JSON не підтримує нескінченні числа та NaN");
            }

            if (value instanceof Number
                    || value instanceof Boolean) {
                return value.toString();
            }

            return "\"" + escape(value.toString()) + "\"";

        } catch (IllegalAccessException e) {
            throw new DataStorageException(
                    "Помилка отримання значення поля: "
                            + field.getName(), e);
        }
    }

    /**
     * Формує JSON-об'єкт.
     */
    private String object(T item) {
        return getFields().stream()
                .map(field ->
                        "    \""
                        + escape(field.getAnnotation(
                                CsvColumn.class).name())
                        + "\": "
                        + getValue(field, item))
                .collect(Collectors.joining(
                        ",\n", "  {\n", "\n  }"));
    }

    /**
     * Формує повний JSON-документ.
     */
    @Override
    public String export(List<T> items) {
        if (items.isEmpty()) {
            return "[]";
        }

        return items.stream()
                .map(this::object)
                .collect(Collectors.joining(
                        ",\n", "[\n", "\n]"));
    }

    /**
     * Записує JSON-файл у кодуванні UTF-8.
     */
    @Override
    public void exportToFile(List<T> items, Path path) {
        try {
            Path parent = path.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            Files.writeString(
                    path,
                    export(items),
                    StandardCharsets.UTF_8
            );

        } catch (IOException e) {
            throw new DataStorageException(
                    "Помилка запису JSON-файла: " + path, e);
        }
    }
}
