package ru.nsu.aimykhelov.task141;

import java.util.Objects;

/**
 * Запись об одной аттестации по дисциплине.
 *
 * <p>Класс неизменяемый: после создания запись не может быть изменена.
 */
public final class Record {

    private final String discipline;
    private final AssessmentType assessmentType;
    private final Grade grade;
    private final int semester;

    /**
     * Создаёт запись об аттестации по дисциплине.
     *
     * @param discipline     название дисциплины
     * @param assessmentType вид аттестации (экзамен или диф. зачёт)
     * @param grade          итоговая оценка
     * @param semester       номер семестра, в котором получена оценка
     * @throws NullPointerException     если любой из ссылочных аргументов равен {@code null}
     * @throws IllegalArgumentException если номер семестра меньше 1
     */
    public Record(String discipline, AssessmentType assessmentType, Grade grade, int semester) {
        this.discipline = Objects.requireNonNull(discipline,
                "discipline must not be null");
        this.assessmentType = Objects.requireNonNull(assessmentType,
                "assessmentType must not be null");
        this.grade = Objects.requireNonNull(grade,
                "grade must not be null");
        if (semester < 1) {
            throw new IllegalArgumentException("semester must be >= 1");
        }
        this.semester = semester;
    }

    /**
     * Возвращает название дисциплины.
     *
     * @return название дисциплины
     */
    public String getDiscipline() {
        return discipline;
    }

    /**
     * Возвращает вид аттестации.
     *
     * @return вид аттестации
     */
    public AssessmentType getAssessmentType() {
        return assessmentType;
    }

    /**
     * Возвращает итоговую оценку.
     *
     * @return итоговая оценка
     */
    public Grade getGrade() {
        return grade;
    }

    /**
     * Возвращает номер семестра.
     *
     * @return номер семестра
     */
    public int getSemester() {
        return semester;
    }
}
