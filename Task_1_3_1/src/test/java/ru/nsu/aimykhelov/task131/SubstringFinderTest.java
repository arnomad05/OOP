package ru.nsu.aimykhelov.task131;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Тесты для {@link SubstringFinder}.
 */
class SubstringFinderTest {

    @TempDir
    Path tempDir;

    /**
     * Создаёт временный файл с заданным содержимым в кодировке UTF-8
     * и возвращает его имя.
     *
     * @param content содержимое файла
     * @return имя созданного файла
     * @throws IOException если не удалось записать файл
     */
    private String createFile(String content) throws IOException {
        Path file = tempDir.resolve("input.txt");
        Files.writeString(file, content, StandardCharsets.UTF_8);
        return file.toString();
    }

    /**
     * Проверяет пример из условия задачи.
     *
     * @throws IOException если возникла ошибка ввода-вывода
     */
    @Test
    void findsExampleFromTask() throws IOException {
        String fileName = createFile("абракадабра");
        List<Integer> result = SubstringFinder.find(fileName, "бра");
        assertEquals(List.of(1, 8), result);
    }

    /**
     * Проверяет, что при отсутствии вхождений возвращается пустой список.
     *
     * @throws IOException если возникла ошибка ввода-вывода
     */
    @Test
    void returnsEmptyListWhenNoMatches() throws IOException {
        String fileName = createFile("абракадабра");
        List<Integer> result = SubstringFinder.find(fileName, "xyz");
        assertTrue(result.isEmpty());
    }

    /**
     * Проверяет поиск подстроки, совпадающей с содержимым файла целиком.
     *
     * @throws IOException если возникла ошибка ввода-вывода
     */
    @Test
    void findsWholeFileAsSubstring() throws IOException {
        String fileName = createFile("hello");
        List<Integer> result = SubstringFinder.find(fileName, "hello");
        assertEquals(List.of(0), result);
    }

    /**
     * Проверяет поиск однократного символа.
     *
     * @throws IOException если возникла ошибка ввода-вывода
     */
    @Test
    void findsSingleCharacter() throws IOException {
        String fileName = createFile("banana");
        List<Integer> result = SubstringFinder.find(fileName, "a");
        assertEquals(List.of(1, 3, 5), result);
    }

    /**
     * Проверяет перекрывающиеся вхождения.
     *
     * @throws IOException если возникла ошибка ввода-вывода
     */
    @Test
    void findsOverlappingOccurrences() throws IOException {
        String fileName = createFile("aaaaa");
        List<Integer> result = SubstringFinder.find(fileName, "aa");
        assertEquals(List.of(0, 1, 2, 3), result);
    }

    /**
     * Проверяет поиск в пустом файле.
     *
     * @throws IOException если возникла ошибка ввода-вывода
     */
    @Test
    void returnsEmptyListForEmptyFile() throws IOException {
        String fileName = createFile("");
        List<Integer> result = SubstringFinder.find(fileName, "a");
        assertTrue(result.isEmpty());
    }

    /**
     * Проверяет поиск подстроки, длина которой больше длины файла.
     *
     * @throws IOException если возникла ошибка ввода-вывода
     */
    @Test
    void returnsEmptyListWhenSubstringLongerThanFile() throws IOException {
        String fileName = createFile("ab");
        List<Integer> result = SubstringFinder.find(fileName, "abcdef");
        assertTrue(result.isEmpty());
    }

    /**
     * Проверяет работу с символами разных алфавитов в кодировке UTF-8.
     *
     * @throws IOException если возникла ошибка ввода-вывода
     */
    @Test
    void handlesMultipleAlphabets() throws IOException {
        String fileName = createFile("привет мир hello мир");
        List<Integer> result = SubstringFinder.find(fileName, "мир");
        assertEquals(List.of(7, 17), result);
    }

    /**
     * Проверяет поиск подстроки, содержащей эмодзи (символы вне BMP).
     *
     * @throws IOException если возникла ошибка ввода-вывода
     */
    @Test
    void handlesEmoji() throws IOException {
        String fileName = createFile("a😀b😀c");
        List<Integer> result = SubstringFinder.find(fileName, "😀");
        assertEquals(List.of(1, 3), result);
    }

    /**
     * Проверяет, что {@code null} в качестве подстроки приводит к исключению.
     *
     * @throws IOException если возникла ошибка ввода-вывода
     */
    @Test
    void throwsOnNullSubstring() throws IOException {
        String fileName = createFile("abc");
        assertThrows(IllegalArgumentException.class,
                () -> SubstringFinder.find(fileName, null));
    }

    /**
     * Проверяет, что пустая подстрока приводит к исключению.
     *
     * @throws IOException если возникла ошибка ввода-вывода
     */
    @Test
    void throwsOnEmptySubstring() throws IOException {
        String fileName = createFile("abc");
        assertThrows(IllegalArgumentException.class,
                () -> SubstringFinder.find(fileName, ""));
    }

    /**
     * Проверяет, что несуществующий файл приводит к {@link IOException}.
     */
    @Test
    void throwsOnMissingFile() {
        String missing = tempDir.resolve("missing.txt").toString();
        assertThrows(IOException.class,
                () -> SubstringFinder.find(missing, "a"));
    }

    /**
     * Проверяет поиск на большом файле, генерируемом потоково.
     * Размер можно увеличить через {@code -Dlarge.file.size=<байты>}.
     *
     * @throws IOException если возникла ошибка ввода-вывода
     */
    @Test
    void findsInLargeGeneratedFile() throws IOException {
        long targetSize = Long.getLong("large.file.size", 100L * 1024 * 1024);
        int repetitions = (int) (targetSize / 4);
        Path file = tempDir.resolve("large.txt");

        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            for (int i = 0; i < repetitions; i++) {
                writer.write("abca");
            }
        }

        List<Integer> result = SubstringFinder.find(file.toString(), "bca");

        assertEquals(repetitions, result.size());
        assertEquals(1, result.get(0));
        assertEquals(1 + 4 * (repetitions - 1), result.get(result.size() - 1));
    }
}