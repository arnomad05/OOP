package ru.nsu.aimykhelov.task131;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Класс для поиска всех вхождений подстроки в файле.
 *
 * <p>Поиск выполняется потоково, без загрузки всего файла в память,
 * что позволяет обрабатывать файлы, размер которых значительно превышает
 * объём оперативной памяти. Размер искомой подстроки при этом может быть
 * существенно меньше размера файла.
 *
 * <p>Поддерживается кодировка UTF-8 и любые алфавиты, включая символы
 * вне базовой многоязычной плоскости (например, эмодзи).
 */
public class SubstringFinder {

    /**
     * Находит индексы начала всех вхождений подстроки {@code substring}
     * в файле {@code fileName}.
     *
     * <p>Индексы возвращаются в порядке возрастания и соответствуют позициям
     * кодовых точек Unicode в файле, начиная с нуля. Суррогатные пары UTF-16
     * учитываются как одна кодовая точка, поэтому для символов вне BMP
     * индексы совпадают с позициями в строке Java.
     *
     * <p>Файл читается потоково через буфер фиксированного размера, поэтому
     * объём используемой памяти не зависит от размера файла и определяется
     * только длиной искомой подстроки.
     *
     * @param fileName  имя файла для поиска
     * @param substring искомая подстрока; не должна быть {@code null} или пустой
     * @return список индексов начала всех вхождений подстроки в файле;
     *         пустой список, если вхождений нет
     * @throws IOException              если при чтении файла возникла ошибка
     * @throws IllegalArgumentException если {@code substring} равна {@code null} или пуста
     */
    public static List<Integer> find(String fileName, String substring) throws IOException {
        if (substring == null || substring.isEmpty()) {
            throw new IllegalArgumentException("Substring must not be null or empty");
        }

        int[] pattern = substring.codePoints().toArray();
        int m = pattern.length;
        int[] prefix = buildPrefixFunction(pattern);

        List<Integer> result = new ArrayList<>();

        try (Reader reader = new InputStreamReader(
                new BufferedInputStream(new FileInputStream(fileName)),
                StandardCharsets.UTF_8)) {

            long cpIndex = 0;
            int state = 0;

            int ch;
            while ((ch = reader.read()) != -1) {
                char c = (char) ch;
                int cp;
                if (Character.isHighSurrogate(c)) {
                    int low = reader.read();
                    if (low == -1) {
                        cp = c;
                    } else {
                        cp = Character.toCodePoint(c, (char) low);
                    }
                } else {
                    cp = c;
                }

                while (state > 0 && cp != pattern[state]) {
                    state = prefix[state - 1];
                }
                if (cp == pattern[state]) {
                    state++;
                }
                if (state == m) {
                    result.add((int) (cpIndex - m + 1));
                    state = prefix[m - 1];
                }

                cpIndex++;
            }
        }

        return result;
    }

    /**
     * Строит префикс-функцию для алгоритма Кнута — Морриса — Пратта.
     *
     * @param pattern искомая подстрока
     * @return массив значений префикс-функции
     */
    private static int[] buildPrefixFunction(int[] pattern) {
        int m = pattern.length;
        int[] prefix = new int[m];
        int k = 0;
        for (int i = 1; i < m; i++) {
            while (k > 0 && pattern[i] != pattern[k]) {
                k = prefix[k - 1];
            }
            if (pattern[i] == pattern[k]) {
                k++;
            }
            prefix[i] = k;
        }
        return prefix;
    }
}
