package ua.lpnu.kzp;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.List;

/**
 * Консольна програма обробки доставлень посилок.
 */
public final class Main {

    private Main() {
    }

    /**
     * Точка входу до програми.
     *
     * @param args аргументи командного рядка
     */
    public static void main(String[] args) {
        run(args, System.out);
    }

    /**
     * Виконує головний сценарій програми.
     *
     * @param args аргументи командного рядка
     * @param out потік виведення
     */
    static void run(String[] args, PrintStream out) {

        Path input = Path.of("data", "input.csv");
        Path output = Path.of("out", "report.txt");

        // CSV-сценарій лабораторної №5 за замовчуванням
        Path csvInput = Path.of("data", "parcels.csv");

        Path exportDir = Path.of("target", "exports");

        boolean legacyMode = false;
        boolean explicitCsvMode = false;

        // Обробка аргументів командного рядка
        for (int i = 0; i < args.length; i++) {

            String argument = args[i];

            if ("--help".equals(argument)) {

                out.printf(
                        "Використання: java -jar lab01.jar "
                        + "[--help] [--version] "
                        + "[--input <файл>] "
                        + "[--output <файл>] "
                        + "[--csv-input <файл>] "
                        + "[--export-dir <директорія>]%n"
                );

                out.println(
                        "Без аргументів запускається "
                        + "лабораторна робота №5."
                );

                return;

            } else if ("--version".equals(argument)) {

                out.printf("lab01 %s%n", version());
                return;

            } else if ("--input".equals(argument)
                    || "--output".equals(argument)
                    || "--csv-input".equals(argument)
                    || "--export-dir".equals(argument)) {

                if (i + 1 >= args.length
                        || args[i + 1].startsWith("--")) {

                    out.printf(
                            "Для %s потрібне значення%n",
                            argument
                    );

                    return;
                }

                Path value = Path.of(args[++i]);

                switch (argument) {

                    case "--input" -> {
                        input = value;
                        legacyMode = true;
                    }

                    case "--output" -> {
                        output = value;
                        legacyMode = true;
                    }

                    case "--csv-input" -> {
                        csvInput = value;
                        explicitCsvMode = true;
                    }

                    case "--export-dir" -> {
                        exportDir = value;
                        explicitCsvMode = true;
                    }

                    default -> {
                        return;
                    }
                }

            } else {

                out.printf(
                        "Невідомий параметр: %s%n",
                        argument
                );

                return;
            }
        }

        try {

            // Новий сценарій лабораторної роботи №5
            if (!legacyMode || explicitCsvMode) {

                runCsvScenario(
                        csvInput,
                        exportDir,
                        out
                );

                return;
            }

            // Сумісність із попередніми лабораторними
            List<String> lines =
                    FileReport.readLines(input);

            String report =
                    ParcelReport.buildReport(lines);

            out.print(report);

            FileReport.writeReport(output, report);

        } catch (IOException e) {

            out.printf(
                    "Помилка файлу: %s%n",
                    e.getMessage()
            );

        } catch (DataStorageException e) {

            out.printf(
                    "Помилка сховища: %s%n",
                    e.getMessage()
            );
        }
    }

    /**
     * Виконує повний цикл файлового імпорту,
     * пошуку, експорту та повторного імпорту.
     *
     * @param input шлях до вхідного CSV-файла
     * @param exportDir директорія експорту
     * @param out потік виведення
     */
    private static void runCsvScenario(
            Path input,
            Path exportDir,
            PrintStream out) {

        ParcelCsvStorage storage =
                new ParcelCsvStorage();

        Repository<ParcelRecord> repository =
                new Repository<>(
                        ParcelRecord::trackingNumber
                );

        out.println("========================================");
        out.println("ЛАБОРАТОРНА РОБОТА №5");
        out.println("Варіант №15 — Доставлення посилок");
        out.println("========================================");

        // 1. Імпорт посилок із фізичного CSV-файла

        List<ParcelRecord> imported =
                storage.importFromFile(input);

        // Завантаження посилок у сховище

        imported.forEach(repository::save);

        out.println("\n1. Імпорт CSV");

        out.println("Вхідний файл: " + input);

        out.println(
                "Імпортовано посилок: "
                + repository.size()
        );

        // 2. Пошук посилок за Predicate

        List<ParcelRecord> inTransit =
                repository.find(
                        parcel -> parcel.status()
                                == ParcelStatus.IN_TRANSIT
                );

        out.println("\n2. Пошук за Predicate");

        out.println(
                "Посилок у дорозі: "
                + inTransit.size()
        );

        inTransit.forEach(parcel ->
                out.printf(
                        "%s — %s%n",
                        parcel.trackingNumber(),
                        parcel.city()
                )
        );

        // Отримання всіх записів зі сховища

        List<ParcelRecord> parcels =
                repository.findAll();

        // Формування шляхів вихідних файлів

        Path csvPath =
                exportDir.resolve("parcels.csv");

        Path jsonPath =
                exportDir.resolve("parcels.json");

        // 3. Експорт у CSV

        storage.exportToFile(parcels, csvPath);

        out.println("\n3. Експорт CSV");

        out.println("CSV-файл: " + csvPath);

        // 4. Експорт у JSON

        Exporter<ParcelRecord> jsonExporter =
                new JsonExporter<>(ParcelRecord.class);

        jsonExporter.exportToFile(
                parcels,
                jsonPath
        );

        out.println("\n4. Експорт JSON");

        out.println("JSON-файл: " + jsonPath);

        // 5. Повторний імпорт експортованого CSV

        List<ParcelRecord> restored =
                storage.importFromFile(csvPath);

        out.println("\n5. Повторний імпорт CSV");

        out.println(
                "Відновлено посилок: "
                + restored.size()
        );

        // 6. Перевірка файлового Round-trip

        out.println("\n6. Перевірка Round-trip");

        if (!parcels.equals(restored)) {

            throw new DataStorageException(
                    "Round-trip: дані не збігаються"
            );
        }

        out.println("Round-trip: SUCCESS");

        out.println(
                "Початкові та відновлені дані збігаються."
        );

        out.println("\n========================================");
        out.println("Обробку успішно завершено.");
        out.println("========================================");
    }

    /**
     * Повертає версію програми з маніфесту JAR.
     *
     * @return версія програми або dev
     */
    static String version() {

        String v = Main.class
                .getPackage()
                .getImplementationVersion();

        return v == null ? "dev" : v;
    }
}
