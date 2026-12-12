package ru.nsu.aimykhelov.task122;

import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.BiConsumer;

/**
 * Параметризованный контейнер хеш-таблицы, хранящий пары ключ-значение
 * и обеспечивающий константное время выполнения операций добавления,
 * поиска и удаления значений по ключу. Коллизии разрешаются методом цепочек,
 * оптимальный объём памяти поддерживается за счёт динамического изменения размера.
 *
 * @param <K> тип ключей, поддерживаемых хеш-таблицей
 * @param <V> тип отображаемых значений
 */
public class HashTable<K, V> implements Iterable<HashTable.Entry<K, V>> {

    /**
     * Начальная ёмкость хеш-таблицы по умолчанию.
     */
    private static final int DEFAULT_CAPACITY = 16;

    /**
     * Пороговое значение коэффициента заполнения, при достижении которого
     * выполняется изменение размера.
     */
    private static final double LOAD_FACTOR = 0.75;

    /**
     * Массив корзин, каждая корзина представляет собой связный список записей.
     */
    private Entry<K, V>[] buckets;

    /**
     * Количество пар ключ-значение в хеш-таблице.
     */
    private int size;

    /**
     * Счётчик модификаций, используемый для обнаружения конкурентного
     * изменения во время итерирования.
     */
    private int modCount;

    /**
     * Одна пара ключ-значение, хранящаяся в хеш-таблице.
     *
     * @param <K> тип ключа
     * @param <V> тип значения
     */
    public static class Entry<K, V> {
        private final K key;
        private V value;
        private Entry<K, V> next;

        /**
         * Создаёт новую запись с указанными ключом, значением и следующей записью.
         *
         * @param key   ключ записи
         * @param value значение записи
         * @param next  следующая запись в той же корзине
         */
        Entry(K key, V value, Entry<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }

        /**
         * Возвращает ключ данной записи.
         *
         * @return ключ
         */
        public K getKey() {
            return key;
        }

        /**
         * Возвращает значение данной записи.
         *
         * @return значение
         */
        public V getValue() {
            return value;
        }
    }

    /**
     * Создаёт пустую хеш-таблицу с начальной ёмкостью по умолчанию.
     */
    @SuppressWarnings("unchecked")
    public HashTable() {
        this.buckets = new Entry[DEFAULT_CAPACITY];
        this.size = 0;
        this.modCount = 0;
    }

