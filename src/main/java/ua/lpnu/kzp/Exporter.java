package ua.lpnu.kzp;

import java.nio.file.Path;
import java.util.List;

/**
 * Спільний контракт для експорту даних
 * у різні формати.
 */
public interface Exporter<T> {

    String export(List<T> items);

    void exportToFile(List<T> items, Path path);
}