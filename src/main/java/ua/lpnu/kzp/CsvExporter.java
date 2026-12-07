package ua.lpnu.kzp;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Універсальний CSV-експортер на основі Reflection API
 * з підтримкою кешування та успадкованих полів.
 */
public final class CsvExporter<T> implements Exporter<T> {

    private final Class<T> type;
    private final boolean useCache;

    /**
     * Створює експортер з увімкненим кешуванням.
     */
    public CsvExporter(Class<T> type) {
        this(type, true);
    }

    /**
     * Дозволяє вибрати режим кешування.
     */
    public CsvExporter(Class<T> type, boolean useCache) {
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
     * Формує заголовок CSV.
     */
    public String header() {
        return getFields().stream()
                .map(field ->
                        field.getAnnotation(CsvColumn.class).value())
                .map(this::escape)
                .collect(Collectors.joining(","));
    }

    /**
     * Формує CSV-рядок одного об'єкта.
     */
    public String row(T item) {
        return getFields().stream()
                .map(field -> getValue(field, item))
                .map(this::escape)
                .collect(Collectors.joining(","));
    }

    /**
     * Екранує спеціальні символи CSV.
     */
    private String escape(String value) {
        if (value.contains(",")
                || value.contains("\"")
                || value.contains("\n")
                || value.contains("\r")) {

            return "\"" + value.replace("\"", "\"\"") + "\"";
        }

        return value;
    }

    /**
     * Отримує значення поля через Reflection API.
     */
    private String getValue(Field field, T item) {
        try {
            Object value = field.get(item);

            return value == null ? "" : value.toString();

        } catch (IllegalAccessException e) {
            throw new DataStorageException(
                    "Помилка отримання значення поля: "
                            + field.getName(), e);
        }
    }

    /**
     * Формує повний CSV-документ.
     */
    @Override
    public String export(List<T> items) {
        return header() + "\n"
                + items.stream()
                        .map(this::row)
                        .collect(Collectors.joining("\n"));
    }

    /**
     * Записує CSV-документ у файл у кодуванні UTF-8.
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
                    "Помилка запису CSV-файла: " + path, e);
        }
    }
}
