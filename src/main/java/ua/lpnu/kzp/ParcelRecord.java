package ua.lpnu.kzp;

import java.util.List;

/**
 * Запис про доставлення посилки.
 *
 * @param trackingNumber номер посилки
 * @param weightKg вага в кілограмах
 * @param dimensions габарити
 * @param city місто доставлення
 * @param status статус посилки
 */
public record ParcelRecord(

        @CsvColumn("Номер")
        String trackingNumber,

        @CsvColumn("Вага")
        double weightKg,

        @CsvColumn("Габарити")
        String dimensions,

        @CsvColumn("Місто")
        String city,

        @CsvColumn("Статус")
        ParcelStatus status
) {

    /**
     * Канонічний конструктор із перевіркою інваріантів.
     */
    public ParcelRecord {

        if (trackingNumber == null || trackingNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "Номер посилки не може бути порожнім");
        }

        if (!Double.isFinite(weightKg) || weightKg <= 0) {
            throw new IllegalArgumentException(
                    "Вага повинна бути додатним скінченним числом");
        }

        if (dimensions == null || dimensions.isBlank()) {
            throw new IllegalArgumentException(
                    "Габарити не можуть бути порожніми");
        }

        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException(
                    "Місто не може бути порожнім");
        }

        if (status == null) {
            throw new IllegalArgumentException(
                    "Статус не може бути null");
        }
    }

    /**
     * Відновлює посилку з одного CSV-запису.
     *
     * @param line CSV-запис
     * @return відновлена посилка
     */
    public static ParcelRecord fromCsv(String line) {
        return fromCsvFields(CsvParser.parseLine(line));
    }

    /**
     * Відновлює посилку з CSV-полів.
     *
     * @param fields список CSV-полів
     * @return відновлена посилка
     * @throws DataStorageException якщо дані некоректні
     */
    public static ParcelRecord fromCsvFields(
            List<String> fields) {

        if (fields == null || fields.size() != 5) {
            throw new DataStorageException(
                    "Очікується 5 CSV-полів");
        }

        try {

            if (fields.stream().anyMatch(value -> value == null)) {
                throw new IllegalArgumentException(
                        "CSV-поля не можуть містити null");
            }

            String city = fields.get(0);
            String dimensions = fields.get(1);

            ParcelStatus status =
                    ParcelStatus.valueOf(fields.get(2));

            String trackingNumber = fields.get(3);

            double weightKg =
                    Double.parseDouble(fields.get(4));

            return new ParcelRecord(
                    trackingNumber,
                    weightKg,
                    dimensions,
                    city,
                    status
            );

        } catch (IllegalArgumentException e) {
            throw new DataStorageException(
                    "Помилка відновлення посилки з CSV", e);
        }
    }
}
