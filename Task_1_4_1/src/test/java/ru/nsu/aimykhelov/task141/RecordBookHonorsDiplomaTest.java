package ru.nsu.aimykhelov.task141;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Тесты прогноза возможности получения диплома с отличием:
 * {@link RecordBook#canGetHonorsDiploma()}.
 */
class RecordBookHonorsDiplomaTest {

    private RecordBook book;

    /**
     * Инициализирует зачётку студента-бюджетника на 1-м семестре.
     */
    @BeforeEach
    void setUp() {
        book = new RecordBook(StudyForm.BUDGET, 1);
    }

    /**
     * Проверяет, что для пустой зачётки диплом с отличием невозможен.
     */
    @Test
    void emptyBook() {
        assertFalse(book.canGetHonorsDiploma());
    }

    /**
     * Проверяет, что при всех оценках «отлично» и квалификационной работе
     * на «отлично» диплом с отличием возможен.
     */
    @Test
    void allExcellent() {
        book.addRecord(new Record("Math",
                AssessmentType.EXAM,
                Grade.EXCELLENT, 1));
        book.addRecord(new Record("Phys",
                AssessmentType.EXAM,
                Grade.EXCELLENT, 2));
        book.addRecord(new Record("Chem",
                AssessmentType.DIFFERENTIATED_CREDIT,
                Grade.EXCELLENT, 3));
        book.setQualificationWorkGrade(Grade.EXCELLENT);
        assertTrue(book.canGetHonorsDiploma());
    }

    /**
     * Проверяет, что ровно 75% оценок «отлично» (3 из 4) достаточно
     * для диплома с отличием.
     */
    @Test
    void exactly75Percent() {
        book.addRecord(new Record("Math",
                AssessmentType.EXAM,
                Grade.EXCELLENT, 1));
        book.addRecord(new Record("Phys",
                AssessmentType.EXAM,
                Grade.EXCELLENT, 2));
        book.addRecord(new Record("Chem",
                AssessmentType.EXAM,
                Grade.EXCELLENT, 3));
        book.addRecord(new Record("Hist",
                AssessmentType.EXAM,
                Grade.GOOD, 4));
        book.setQualificationWorkGrade(Grade.EXCELLENT);
        assertTrue(book.canGetHonorsDiploma());
    }

    /**
     * Проверяет, что при доле оценок «отлично» меньше 75% (2 из 4)
     * диплом с отличием невозможен.
     */
    @Test
    void lessThan75Percent() {
        book.addRecord(new Record("Math",
                AssessmentType.EXAM,
                Grade.EXCELLENT, 1));
        book.addRecord(new Record("Phys",
                AssessmentType.EXAM,
                Grade.EXCELLENT, 2));
        book.addRecord(new Record("Chem",
                AssessmentType.EXAM,
                Grade.GOOD, 3));
        book.addRecord(new Record("Hist",
                AssessmentType.EXAM,
                Grade.GOOD, 4));
        book.setQualificationWorkGrade(Grade.EXCELLENT);
        assertFalse(book.canGetHonorsDiploma());
    }

    /**
     * Проверяет, что наличие оценки «удовлетворительно» по диф. зачёту
     * делает диплом с отличием невозможным.
     */
    @Test
    void hasSatisfactory() {
        book.addRecord(new Record("Math",
                AssessmentType.EXAM,
                Grade.EXCELLENT, 1));
        book.addRecord(new Record("Phys",
                AssessmentType.DIFFERENTIATED_CREDIT,
                Grade.SATISFACTORY, 2));
        book.addRecord(new Record("Chem",
                AssessmentType.EXAM,
                Grade.EXCELLENT, 3));
        book.addRecord(new Record("Hist",
                AssessmentType.EXAM,
                Grade.EXCELLENT, 4));
        book.setQualificationWorkGrade(Grade.EXCELLENT);
        assertFalse(book.canGetHonorsDiploma());
    }

    /**
     * Проверяет, что наличие оценки «неудовлетворительно» делает диплом
     * с отличием невозможным.
     */
    @Test
    void hasFail() {
        book.addRecord(new Record("Math",
                AssessmentType.EXAM,
                Grade.EXCELLENT, 1));
        book.addRecord(new Record("Phys",
                AssessmentType.EXAM,
                Grade.FAIL, 2));
        book.setQualificationWorkGrade(Grade.EXCELLENT);
        assertFalse(book.canGetHonorsDiploma());
    }

    /**
     * Проверяет, что если квалификационная работа ещё не оценена,
     * диплом с отличием невозможен.
     */
    @Test
    void qualificationNotSet() {
        book.addRecord(new Record("Math",
                AssessmentType.EXAM,
                Grade.EXCELLENT, 1));
        book.addRecord(new Record("Phys",
                AssessmentType.EXAM,
                Grade.EXCELLENT, 2));
        assertFalse(book.canGetHonorsDiploma());
    }

    /**
     * Проверяет, что квалификационная работа на «хорошо» делает диплом
     * с отличием невозможным.
     */
    @Test
    void qualificationGood() {
        book.addRecord(new Record("Math",
                AssessmentType.EXAM,
                Grade.EXCELLENT, 1));
        book.addRecord(new Record("Phys",
                AssessmentType.EXAM,
                Grade.EXCELLENT, 2));
        book.setQualificationWorkGrade(Grade.GOOD);
        assertFalse(book.canGetHonorsDiploma());
    }

    /**
     * Проверяет прогноз до завершения обучения: если на текущий момент
     * все имеющиеся оценки «отлично» и квалификационная работа на «отлично»,
     * диплом с отличием возможен.
     */
    @Test
    void forecastBeforeCompletion() {
        book.addRecord(new Record("Math",
                AssessmentType.EXAM,
                Grade.EXCELLENT, 1));
        book.addRecord(new Record("Phys",
                AssessmentType.EXAM,
                Grade.EXCELLENT, 2));
        book.setQualificationWorkGrade(Grade.EXCELLENT);
        assertTrue(book.canGetHonorsDiploma());
    }
}