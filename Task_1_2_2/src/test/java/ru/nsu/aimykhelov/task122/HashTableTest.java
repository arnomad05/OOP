package ru.nsu.aimykhelov.task122;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;

/**
 * Тестовый класс для проверки функциональности контейнера {@link HashTable}.
 */
public class HashTableTest {

    /**
     * Проверяет создание пустой хеш-таблицы: размер должен быть равен нулю,
     * а метод {@code isEmpty()} должен возвращать {@code true}.
     */
    @Test
    void testCreateEmpty() {
        HashTable<String, Number> table = new HashTable<>();
        assertEquals(0, table.size());
        assertTrue(table.isEmpty());
    }

    /**
     * Проверяет добавление и поиск значений по ключу: после добавления
     * двух пар метод {@code get} должен возвращать соответствующие значения,
     * а для отсутствующего ключа — {@code null}.
     */
    @Test
    void testPutAndGet() {
        HashTable<String, Number> table = new HashTable<>();
        table.put("one", 1);
        table.put("two", 2);
        assertEquals(1, table.get("one"));
        assertEquals(2, table.get("two"));
        assertNull(table.get("three"));
        assertEquals(2, table.size());
    }

    /**
     * Проверяет перезапись значения при повторном добавлении существующего ключа:
     * метод {@code put} должен вернуть старое значение, сохранить новое
     * и не увеличивать размер таблицы.
     */
    @Test
    void testPutOverwrite() {
        HashTable<String, Number> table = new HashTable<>();
        table.put("one", 1);
        Number old = table.put("one", 2);
        assertEquals(1, old);
        assertEquals(2, table.get("one"));
        assertEquals(1, table.size());
    }

    /**
     * Проверяет обновление значения по существующему ключу: метод {@code update}
     * должен вернуть старое значение, сохранить новое и не изменять размер таблицы.
     */
    @Test
    void testUpdate() {
        HashTable<String, Number> table = new HashTable<>();
        table.put("one", 1);
        Number old = table.update("one", 1.5);
        assertEquals(1, old);
        assertEquals(1.5, table.get("one"));
        assertEquals(1, table.size());
    }

    /**
     * Проверяет, что обновление значения по отсутствующему ключу
     * выбрасывает {@link NoSuchElementException}.
     */
    @Test
    void testUpdateMissing() {
        HashTable<String, Number> table = new HashTable<>();
        assertThrows(NoSuchElementException.class, () -> table.update("missing", 1));
    }

    /**
     * Проверяет удаление существующей пары ключ-значение: метод {@code remove}
     * должен вернуть {@code true}, удалить пару и уменьшить размер таблицы,
     * не затрагивая другие элементы.
     */
    @Test
    void testRemove() {
        HashTable<String, Number> table = new HashTable<>();
        table.put("one", 1);
        table.put("two", 2);
        assertTrue(table.remove("one", 1));
        assertFalse(table.containsKey("one"));
        assertEquals(1, table.size());
        assertEquals(2, table.get("two"));
    }

    /**
     * Проверяет, что удаление отсутствующего ключа или пары с неверным
     * значением возвращает {@code false} и не изменяет содержимое таблицы.
     */
    @Test
    void testRemoveMissing() {
        HashTable<String, Number> table = new HashTable<>();
        table.put("one", 1);
        assertFalse(table.remove("missing", 1));
        assertFalse(table.remove("one", 2));
        assertEquals(1, table.get("one"));
    }

    /**
     * Проверяет метод {@code containsKey}: для существующего ключа должно
     * возвращаться {@code true}, для отсутствующего — {@code false}.
     */
    @Test
    void testContainsKey() {
        HashTable<String, Number> table = new HashTable<>();
        table.put("one", 1);
        assertTrue(table.containsKey("one"));
        assertFalse(table.containsKey("two"));
    }

    /**
     * Проверяет методы {@code size} и {@code isEmpty}: пустая таблица должна
     * иметь размер ноль и быть пустой, после добавления элементов — нет.
     */
    @Test
    void testSizeAndIsEmpty() {
        HashTable<String, Number> table = new HashTable<>();
        assertTrue(table.isEmpty());
        table.put("a", 1);
        table.put("b", 2);
        assertEquals(2, table.size());
        assertFalse(table.isEmpty());
    }

    /**
     * Проверяет метод {@code clear}: после очистки размер должен стать нулевым,
     * таблица — пустой, а поиск любого ключа должен возвращать {@code null}.
     */
    @Test
    void testClear() {
        HashTable<String, Number> table = new HashTable<>();
        table.put("a", 1);
        table.put("b", 2);
        table.clear();
        assertEquals(0, table.size());
        assertTrue(table.isEmpty());
        assertNull(table.get("a"));
    }

