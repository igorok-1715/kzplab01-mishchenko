package ua.lpnu.kzp;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тести кешування Reflection-полів
 * та підтримки успадкування.
 */
class CsvFieldResolverTest {

    static class BaseParcel {

        @CsvColumn(name = "Номер", order = 1)
        private final String trackingNumber = "P001";
    }

    static class ExtendedParcel extends BaseParcel {

        @CsvColumn(name = "Місто", order = 2)
        private final String city = "Львів";
    }

    @Test
    void cacheReusesResolvedFields() {

        assertSame(
                CsvFieldResolver.getFields(ParcelRecord.class),
                CsvFieldResolver.getFields(ParcelRecord.class)
        );
    }

    @Test
    void cachedAndUncachedFieldsAreEqual() {

        assertEquals(
                CsvFieldResolver.getFields(ParcelRecord.class),
                CsvFieldResolver.getFieldsWithoutCache(
                        ParcelRecord.class)
        );
    }

    @Test
    void csvSupportsInheritedFields() {

        CsvExporter<ExtendedParcel> exporter =
                new CsvExporter<>(ExtendedParcel.class);

        assertEquals("Номер,Місто", exporter.header());

        assertEquals(
                "P001,Львів",
                exporter.row(new ExtendedParcel())
        );
    }

    @Test
    void jsonSupportsInheritedFields() {

        JsonExporter<ExtendedParcel> exporter =
                new JsonExporter<>(ExtendedParcel.class);

        String json = exporter.export(
                List.of(new ExtendedParcel()));

        assertTrue(json.contains("\"Номер\": \"P001\""));
        assertTrue(json.contains("\"Місто\": \"Львів\""));
    }

    @Test
    void csvCachePreservesExportResult() {

        List<ParcelRecord> parcels = List.of(
                new ParcelRecord(
                        "P001", 2.5, "20x15x10",
                        "Львів", ParcelStatus.IN_TRANSIT)
        );

        CsvExporter<ParcelRecord> cached =
                new CsvExporter<>(ParcelRecord.class, true);

        CsvExporter<ParcelRecord> uncached =
                new CsvExporter<>(ParcelRecord.class, false);

        assertEquals(
                uncached.export(parcels),
                cached.export(parcels)
        );
    }

    @Test
    void jsonCachePreservesExportResult() {

        List<ParcelRecord> parcels = List.of(
                new ParcelRecord(
                        "P001", 2.5, "20x15x10",
                        "Львів", ParcelStatus.IN_TRANSIT)
        );

        JsonExporter<ParcelRecord> cached =
                new JsonExporter<>(ParcelRecord.class, true);

        JsonExporter<ParcelRecord> uncached =
                new JsonExporter<>(ParcelRecord.class, false);

        assertEquals(
                uncached.export(parcels),
                cached.export(parcels)
        );
    }
}
