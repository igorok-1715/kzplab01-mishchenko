package ua.lpnu.kzp;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Узагальнене сховище об'єктів із пошуком
 * за ключем та заданою умовою.
 *
 * @param <T> тип об'єктів сховища
 */
public final class Repository<T> {

    private final Map<String, T> storage = new LinkedHashMap<>();
    private final Function<T, String> keyExtractor;

    public Repository(Function<T, String> keyExtractor) {
        if (keyExtractor == null) {
            throw new DataStorageException(
                    "Функція отримання ключа не може бути null");
        }

        this.keyExtractor = keyExtractor;
    }

    public void save(T item) {
        if (item == null) {
            throw new DataStorageException(
                    "Запис не може бути null");
        }

        String key = keyExtractor.apply(item);

        if (key == null || key.isBlank()) {
            throw new DataStorageException(
                    "Ключ запису не може бути порожнім");
        }

        if (storage.containsKey(key)) {
            throw new DataStorageException(
                    "Запис із таким ключем вже існує: " + key);
        }

        storage.put(key, item);
    }

    public Optional<T> findById(String key) {
        return Optional.ofNullable(storage.get(key));
    }

    public List<T> findAll() {
        return List.copyOf(storage.values());
    }

    /**
     * Повертає записи, які відповідають заданій умові.
     *
     * @param predicate умова пошуку
     * @return список знайдених записів
     * @throws DataStorageException якщо умова дорівнює null
     */
    public List<T> find(Predicate<? super T> predicate) {
        if (predicate == null) {
            throw new DataStorageException(
                    "Умова пошуку не може бути null");
        }

        return storage.values()
                .stream()
                .filter(predicate)
                .toList();
    }

    public boolean deleteById(String key) {
        return storage.remove(key) != null;
    }

    public int size() {
        return storage.size();
    }

    public void clear() {
        storage.clear();
    }
}
