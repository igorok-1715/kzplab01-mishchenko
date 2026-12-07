package ua.lpnu.kzp;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Інтеграційні тести файлового CSV-сховища.
 * Варіант №15 — Доставлення посилок.
 */
class ParcelCsvStorageTest {

    private final ParcelCsvStorage storage =
            new ParcelCsvStorage();

    @TempDir
    Path tempDir;

    /**
     * Перевіряє імпорт даних із фізичного CSV-файла.
     */
    @Test
    void importsRecordsFromFile() throws IOException {

        Path file = tempDir.resolve("input.csv");

        Files.writeString(
                file,
                "Місто,Габарити,Статус,Номер,Вага\n"
                + "Львів,20x15x10,IN_TRANSIT,P001,2.5\n"
                + "Київ,50x40x30,DELIVERED,P002,10.0",
                StandardCharsets.UTF_8
        );

        List<ParcelRecord> imported =
                storage.importFromFile(file);

        assertEquals(2, imported.size());

        assertEquals(
                new ParcelRecord(
                        "P001", 2.5, "20x15x10",
                        "Львів", ParcelStatus.IN_TRANSIT),
                imported.get(0)
        );

        assertEquals(
                new ParcelRecord(
                        "P002", 10.0, "50x40x30",
                        "Київ", ParcelStatus.DELIVERED),
                imported.get(1)
        );
    }

    /**
     * Перевіряє повний файловий round-trip:
     * об'єкти -> CSV-файл -> відновлені об'єкти.
     */
    @Test
    void fileRoundTripPreservesAllRecords() {

        List<ParcelRecord> original = List.of(
                new ParcelRecord(
                        "P001", 2.5, "20x15x10",
                        "Львів", ParcelStatus.IN_TRANSIT
                ),
                new ParcelRecord(
                        "P002", 10.0, "50x40x30",
                        "Київ", ParcelStatus.DELIVERED
                ),
                new ParcelRecord(
                        "P003", 0.8, "15x10x5",
                        "Одеса", ParcelStatus.CREATED
                )
        );

        Path file = tempDir.resolve("parcels.csv");

        storage.exportToFile(original, file);

        assertTrue(Files.isRegularFile(file));

        List<ParcelRecord> restored =
                storage.importFromFile(file);

        assertEquals(original.size(), restored.size());
        assertEquals(original, restored);
    }

    /**
     * Перевіряє збереження спеціальних символів,
     * українського тексту та багаторядкових полів.
     */
    @Test
    void fileRoundTripPreservesSpecialCharacters()
            throws IOException {

        List<ParcelRecord> original = List.of(
                new ParcelRecord(
                        "P001",
                        2.5,
                        "20x15x10",
                        "Львів, відділення \"№1\"\r\nУкраїна",
                        ParcelStatus.IN_TRANSIT
                )
        );

        Path file = tempDir.resolve("special.csv");

        storage.exportToFile(original, file);

        String content = Files.readString(
                file, StandardCharsets.UTF_8);

        assertTrue(content.contains("Львів"));
        assertTrue(content.contains("Україна"));

        assertEquals(
                original,
                storage.importFromFile(file)
        );
    }

    /**
     * Перевіряє імпорт CSV із роздільниками CRLF.
     */
    @Test
    void importsFileWithCrLfSeparators()
            throws IOException {

        Path file = tempDir.resolve("crlf.csv");

        Files.writeString(
                file,
                "Місто,Габарити,Статус,Номер,Вага\r\n"
                + "Львів,20x15x10,IN_TRANSIT,P001,2.5\r\n"
                + "Київ,50x40x30,DELIVERED,P002,10.0\r\n",
                StandardCharsets.UTF_8
        );

        List<ParcelRecord> imported =
                storage.importFromFile(file);

        assertEquals(2, imported.size());
        assertEquals("P001", imported.get(0).trackingNumber());
        assertEquals("P002", imported.get(1).trackingNumber());
    }

    /**
     * Перевіряє експорт та імпорт порожнього списку.
     */
    @Test
    void fileRoundTripPreservesEmptyList() {

        Path file = tempDir.resolve("empty-list.csv");

        storage.exportToFile(List.of(), file);

        assertTrue(Files.isRegularFile(file));

        assertTrue(
                storage.importFromFile(file).isEmpty()
        );
    }

    /**
     * Перевіряє відхилення неправильного заголовка.
     */
    @Test
    void rejectsIncorrectHeader() throws IOException {

        Path file = tempDir.resolve("invalid-header.csv");

        Files.writeString(
                file,
                "Номер,Вага,Габарити,Місто,Статус\n"
                + "P001,2.5,20x15x10,Львів,IN_TRANSIT",
                StandardCharsets.UTF_8
        );

        assertThrows(
                DataStorageException.class,
                () -> storage.importFromFile(file)
        );
    }

    /**
     * Перевіряє відхилення порожнього файла.
     */
    @Test
    void rejectsEmptyFile() throws IOException {

        Path file = tempDir.resolve("empty.csv");

        Files.createFile(file);

        assertThrows(
                DataStorageException.class,
                () -> storage.importFromFile(file)
        );
    }

    /**
     * Перевіряє відхилення некоректних даних.
     */
    @Test
    void rejectsInvalidParcelData() throws IOException {

        Path file = tempDir.resolve("invalid-data.csv");

        Files.writeString(
                file,
                "Місто,Габарити,Статус,Номер,Вага\n"
                + "Львів,20x15x10,IN_TRANSIT,P001,-2.5",
                StandardCharsets.UTF_8
        );

        DataStorageException exception = assertThrows(
                DataStorageException.class,
                () -> storage.importFromFile(file)
        );

        assertInstanceOf(
                IllegalArgumentException.class,
                exception.getCause()
        );
    }

    /**
     * Перевіряє збереження причини помилки читання.
     */
    @Test
    void missingFilePreservesCause() {

        Path file = tempDir.resolve("missing.csv");

        DataStorageException exception = assertThrows(
                DataStorageException.class,
                () -> storage.importFromFile(file)
        );

        assertInstanceOf(
                IOException.class,
                exception.getCause()
        );
    }
}