
package ua.lpnu.kzp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Модульні та інженерні тести CSV-експортера.
 */
class CsvExporterTest {

    private CsvExporter<ParcelRecord> exporter;
    private ParcelRecord parcel;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        exporter = new CsvExporter<>(ParcelRecord.class);

        parcel = new ParcelRecord(
                "P001",
                2.5,
                "20x15x10",
                "Львів",
                ParcelStatus.IN_TRANSIT
        );
    }

    // Базові тести — рівень 1

    @Test
    void headerContainsCorrectColumns() {
        assertEquals(
                "Місто,Габарити,Статус,Номер,Вага",
                exporter.header()
        );
    }

    @Test
    void rowContainsCorrectValues() {
        assertEquals(
                "Львів,20x15x10,IN_TRANSIT,P001,2.5",
                exporter.row(parcel)
        );
    }

    @Test
    void exportContainsHeaderAndRow() {
        String result = exporter.export(List.of(parcel));

        assertEquals(
                "Місто,Габарити,Статус,Номер,Вага\n"
                + "Львів,20x15x10,IN_TRANSIT,P001,2.5",
                result
        );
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

        String result = exporter.export(
                List.of(parcel, second));

        assertEquals(3, result.lines().count());
        assertTrue(result.contains("P001"));
        assertTrue(result.contains("P002"));
    }

    @Test
    void exportEmptyList() {
        assertEquals(
                "Місто,Габарити,Статус,Номер,Вага\n",
                exporter.export(List.of())
        );
    }

    @Test
    void exportToFileUsesUtf8() throws IOException {
        Path file = tempDir.resolve("parcels.csv");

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

    // Інженерні тести — рівень 2

    @Test
    void escapesComma() {
        ParcelRecord record = new ParcelRecord(
                "P001",
                2.5,
                "20x15x10",
                "Львів, Україна",
                ParcelStatus.IN_TRANSIT
        );

        assertEquals(
                "\"Львів, Україна\",20x15x10,IN_TRANSIT,P001,2.5",
                exporter.row(record)
        );
    }

    @Test
    void escapesDoubleQuotes() {
        ParcelRecord record = new ParcelRecord(
                "P001",
                2.5,
                "20x15x10",
                "Місто \"Львів\"",
                ParcelStatus.IN_TRANSIT
        );

        assertEquals(
                "\"Місто \"\"Львів\"\"\",20x15x10,IN_TRANSIT,P001,2.5",
                exporter.row(record)
        );
    }

    @Test
    void escapesLf() {
        ParcelRecord record = new ParcelRecord(
                "P001",
                2.5,
                "20x15x10",
                "Львів\nУкраїна",
                ParcelStatus.IN_TRANSIT
        );

        assertEquals(
                "\"Львів\nУкраїна\",20x15x10,IN_TRANSIT,P001,2.5",
                exporter.row(record)
        );
    }

    @Test
    void escapesCrlf() {
        ParcelRecord record = new ParcelRecord(
                "P001",
                2.5,
                "20x15x10",
                "Львів\r\nУкраїна",
                ParcelStatus.IN_TRANSIT
        );

        assertEquals(
                "\"Львів\r\nУкраїна\",20x15x10,IN_TRANSIT,P001,2.5",
                exporter.row(record)
        );
    }

    @Test
    void escapesCr() {
        ParcelRecord record = new ParcelRecord(
                "P001",
                2.5,
                "20x15x10",
                "Львів\rУкраїна",
                ParcelStatus.IN_TRANSIT
        );

        assertEquals(
                "\"Львів\rУкраїна\",20x15x10,IN_TRANSIT,P001,2.5",
                exporter.row(record)
        );
    }

    @Test
    void escapesMultilineField() {
        ParcelRecord record = new ParcelRecord(
                "P001",
                2.5,
                "20x15x10",
                "Львів,\nвідділення \"№1\"\r\nУкраїна",
                ParcelStatus.IN_TRANSIT
        );

        assertEquals(
                "\"Львів,\nвідділення \"\"№1\"\"\r\nУкраїна\","
                + "20x15x10,IN_TRANSIT,P001,2.5",
                exporter.row(record)
        );
    }

    /**
     * Допоміжна модель для перевірки
     * універсальності CSV-експортера.
     */
    private record TestRecord(

            @CsvColumn("Назва")
            String name,

            @CsvColumn("Кількість")
            int quantity

    ) {
    }

    @Test
    void exporterWorksWithAnotherClass() {
        CsvExporter<TestRecord> genericExporter =
                new CsvExporter<>(TestRecord.class);

        TestRecord record = new TestRecord("Товар", 10);

        assertEquals(
                "Назва,Кількість\nТовар,10",
                genericExporter.export(List.of(record))
        );
    }

    @Test
    void exportFailurePreservesCause() throws IOException {
        Path directory = Files.createDirectory(
                tempDir.resolve("directory.csv"));

        DataStorageException exception = assertThrows(
                DataStorageException.class,
                () -> exporter.exportToFile(
                        List.of(parcel), directory)
        );

        assertNotNull(exception.getCause());

        assertInstanceOf(
                IOException.class,
                exception.getCause()
        );
    }
}