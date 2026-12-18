package ru.nsu.aimykhelov.task141;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Тесты расчёта текущего среднего балла {@link RecordBook#calculateAverageGrade()}.
 */
class RecordBookAverageGradeTest {

    private RecordBook book;

    /**
     * Инициализирует зачётку студента-бюджетника на 1-м семестре.
     */
    @BeforeEach
    void setUp() {
        book = new RecordBook(StudyForm.BUDGET, 1);
    }

    /**
     * Проверяет, что для пустой зачётки средний балл равен {@code 0.0}.
     */
    @Test
    void emptyBook() {
        assertEquals(0.0, book.calculateAverageGrade(), 1e-9);
    }

    /**
     * Проверяет, что при одной оценке средний балл равен её числовому значению.
     */
    @Test
    void singleGrade() {
        book.addRecord(new Record("Math",
                AssessmentType.EXAM,
                Grade.GOOD, 1));
        assertEquals(4.0, book.calculateAverageGrade(), 1e-9);
    }

    /**
     * Проверяет расчёт среднего по нескольким оценкам: (5 + 4 + 3) / 3 = 4.0.
     */
    @Test
    void severalGrades() {
        book.addRecord(new Record("Math",
                AssessmentType.EXAM,
                Grade.EXCELLENT, 1));
        book.addRecord(new Record("Phys",
                AssessmentType.EXAM,
                Grade.GOOD, 1));
        book.addRecord(new Record("Hist",
                AssessmentType.DIFFERENTIATED_CREDIT,
                Grade.SATISFACTORY, 1));
        assertEquals(4.0, book.calculateAverageGrade(), 1e-9);
    }

    /**
     * Проверяет расчёт среднего при наличии неудовлетворительной оценки:
     * (5 + 2) / 2 = 3.5.
     */
    @Test
    void withFail() {
        book.addRecord(new Record("Math",
                AssessmentType.EXAM,
                Grade.EXCELLENT, 1));
        book.addRecord(new Record("Phys",
                AssessmentType.EXAM,
                Grade.FAIL, 1));
        assertEquals(3.5, book.calculateAverageGrade(), 1e-9);
    }
}