package ru.nsu.aimykhelov.task141;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * Тесты для {@link Record}.
 */
class RecordTest {

    /**
     * Проверяет, что создание записи с {@code null} в названии дисциплины
     * бросает {@link NullPointerException}.
     */
    @Test
    void nullDisciplineThrows() {
        assertThrows(NullPointerException.class,
                () -> new Record(null, AssessmentType.EXAM, Grade.GOOD, 1));
    }

    /**
     * Проверяет, что создание записи с {@code null} в виде аттестации
     * бросает {@link NullPointerException}.
     */
    @Test
    void nullAssessmentTypeThrows() {
        assertThrows(NullPointerException.class,
                () -> new Record("Math", null, Grade.GOOD, 1));
    }

    /**
     * Проверяет, что создание записи с {@code null} в оценке
     * бросает {@link NullPointerException}.
     */
    @Test
    void nullGradeThrows() {
        assertThrows(NullPointerException.class,
                () -> new Record("Math", AssessmentType.EXAM, null, 1));
    }

    /**
     * Проверяет, что создание записи с номером семестра меньше 1
     * бросает {@link IllegalArgumentException}.
     */
    @Test
    void invalidSemesterThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> new Record("Math", AssessmentType.EXAM, Grade.GOOD, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new Record("Math", AssessmentType.EXAM, Grade.GOOD, -1));
    }

    /**
     * Проверяет, что геттеры возвращают значения, переданные в конструктор.
     */
    @Test
    void gettersReturnConstructorValues() {
        Record r = new Record("Math", AssessmentType.EXAM, Grade.EXCELLENT, 3);
        assertEquals("Math", r.getDiscipline());
        assertEquals(AssessmentType.EXAM, r.getAssessmentType());
        assertEquals(Grade.EXCELLENT, r.getGrade());
        assertEquals(3, r.getSemester());
    }
}