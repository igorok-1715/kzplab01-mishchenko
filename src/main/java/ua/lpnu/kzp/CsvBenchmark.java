package ua.lpnu.kzp;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Порівняння продуктивності CSV-експорту
 * з кешуванням Reflection-полів та без нього.
 * Варіант №15 — Доставлення посилок.
 */
public final class CsvBenchmark {

    private CsvBenchmark() {
    }

    public static void main(String[] args) {

        int count = 100_000;
        int iterations = 5;

        List<ParcelRecord> parcels = new ArrayList<>();

        String[] cities = {
                "Львів", "Київ", "Одеса",
                "Харків", "Дніпро"
        };

        // Формування набору даних.
        for (int i = 0; i < count; i++) {

            parcels.add(new ParcelRecord(
                    "P" + (i + 1),
                    0.5 + (i % 100) * 0.1,
                    "20x15x10",
                    cities[i % cities.length],
                    i % 2 == 0
                            ? ParcelStatus.IN_TRANSIT
                            : ParcelStatus.DELIVERED
            ));
        }

        CsvExporter<ParcelRecord> cached =
                new CsvExporter<>(ParcelRecord.class, true);

        CsvExporter<ParcelRecord> uncached =
                new CsvExporter<>(ParcelRecord.class, false);

        // Прогрів JVM та перевірка однаковості результатів.
        for (int i = 0; i < 3; i++) {

            String first = cached.export(parcels);
            String second = uncached.export(parcels);

            if (!first.equals(second)) {
                throw new IllegalStateException(
                        "Результати експорту відрізняються");
            }
        }

        long cachedTotal = 0;
        long uncachedTotal = 0;

        System.out.println("CSV Benchmark");
        System.out.println("Кількість посилок: " + count);
        System.out.println("Кількість вимірювань: " + iterations);
        System.out.println();

        // Вимірювання часу повного CSV-експорту.
        for (int i = 0; i < iterations; i++) {

            long cachedTime;
            long uncachedTime;

            // Чергування порядку запуску.
            if (i % 2 == 0) {
                cachedTime = measure(cached, parcels);
                uncachedTime = measure(uncached, parcels);
            } else {
                uncachedTime = measure(uncached, parcels);
                cachedTime = measure(cached, parcels);
            }

            cachedTotal += cachedTime;
            uncachedTotal += uncachedTime;

            System.out.printf(
                    Locale.US,
                    "Вимірювання %d: з кешем %.3f мс, "
                            + "без кешу %.3f мс%n",
                    i + 1,
                    cachedTime / 1_000_000.0,
                    uncachedTime / 1_000_000.0
            );
        }

        double cachedAverage =
                cachedTotal / (iterations * 1_000_000.0);

        double uncachedAverage =
                uncachedTotal / (iterations * 1_000_000.0);

        double speedup = uncachedAverage / cachedAverage;

        double reduction =
                (1.0 - cachedAverage / uncachedAverage) * 100;

        System.out.println();
        System.out.println("Результати порівняння:");

        System.out.printf(
                Locale.US,
                "Середній час з кешем: %.3f мс%n",
                cachedAverage
        );

        System.out.printf(
                Locale.US,
                "Середній час без кешу: %.3f мс%n",
                uncachedAverage
        );

        System.out.printf(
                Locale.US,
                "Прискорення: %.2f раза%n",
                speedup
        );

        System.out.printf(
                Locale.US,
                "Скорочення часу: %.2f%%%n",
                reduction
        );

        System.out.println(
                "Результати CSV-експорту однакові: true");
    }

    /**
     * Вимірює час формування повного CSV-документа.
     */
    private static long measure(
            CsvExporter<ParcelRecord> exporter,
            List<ParcelRecord> parcels) {

        long start = System.nanoTime();

        String result = exporter.export(parcels);

        long elapsed = System.nanoTime() - start;

        if (result.isEmpty()) {
            throw new IllegalStateException(
                    "CSV-документ порожній");
        }

        return elapsed;
    }
}
