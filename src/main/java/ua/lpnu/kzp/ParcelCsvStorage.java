package ua.lpnu.kzp;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Файлове сховище посилок у форматі CSV.
 * Забезпечує імпорт та експорт даних у UTF-8.
 */
public final class ParcelCsvStorage {

    private final CsvExporter<ParcelRecord> exporter =
            new CsvExporter<>(ParcelRecord.class);

    /**
     * Експортує посилки у CSV-файл.
     */
    public void exportToFile(
            List<ParcelRecord> parcels, Path path) {

        exporter.exportToFile(parcels, path);
    }

    /**
     * Імпортує посилки з CSV-файла.
     */
    public List<ParcelRecord> importFromFile(Path path) {

        try {
            String content = Files.readString(
                    path, StandardCharsets.UTF_8);

            List<List<String>> records =
                    CsvParser.parse(content);

            if (records.isEmpty()) {
                throw new DataStorageException(
                        "CSV-файл порожній");
            }

            List<String> expectedHeader =
                    CsvParser.parseLine(exporter.header());

            if (!expectedHeader.equals(records.get(0))) {
                throw new DataStorageException(
                        "Некоректний заголовок CSV-файла");
            }

            return records.stream()
                    .skip(1)
                    .map(ParcelRecord::fromCsvFields)
                    .toList();

        } catch (IOException e) {

            throw new DataStorageException(
                    "Помилка читання CSV-файла: " + path,
                    e
            );
        }
    }
}