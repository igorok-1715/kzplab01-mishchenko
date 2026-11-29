package ua.lpnu.kzp;

import java.nio.file.Path;
import java.util.List;

/**
 * Демонстрація експорту даних про посилки
 * у формати CSV та JSON.
 * Варіант №15.
 */
public final class ExportDemo {

    private ExportDemo() {
    }

    public static void main(String[] args) {

        Repository<ParcelRecord> repository =
                new Repository<>(ParcelRecord::trackingNumber);

        repository.save(new ParcelRecord(
                "P001",
                2.5,
                "20x15x10",
                "Львів",
                ParcelStatus.IN_TRANSIT
        ));

        repository.save(new ParcelRecord(
                "P002",
                10.0,
                "50x40x30",
                "Київ",
                ParcelStatus.DELIVERED
        ));

        repository.save(new ParcelRecord(
                "P003",
                0.8,
                "15x10x5",
                "Одеса",
                ParcelStatus.IN_TRANSIT
        ));

        List<ParcelRecord> parcels = repository.findAll();

        Exporter<ParcelRecord> csvExporter =
                new CsvExporter<>(ParcelRecord.class);

        Exporter<ParcelRecord> jsonExporter =
                new JsonExporter<>(ParcelRecord.class);

        Path csvPath = Path.of("target", "exports", "parcels.csv");

        Path jsonPath = Path.of("target", "exports", "parcels.json");

        csvExporter.exportToFile(parcels, csvPath);
        jsonExporter.exportToFile(parcels, jsonPath);

        System.out.println("Кількість посилок: " + parcels.size());
        System.out.println("CSV-файл: " + csvPath);
        System.out.println("JSON-файл: " + jsonPath);
        System.out.println("Експорт успішно завершено.");
    }
}