    /**
     * Создаёт пустую хеш-таблицу с указанной начальной ёмкостью.
     *
     * @param initialCapacity начальная ёмкость хеш-таблицы
     * @throws IllegalArgumentException если начальная ёмкость отрицательна
     */
    @SuppressWarnings("unchecked")
    public HashTable(int initialCapacity) {
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("Начальная ёмкость не может быть отрицательной");
        }
        int capacity = Math.max(1, initialCapacity);
        this.buckets = new Entry[capacity];
        this.size = 0;
        this.modCount = 0;
    }

    /**
     * Вычисляет индекс корзины для указанного ключа.
     *
     * @param key      ключ для хеширования
     * @param capacity текущая ёмкость хеш-таблицы
     * @return индекс корзины
     */
    private int hash(K key, int capacity) {
        return (key == null ? 0 : key.hashCode() & 0x7fffffff) % capacity;
    }

    /**
     * Добавляет пару ключ-значение в хеш-таблицу. Если ключ уже существует,
     * значение заменяется, а старое значение возвращается.
     *
     * @param key   ключ для добавления
     * @param value значение, ассоциируемое с ключом
     * @return предыдущее значение, ассоциированное с ключом, или {@code null}, если его не было
     */
    public V put(K key, V value) {
        if (size >= buckets.length * LOAD_FACTOR) {
            resize(buckets.length * 2);
        }
        int index = hash(key, buckets.length);
        Entry<K, V> current = buckets[index];
        while (current != null) {
            if (Objects.equals(current.key, key)) {
                V oldValue = current.value;
                current.value = value;
                return oldValue;
            }
            current = current.next;
        }
        buckets[index] = new Entry<>(key, value, buckets[index]);
        size++;
        modCount++;
        return null;
    }

    /**
     * Удаляет пару ключ-значение с указанными ключом и значением из хеш-таблицы.
     *
     * @param key   ключ для удаления
     * @param value значение для удаления
     * @return {@code true}, если пара была найдена и удалена, {@code false} в противном случае
     */
    public boolean remove(K key, V value) {
        int index = hash(key, buckets.length);
        Entry<K, V> current = buckets[index];
        Entry<K, V> previous = null;
        while (current != null) {
            if (Objects.equals(current.key, key) && Objects.equals(current.value, value)) {
                if (previous == null) {
                    buckets[index] = current.next;
                } else {
                    previous.next = current.next;
                }
                size--;
                modCount++;
                return true;
            }
            previous = current;
            current = current.next;
        }
        return false;
    }

    /**
     * Возвращает значение, ассоциированное с указанным ключом.
     *
     * @param key ключ для поиска
     * @return значение, ассоциированное с ключом, или {@code null}, если не найдено
     */
    public V get(K key) {
        int index = hash(key, buckets.length);
        Entry<K, V> current = buckets[index];
        while (current != null) {
            if (Objects.equals(current.key, key)) {
                return current.value;
            }
            current = current.next;
        }
        return null;
    }

    /**
     * Обновляет значение, ассоциированное с указанным ключом.
     *
     * @param key   ключ для обновления
     * @param value новое значение
     * @return предыдущее значение, ассоциированное с ключом, или {@code null}, если его не было
     * @throws NoSuchElementException если ключ отсутствует в хеш-таблице
     */
    public V update(K key, V value) {
        int index = hash(key, buckets.length);
        Entry<K, V> current = buckets[index];
        while (current != null) {
            if (Objects.equals(current.key, key)) {
                V oldValue = current.value;
                current.value = value;
                return oldValue;
            }
            current = current.next;
        }
        throw new NoSuchElementException("Ключ не найден: " + key);
    }

    /**
     * Проверяет, содержит ли хеш-таблица указанный ключ.
     *
     * @param key ключ для проверки
     * @return {@code true}, если ключ присутствует, {@code false} в противном случае
     */
    public boolean containsKey(K key) {
        int index = hash(key, buckets.length);
        Entry<K, V> current = buckets[index];
        while (current != null) {
            if (Objects.equals(current.key, key)) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    /**
     * Возвращает количество пар ключ-значение в хеш-таблице.
     *
     * @return количество записей
     */
    public int size() {
        return size;
    }

    /**
     * Проверяет, пуста ли хеш-таблица.
     *
     * @return {@code true}, если хеш-таблица не содержит записей, {@code false} в противном случае
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Удаляет все записи из хеш-таблицы.
     */
    @SuppressWarnings("unchecked")
    public void clear() {
        this.buckets = new Entry[DEFAULT_CAPACITY];
        this.size = 0;
        this.modCount++;
    }

    /**
     * Изменяет размер хеш-таблицы до указанной ёмкости.
     *
     * @param newCapacity новая ёмкость
     */
    @SuppressWarnings("unchecked")
    private void resize(int newCapacity) {
        Entry<K, V>[] newBuckets = new Entry[newCapacity];
        for (Entry<K, V> entry : buckets) {
            Entry<K, V> current = entry;
            while (current != null) {
                int index = hash(current.key, newCapacity);
                newBuckets[index] = new Entry<>(current.key, current.value, newBuckets[index]);
                current = current.next;
            }
        }
        this.buckets = newBuckets;
    }

    /**
     * Возвращает итератор по записям данной хеш-таблицы.
     * Итератор обнаруживает конкурентное изменение и выбрасывает
     * {@link ConcurrentModificationException}, если хеш-таблица
     * изменяется во время итерирования.
     *
     * @return итератор по записям
     */
    @Override
    public Iterator<Entry<K, V>> iterator() {
        return new Iterator<>() {
            private int currentBucket = 0;
            private Entry<K, V> currentEntry = null;
            private Entry<K, V> nextEntry = null;
            private int expectedModCount = modCount;

            {
                advance();
            }

            private void advance() {
                if (currentEntry != null && currentEntry.next != null) {
                    currentEntry = currentEntry.next;
                    nextEntry = currentEntry;
                    return;
                }
                currentEntry = null;
                while (currentBucket < buckets.length) {
                    Entry<K, V> head = buckets[currentBucket++];
                    if (head != null) {
                        currentEntry = head;
                        nextEntry = head;
                        return;
                    }
                }
                nextEntry = null;
            }

            @Override
            public boolean hasNext() {
                if (modCount != expectedModCount) {
                    throw new ConcurrentModificationException();
                }
                return nextEntry != null;
            }

            @Override
            public Entry<K, V> next() {
                if (modCount != expectedModCount) {
                    throw new ConcurrentModificationException();
                }
                if (nextEntry == null) {
                    throw new NoSuchElementException();
                }
                Entry<K, V> result = nextEntry;
                advance();
                return result;
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }
        };
    }

    /**
     * Выполняет указанное действие для каждой записи данной хеш-таблицы.
     *
     * @param action действие для выполнения
     * @throws ConcurrentModificationException если хеш-таблица изменяется во время итерирования
     */
    public void forEach(BiConsumer<? super K, ? super V> action) {
        Objects.requireNonNull(action);
        int expectedModCount = modCount;
        for (Entry<K, V> entry : buckets) {
            Entry<K, V> current = entry;
            while (current != null) {
                if (modCount != expectedModCount) {
                    throw new ConcurrentModificationException();
                }
                action.accept(current.key, current.value);
                current = current.next;
            }
        }
    }

    /**
     * Сравнивает данную хеш-таблицу с другим объектом на равенство.
     * Две хеш-таблицы равны, если они содержат одинаковые пары ключ-значение.
     *
     * @param o объект для сравнения
     * @return {@code true}, если хеш-таблицы равны, {@code false} в противном случае
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof HashTable<?, ?> other)) {
            return false;
        }
        if (this.size != other.size) {
            return false;
        }
        for (Entry<K, V> bucket : buckets) {
            Entry<K, V> current = bucket;
            while (current != null) {
                if (!other.containsKeyObject(current.key)) {
                    return false;
                }
                Object otherValue = other.getObject(current.key);
                if (!Objects.equals(current.value, otherValue)) {
                    return false;
                }
                current = current.next;
            }
        }
        return true;
    }

    /**
     * Проверяет наличие ключа без привязки к параметру типа ключа.
     * Используется при сравнении таблиц с разными параметрами типа.
     *
     * @param key ключ для проверки
     * @return {@code true}, если ключ присутствует, {@code false} в противном случае
     */
    private boolean containsKeyObject(Object key) {
        int index = hashObject(key, buckets.length);
        Entry<K, V> current = buckets[index];
        while (current != null) {
            if (Objects.equals(current.key, key)) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    /**
     * Возвращает значение по ключу без привязки к параметру типа ключа.
     * Используется при сравнении таблиц с разными параметрами типа.
     *
     * @param key ключ для поиска
     * @return значение, ассоциированное с ключом, или {@code null}, если не найдено
     */
    private Object getObject(Object key) {
        int index = hashObject(key, buckets.length);
        Entry<K, V> current = buckets[index];
        while (current != null) {
            if (Objects.equals(current.key, key)) {
                return current.value;
            }
            current = current.next;
        }
        return null;
    }

    /**
     * Вычисляет индекс корзины для указанного ключа без привязки к параметру типа.
     *
     * @param key      ключ для хеширования
     * @param capacity текущая ёмкость хеш-таблицы
     * @return индекс корзины
     */
    private int hashObject(Object key, int capacity) {
        return (key == null ? 0 : key.hashCode() & 0x7fffffff) % capacity;
    }

    /**
     * Возвращает хеш-код данной хеш-таблицы.
     *
     * @return значение хеш-кода
     */
    @Override
    public int hashCode() {
        int result = 0;
        for (Entry<K, V> bucket : buckets) {
            Entry<K, V> current = bucket;
            while (current != null) {
                result += Objects.hashCode(current.key) ^ Objects.hashCode(current.value);
                current = current.next;
            }
        }
        return result;
    }

    /**
     * Возвращает строковое представление данной хеш-таблицы.
     * Строковое представление состоит из пар ключ-значение, заключённых в фигурные скобки.
     *
     * @return строковое представление хеш-таблицы
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        boolean first = true;
        for (Entry<K, V> bucket : buckets) {
            Entry<K, V> current = bucket;
            while (current != null) {
                if (!first) {
                    sb.append(", ");
                }
                sb.append(current.key).append("=").append(current.value);
                first = false;
                current = current.next;
            }
        }
        sb.append("}");
        return sb.toString();
    }
}
