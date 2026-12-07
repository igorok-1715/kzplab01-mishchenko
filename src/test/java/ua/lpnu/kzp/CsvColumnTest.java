package ua.lpnu.kzp;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Модульні тести анотації CsvColumn.
 */
class CsvColumnTest {

    @Test
    void annotationAvailableAtRuntime() {
        Retention retention =
                CsvColumn.class.getAnnotation(Retention.class);

        assertNotNull(retention);
        assertEquals(RetentionPolicy.RUNTIME, retention.value());
    }

    @Test
    void trackingNumberHasCorrectAnnotation()
            throws NoSuchFieldException {

        Field field =
                ParcelRecord.class.getDeclaredField("trackingNumber");

        CsvColumn annotation =
                field.getAnnotation(CsvColumn.class);

        assertNotNull(annotation);
        assertEquals("Номер", annotation.value());
    }

    @Test
    void allParcelFieldsAreAnnotated() {
        long count = Arrays.stream(
                        ParcelRecord.class.getDeclaredFields())
                .filter(field ->
                        field.isAnnotationPresent(CsvColumn.class))
                .count();

        assertEquals(5, count);
    }

    @Test
    void statusHasCorrectAnnotation()
            throws NoSuchFieldException {

        Field field =
                ParcelRecord.class.getDeclaredField("status");

        CsvColumn annotation =
                field.getAnnotation(CsvColumn.class);

        assertNotNull(annotation);
        assertEquals("Статус", annotation.value());
    }

    /**
     * Перевіряє сортування за назвою Java-поля.
     */
    @Test
    void fieldsAreSortedByJavaFieldName() {
        assertEquals(
                List.of(
                        "city",
                        "dimensions",
                        "status",
                        "trackingNumber",
                        "weightKg"
                ),
                CsvFieldResolver.getFields(ParcelRecord.class)
                        .stream()
                        .map(Field::getName)
                        .toList()
        );
    }

    /**
     * Перевіряє відповідність контракту анотації
     * вимогам методичних вказівок.
     */
    @Test
    void annotationHasCorrectContract()
            throws NoSuchMethodException {

        assertEquals(
                String.class,
                CsvColumn.class
                        .getDeclaredMethod("value")
                        .getReturnType()
        );

        assertEquals(
                1,
                CsvColumn.class.getDeclaredMethods().length
        );

        assertThrows(
                NoSuchMethodException.class,
                () -> CsvColumn.class.getDeclaredMethod("name")
        );

        assertThrows(
                NoSuchMethodException.class,
                () -> CsvColumn.class.getDeclaredMethod("order")
        );
    }
}