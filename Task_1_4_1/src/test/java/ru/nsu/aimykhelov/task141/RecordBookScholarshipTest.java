package ru.nsu.aimykhelov.task141;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Тесты определения возможности получения повышенной стипендии
 * в текущем семестре: {@link RecordBook#canGetIncreasedScholarship()}.
 */
class RecordBookScholarshipTest {

    private RecordBook book;

    /**
     * Инициализирует зачётку студента-бюджетника на 3-м семестре.
     */
    @BeforeEach
    void setUp() {
        book = new RecordBook(StudyForm.BUDGET, 3);
    }

    /**
     * Проверяет, что на первом семестре повышенная стипендия невозможна,
     * так как предыдущего семестра ещё нет.
     */
    @Test
    void firstSemester() {
        book = new RecordBook(StudyForm.BUDGET, 1);
        book.addRecord(new Record("Math",
                AssessmentType.EXAM,
                Grade.EXCELLENT, 1));
        assertFalse(book.canGetIncreasedScholarship());
    }

    /**
     * Проверяет, что при отсутствии записей за предыдущий семестр
     * повышенная стипендия невозможна.
     */
    @Test
    void noRecordsPreviousSemester() {
        book.addRecord(new Record("Math",
                AssessmentType.EXAM,
                Grade.EXCELLENT, 1));
        assertFalse(book.canGetIncreasedScholarship());
    }

    /**
     * Проверяет, что если все оценки за предыдущий семестр — «отлично»
     * и «хорошо», повышенная стипендия возможна.
     */
    @Test
    void allGoodAndExcellent() {
        book.addRecord(new Record("Math",
                AssessmentType.EXAM,
                Grade.EXCELLENT, 2));
        book.addRecord(new Record("Phys",
                AssessmentType.EXAM,
                Grade.GOOD, 2));
        book.addRecord(new Record("Chem",
                AssessmentType.DIFFERENTIATED_CREDIT,
                Grade.EXCELLENT, 2));
        assertTrue(book.canGetIncreasedScholarship());
    }

    /**
     * Проверяет, что оценка «удовлетворительно» за предыдущий семестр
     * делает повышенную стипендию невозможной.
     */
    @Test
    void hasSatisfactoryPreviousSemester() {
        book.addRecord(new Record("Math",
                AssessmentType.EXAM,
                Grade.EXCELLENT, 2));
        book.addRecord(new Record("Phys",
                AssessmentType.EXAM,
                Grade.SATISFACTORY, 2));
        assertFalse(book.canGetIncreasedScholarship());
    }

    /**
     * Проверяет, что оценка «неудовлетворительно» за предыдущий семестр
     * делает повышенную стипендию невозможной.
     */
    @Test
    void hasFailPreviousSemester() {
        book.addRecord(new Record("Math",
                AssessmentType.EXAM,
                Grade.FAIL, 2));
        assertFalse(book.canGetIncreasedScholarship());
    }

    /**
     * Проверяет, что оценка «удовлетворительно» в более старом семестре
     * не влияет на возможность получения повышенной стипендии.
     */
    @Test
    void satisfactoryInOlderSemester() {
        book.addRecord(new Record("Math",
                AssessmentType.EXAM,
                Grade.SATISFACTORY, 1));
        book.addRecord(new Record("Phys",
                AssessmentType.EXAM,
                Grade.EXCELLENT, 2));
        book.addRecord(new Record("Chem",
                AssessmentType.EXAM,
                Grade.GOOD, 2));
        assertTrue(book.canGetIncreasedScholarship());
    }

    /**
     * Проверяет, что оценки в текущем семестре не учитываются при
     * определении возможности получения повышенной стипендии.
     */
    @Test
    void currentSemesterGradesIgnored() {
        book.addRecord(new Record("Math",
                AssessmentType.EXAM,
                Grade.EXCELLENT, 2));
        book.addRecord(new Record("Phys",
                AssessmentType.EXAM,
                Grade.SATISFACTORY, 3));
        assertTrue(book.canGetIncreasedScholarship());
    }
}