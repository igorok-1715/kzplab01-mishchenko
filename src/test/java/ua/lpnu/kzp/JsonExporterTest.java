package ua.lpnu.kzp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Модульні тести JSON-експортера.
 * Варіант №15 — Доставлення посилок.
 */
class JsonExporterTest {

    private JsonExporter<ParcelRecord> exporter;
    private ParcelRecord parcel;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        exporter = new JsonExporter<>(ParcelRecord.class);

        parcel = new ParcelRecord(
                "P001",
                2.5,
                "20x15x10",
                "Львів",
                ParcelStatus.IN_TRANSIT
        );
    }

    @Test
    void exportContainsCorrectFields() {
        String json = exporter.export(List.of(parcel));

        assertTrue(json.contains("\"Номер\": \"P001\""));
        assertTrue(json.contains("\"Вага\": 2.5"));
        assertTrue(json.contains("\"Габарити\": \"20x15x10\""));
        assertTrue(json.contains("\"Місто\": \"Львів\""));
        assertTrue(json.contains("\"Статус\": \"IN_TRANSIT\""));
    }

    @Test
    void exportMultipleRecords() {
        ParcelRecord second = new ParcelRecord(
                "P002",
                10.0,
                "50x40x30",
                "Київ",
                ParcelStatus.DELIVERED
        );

        String json = exporter.export(
                List.of(parcel, second));

        assertTrue(json.contains("\"P001\""));
        assertTrue(json.contains("\"P002\""));
        assertTrue(json.contains("\"DELIVERED\""));
        assertTrue(json.startsWith("["));
        assertTrue(json.endsWith("]"));
    }

    @Test
    void exportEmptyList() {
        assertEquals("[]", exporter.export(List.of()));
    }

    @Test
    void escapesDoubleQuotes() {
        ParcelRecord record = new ParcelRecord(
                "P001",
                2.5,
                "20x15x10",
                "Львів \"Відділення №1\"",
                ParcelStatus.IN_TRANSIT
        );

        String json = exporter.export(List.of(record));

        assertTrue(json.contains(
                "Львів \\\"Відділення №1\\\""));
    }

    @Test
    void escapesLineSeparators() {
        ParcelRecord record = new ParcelRecord(
                "P001",
                2.5,
                "20x15x10",
                "Львів\r\nУкраїна\nВідділення №1",
                ParcelStatus.IN_TRANSIT
        );

        String json = exporter.export(List.of(record));

        assertTrue(json.contains(
                "Львів\\r\\nУкраїна\\nВідділення №1"));
    }

    @Test
    void exportToFileUsesUtf8() throws IOException {
        Path file = tempDir.resolve("parcels.json");

        exporter.exportToFile(List.of(parcel), file);

        assertTrue(Files.exists(file));

        String content = Files.readString(
                file, StandardCharsets.UTF_8);

        assertEquals(
                exporter.export(List.of(parcel)),
                content
        );

        assertTrue(content.contains("Львів"));
    }

    @Test
    void implementsExporterContract() {
        Exporter<ParcelRecord> genericExporter =
                new JsonExporter<>(ParcelRecord.class);

        assertEquals(
                exporter.export(List.of(parcel)),
                genericExporter.export(List.of(parcel))
        );
    }

    @Test
    void fileWriteErrorPreservesCause() {
        DataStorageException exception = assertThrows(
                DataStorageException.class,
                () -> exporter.exportToFile(
                        List.of(parcel), tempDir)
        );

        assertInstanceOf(
                IOException.class,
                exception.getCause()
        );
    }
}