    /**
     * Проверяет метод {@code equals}: таблицы с одинаковым содержимым должны
     * быть равны, таблица равна самой себе, а таблицы с разным содержимым,
     * а также {@code null} и объекты другого типа — не равны.
     */
    @Test
    void testEquals() {
        HashTable<String, Number> a = new HashTable<>();
        HashTable<String, Number> b = new HashTable<>();
        a.put("one", 1);
        a.put("two", 2);
        b.put("one", 1);
        b.put("two", 2);
        assertEquals(a, b);
        assertEquals(a, a);
        b.put("three", 3);
        assertFalse(a.equals(b));
        assertFalse(a.equals(null));
        assertFalse(a.equals("not a table"));
    }

    /**
     * Проверяет метод {@code toString}: строковое представление должно быть
     * заключено в фигурные скобки и содержать пары ключ-значение в формате
     * {@code key=value}.
     */
    @Test
    void testToString() {
        HashTable<String, Number> table = new HashTable<>();
        table.put("one", 1);
        String s = table.toString();
        assertTrue(s.startsWith("{") && s.endsWith("}"));
        assertTrue(s.contains("one=1"));
    }

    /**
     * Проверяет итерирование по элементам коллекции: итератор должен обойти
     * все добавленные пары, вернув корректное количество элементов и ключей.
     */
    @Test
    void testIteration() {
        HashTable<String, Number> table = new HashTable<>();
        table.put("a", 1);
        table.put("b", 2);
        table.put("c", 3);
        int count = 0;
        List<String> keys = new ArrayList<>();
        for (HashTable.Entry<String, Number> entry : table) {
            count++;
            keys.add(entry.getKey());
        }
        assertEquals(3, count);
        assertTrue(keys.contains("a"));
        assertTrue(keys.contains("b"));
        assertTrue(keys.contains("c"));
    }

    /**
     * Проверяет, что при модификации таблицы во время итерирования
     * выбрасывается {@link ConcurrentModificationException}.
     */
    @Test
    void testIterationConcurrentModification() {
        HashTable<String, Number> table = new HashTable<>();
        table.put("a", 1);
        table.put("b", 2);
        assertThrows(ConcurrentModificationException.class, () -> {
            for (HashTable.Entry<String, Number> entry : table) {
                table.put("c", 3);
            }
        });
    }

    /**
     * Проверяет, что при модификации таблицы внутри {@code forEach}
     * выбрасывается {@link ConcurrentModificationException}.
     */
    @Test
    void testForEachConcurrentModification() {
        HashTable<String, Number> table = new HashTable<>();
        table.put("a", 1);
        table.put("b", 2);
        assertThrows(ConcurrentModificationException.class,
                () -> table.forEach((k, v) -> table.put("c", 3)));
    }

    /**
     * Проверяет обработку коллизий: ключи с одинаковым хеш-кодом должны
     * корректно сохраняться, находиться и удаляться независимо друг от друга.
     */
    @Test
    void testCollisions() {
        HashTable<String, Number> table = new HashTable<>(4);
        table.put("Aa", 1);
        table.put("BB", 2);
        assertEquals(1, table.get("Aa"));
        assertEquals(2, table.get("BB"));
        assertEquals(2, table.size());
        assertTrue(table.remove("Aa", 1));
        assertEquals(2, table.get("BB"));
        assertFalse(table.containsKey("Aa"));
    }

    /**
     * Проверяет автоматическое изменение размера при превышении коэффициента
     * заполнения: после добавления большого числа элементов все значения
     * должны оставаться корректными.
     */
    @Test
    void testResize() {
        HashTable<Integer, Integer> table = new HashTable<>(2);
        for (int i = 0; i < 100; i++) {
            table.put(i, i * 10);
        }
        assertEquals(100, table.size());
        for (int i = 0; i < 100; i++) {
            assertEquals(i * 10, table.get(i));
        }
    }

    /**
     * Проверяет поддержку {@code null} в качестве ключа: добавление, поиск,
     * проверка наличия, обновление и удаление пары с {@code null}-ключом
     * должны работать корректно.
     */
    @Test
    void testNullKey() {
        HashTable<String, Number> table = new HashTable<>();
        table.put(null, 42);
        assertEquals(42, table.get(null));
        assertTrue(table.containsKey(null));
        assertEquals(42, table.update(null, 43));
        assertTrue(table.remove(null, 43));
        assertFalse(table.containsKey(null));
    }

    /**
     * Проверяет пример из задания: после {@code put("one", 1)} и
     * {@code update("one", 1.0)} метод {@code get("one")} должен вернуть {@code 1.0}.
     */
    @Test
    void testExampleFromTask() {
        HashTable<String, Number> hashTable = new HashTable<>();
        hashTable.put("one", 1);
        hashTable.update("one", 1.0);
        assertEquals(1.0, hashTable.get("one"));
    }
}