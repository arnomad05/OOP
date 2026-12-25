package ru.nsu.aimykhelov.task141;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Тесты перевода с платной формы обучения на бюджетную:
 * {@link RecordBook#canTransferToBudget()} и {@link RecordBook#transferToBudget()}.
 */
class RecordBookBudgetTransferTest {

    private RecordBook book;

    /**
     * Инициализирует зачётку студента-платника на 3-м семестре.
     */
    @BeforeEach
    void setUpPaidStudent() {
        book = new RecordBook(StudyForm.PAID, 3);
    }

    /**
     * Проверяет, что студент, уже обучающийся на бюджете, не может
     * выполнить перевод, и форма обучения не меняется.
     */
    @Test
    void alreadyBudget() {
        RecordBook budgetBook = new RecordBook(StudyForm.BUDGET, 3);
        assertFalse(budgetBook.canTransferToBudget());
        assertFalse(budgetBook.transferToBudget());
        assertEquals(StudyForm.BUDGET, budgetBook.getStudyForm());
    }

    /**
     * Проверяет, что при отсутствии записей перевод возможен.
     */
    @Test
    void noRecords() {
        assertTrue(book.canTransferToBudget());
    }

    /**
     * Проверяет, что экзамены только на «хорошо» и «отлично» за последние
     * две сессии позволяют перевод, даже если ранее была тройка.
     */
    @Test
    void goodExamsLastTwoSessions() {
        book.addRecord(new Record("Math",
                AssessmentType.EXAM,
                Grade.SATISFACTORY, 1));
        book.addRecord(new Record("Phys",
                AssessmentType.EXAM,
                Grade.GOOD, 2));
        book.addRecord(new Record("Chem",
                AssessmentType.EXAM,
                Grade.EXCELLENT, 3));
        assertTrue(book.canTransferToBudget());
    }

    /**
     * Проверяет, что экзамен на «удовлетворительно» в последней сессии
     * делает перевод невозможным.
     */
    @Test
    void satisfactoryExamInLatest() {
        book.addRecord(new Record("Math",
                AssessmentType.EXAM,
                Grade.GOOD, 1));
        book.addRecord(new Record("Phys",
                AssessmentType.EXAM,
                Grade.SATISFACTORY, 3));
        assertFalse(book.canTransferToBudget());
    }

    /**
     * Проверяет, что экзамен на «удовлетворительно» в предпоследней сессии
     * делает перевод невозможным.
     */
    @Test
    void satisfactoryExamInSecondLatest() {
        book.addRecord(new Record("Math",
                AssessmentType.EXAM,
                Grade.SATISFACTORY, 2));
        book.addRecord(new Record("Phys",
                AssessmentType.EXAM,
                Grade.GOOD, 3));
        assertFalse(book.canTransferToBudget());
    }

    /**
     * Проверяет, что экзамен на «удовлетворительно» в более старой сессии
     * не мешает переводу.
     */
    @Test
    void satisfactoryExamInOldSession() {
        book.addRecord(new Record("Math",
                AssessmentType.EXAM,
                Grade.SATISFACTORY, 1));
        book.addRecord(new Record("Phys",
                AssessmentType.EXAM,
                Grade.GOOD, 2));
        book.addRecord(new Record("Chem",
                AssessmentType.EXAM,
                Grade.GOOD, 3));
        assertTrue(book.canTransferToBudget());
    }

    /**
     * Проверяет, что дифференцированный зачёт на «удовлетворительно»
     * в последней сессии допустим и не мешает переводу.
     */
    @Test
    void satisfactoryCreditAllowed() {
        book.addRecord(new Record("Math",
                AssessmentType.DIFFERENTIATED_CREDIT,
                Grade.SATISFACTORY, 3));
        assertTrue(book.canTransferToBudget());
    }

    /**
     * Проверяет, что сочетание диф. зачёта на «удовлетворительно» и экзамена
     * на «хорошо» в последней сессии позволяет перевод.
     */
    @Test
    void satisfactoryCreditAndGoodExam() {
        book.addRecord(new Record("Math",
                AssessmentType.DIFFERENTIATED_CREDIT,
                Grade.SATISFACTORY, 3));
        book.addRecord(new Record("Phys",
                AssessmentType.EXAM,
                Grade.GOOD, 3));
        assertTrue(book.canTransferToBudget());
    }

    /**
     * Проверяет, что сочетание экзамена на «удовлетворительно» и диф. зачёта
     * на «хорошо» в последней сессии делает перевод невозможным.
     */
    @Test
    void satisfactoryExamAndGoodCredit() {
        book.addRecord(new Record("Math",
                AssessmentType.EXAM, Grade.SATISFACTORY,
                3));
        book.addRecord(new Record("Phys",
                AssessmentType.DIFFERENTIATED_CREDIT,
                Grade.GOOD, 3));
        assertFalse(book.canTransferToBudget());
    }

    /**
     * Проверяет, что {@link RecordBook#transferToBudget()} меняет форму
     * обучения на бюджетную при выполнении условий.
     */
    @Test
    void transferSuccess() {
        book.addRecord(new Record("Math",
                AssessmentType.EXAM,
                Grade.GOOD, 3));
        assertTrue(book.transferToBudget());
        assertEquals(StudyForm.BUDGET, book.getStudyForm());
    }

    /**
     * Проверяет, что {@link RecordBook#transferToBudget()} не меняет форму
     * обучения при невыполнении условий.
     */
    @Test
    void transferFailure() {
        book.addRecord(new Record("Math",
                AssessmentType.EXAM,
                Grade.SATISFACTORY, 3));
        assertFalse(book.transferToBudget());
        assertEquals(StudyForm.PAID, book.getStudyForm());
    }
}