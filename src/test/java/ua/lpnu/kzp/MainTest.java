package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Інтеграційні тести головної програми.
 * Варіант №15 — Доставлення посилок.
 */
class MainTest {

    private static String run(String... args) {

        ByteArrayOutputStream buffer =
                new ByteArrayOutputStream();

        PrintStream out = new PrintStream(
                buffer, true, StandardCharsets.UTF_8);

        Main.run(args, out);

        return buffer.toString(StandardCharsets.UTF_8);
    }

    // Попередні тести головної програми

    @Test
    void helpPrintsUsage() {
        assertTrue(run("--help").contains("Використання"));
    }

    @Test
    void versionPrintsName() {
        assertTrue(run("--version").startsWith("lab01 "));
    }

    @Test
    void inputWithoutValueIsReported() {

        assertTrue(
                run("--input").contains(
                        "Для --input потрібне значення")
        );
    }

    @Test
    void outputWithoutValueIsReported() {

        assertTrue(
                run("--output").contains(
                        "Для --output потрібне значення")
        );
    }

    @Test
    void unknownOptionIsReported() {

        assertTrue(
                run("--inpt").contains(
                        "Невідомий параметр: --inpt")
        );
    }

    @Test
    void missingInputFileIsReported(@TempDir Path dir) {

        String text = run(
                "--input",
                dir.resolve("nope.csv").toString()
        );

        assertTrue(text.contains("Помилка файлу"));
    }

    @Test
    void reportIsPrintedAndWritten(@TempDir Path dir)
            throws IOException {

        Path in = dir.resolve("in.csv");

        Path out = dir.resolve("sub")
                .resolve("report.txt");

        Files.writeString(
                in,
                "P001;2.0;Львів;3;true\n"
                + "P002;4.0;Київ;5;false\n",
                StandardCharsets.UTF_8
        );

        String text = run(
                "--input", in.toString(),
                "--output", out.toString()
        );

        assertTrue(
                text.contains("Коректних записів: 2")
        );

        assertTrue(
                text.contains("Середня вага: 3.00 кг")
        );

        String written = Files.readString(
                out, StandardCharsets.UTF_8);

        assertTrue(
                written.contains("Найбільший термін: 5 дн.")
        );
    }

    // Інтеграційні тести лабораторної №5

    @Test
    void helpContainsCsvInputOption() {

        assertTrue(
                run("--help").contains("--csv-input")
        );
    }

    @Test
    void csvInputWithoutValueIsReported() {

        assertTrue(
                run("--csv-input").contains(
                        "Для --csv-input потрібне значення")
        );
    }

    @Test
    void missingCsvInputFileIsReported(@TempDir Path dir) {

        String text = run(
                "--csv-input",
                dir.resolve("missing.csv").toString(),
                "--export-dir",
                dir.resolve("exports").toString()
        );

        assertTrue(
                text.contains("Помилка сховища")
        );

        assertFalse(
                text.contains("Round-trip: SUCCESS")
        );
    }

    @Test
    void invalidCsvHeaderIsReported(@TempDir Path dir)
            throws IOException {

        Path input = dir.resolve("invalid.csv");

        Files.writeString(
                input,
                "Неправильний заголовок\n"
                + "P001,2.5,20x15x10,Львів,IN_TRANSIT",
                StandardCharsets.UTF_8
        );

        String text = run(
                "--csv-input", input.toString(),
                "--export-dir",
                dir.resolve("exports").toString()
        );

        assertTrue(
                text.contains("Помилка сховища")
        );

        assertTrue(
                text.contains(
                        "Некоректний заголовок CSV-файла")
        );

        assertFalse(
                text.contains("Round-trip: SUCCESS")
        );
    }

    /**
     * Перевіряє повний файловий round-trip.
     * Вихідні файли ізольовано через TempDir.
     */
    @Test
    void csvScenarioCompletesFullRoundTrip(@TempDir Path dir)
            throws IOException {

        Path input = dir.resolve("parcels.csv");
        Path exportDir = dir.resolve("exports");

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
                        "Одеса", ParcelStatus.IN_TRANSIT
                )
        );

        ParcelCsvStorage storage =
                new ParcelCsvStorage();

        storage.exportToFile(original, input);

        String text = run(
                "--csv-input", input.toString(),
                "--export-dir", exportDir.toString()
        );

        assertTrue(
                text.contains("Імпортовано посилок: 3")
        );

        assertTrue(
                text.contains("Посилок у дорозі: 2")
        );

        assertTrue(text.contains("Експорт CSV"));
        assertTrue(text.contains("Експорт JSON"));

        assertTrue(
                text.contains("Відновлено посилок: 3")
        );

        assertTrue(
                text.contains("Round-trip: SUCCESS")
        );

        assertTrue(
                text.contains("Обробку успішно завершено")
        );

        assertFalse(
                text.contains("Помилка сховища")
        );

        Path csv = exportDir.resolve("parcels.csv");
        Path json = exportDir.resolve("parcels.json");

        assertTrue(Files.isRegularFile(csv));
        assertTrue(Files.isRegularFile(json));

        List<ParcelRecord> restored =
                storage.importFromFile(csv);

        assertEquals(original, restored);

        String jsonContent = Files.readString(
                json, StandardCharsets.UTF_8);

        String expectedJson =
                new JsonExporter<>(ParcelRecord.class)
                        .export(original);

        assertEquals(expectedJson, jsonContent);
    }

    // Додаткові тести фінального виправлення

    /**
     * Перевіряє наявність параметра export-dir
     * у довідці програми.
     */
    @Test
    void helpContainsExportDirOption() {

        assertTrue(
                run("--help").contains("--export-dir")
        );
    }

    /**
     * Перевіряє обробку параметра
     * export-dir без значення.
     */
    @Test
    void exportDirWithoutValueIsReported() {

        assertTrue(
                run("--export-dir").contains(
                        "Для --export-dir потрібне значення")
        );
    }

    /**
     * Перевіряє запуск лабораторної №5
     * без аргументів командного рядка.
     */
    @Test
    void defaultScenarioRunsWithoutArguments() {

        String text = run();

        assertTrue(
                text.contains("ЛАБОРАТОРНА РОБОТА №5")
        );

        assertTrue(
                text.contains("Імпортовано посилок: 5")
        );

        assertTrue(
                text.contains("Посилок у дорозі: 2")
        );

        assertTrue(
                text.contains("Відновлено посилок: 5")
        );

        assertTrue(
                text.contains("Round-trip: SUCCESS")
        );

        assertFalse(
                text.contains("Помилка сховища")
        );
    }

    /**
     * Перевіряє налаштовувану директорію експорту
     * та використання стандартного вхідного CSV.
     */
    @Test
    void customExportDirectoryIsUsed(@TempDir Path dir) {

        Path exportDir = dir.resolve("custom-exports");

        String text = run(
                "--export-dir", exportDir.toString()
        );

        Path csv = exportDir.resolve("parcels.csv");
        Path json = exportDir.resolve("parcels.json");

        assertTrue(Files.isRegularFile(csv));
        assertTrue(Files.isRegularFile(json));

        assertTrue(
                text.contains("Round-trip: SUCCESS")
        );

        ParcelCsvStorage storage =
                new ParcelCsvStorage();

        List<ParcelRecord> original =
                storage.importFromFile(
                        Path.of("data", "parcels.csv")
                );

        List<ParcelRecord> restored =
                storage.importFromFile(csv);

        assertEquals(original, restored);
    }
}