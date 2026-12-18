package ru.nsu.aimykhelov.task141;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Тесты базовых операций {@link RecordBook}: конструктор, сеттеры,
 * добавление записей и доступ к списку записей.
 */
class RecordBookBasicTest {

    /**
     * Проверяет, что создание зачётки с {@code null} формой обучения
     * бросает {@link NullPointerException}.
     */
    @Test
    void constructorNullStudyForm() {
        assertThrows(NullPointerException.class,
                () -> new RecordBook(null, 1));
    }

    /**
     * Проверяет, что создание зачётки с номером семестра меньше 1
     * бросает {@link IllegalArgumentException}.
     */
    @Test
    void constructorInvalidSemester() {
        assertThrows(IllegalArgumentException.class,
                () -> new RecordBook(StudyForm.BUDGET, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new RecordBook(StudyForm.BUDGET, -3));
    }

    /**
     * Проверяет, что добавление {@code null}-записи бросает
     * {@link NullPointerException}.
     */
    @Test
    void addNullRecord() {
        RecordBook book = new RecordBook(StudyForm.BUDGET, 1);
        assertThrows(NullPointerException.class, () -> book.addRecord(null));
    }

    /**
     * Проверяет, что установка номера семестра меньше 1 бросает
     * {@link IllegalArgumentException}.
     */
    @Test
    void setInvalidSemester() {
        RecordBook book = new RecordBook(StudyForm.BUDGET, 1);
        assertThrows(IllegalArgumentException.class,
                () -> book.setCurrentSemester(0));
    }

    /**
     * Проверяет, что {@link RecordBook#getRecords()} возвращает неизменяемую
     * копию списка записей.
     */
    @Test
    void getRecordsIsUnmodifiable() {
        RecordBook book = new RecordBook(StudyForm.BUDGET, 1);
        book.addRecord(new Record("Math",
                AssessmentType.EXAM,
                Grade.EXCELLENT, 1));
        List<Record> copy = book.getRecords();
        assertEquals(1, copy.size());
        assertThrows(UnsupportedOperationException.class,
                () -> copy.add(new Record("Phys",
                        AssessmentType.EXAM,
                        Grade.GOOD, 1)));
    }
}