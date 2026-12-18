package ru.nsu.aimykhelov.task141;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Электронная зачётная книжка студента ФИТ.
 *
 * <p>Хранит информацию об успеваемости и предоставляет функции вычисления:
 * <ol>
 *   <li>Текущего среднего балла за всё время обучения;</li>
 *   <li>Возможности перевода с платной формы обучения на бюджетную;</li>
 *   <li>Возможности получения диплома с отличием;</li>
 *   <li>Возможности получения повышенной стипендии в текущем семестре.</li>
 * </ol>
 *
 * <p>Прогнозные методы ({@link #canGetHonorsDiploma()},
 * {@link #canTransferToBudget()}, {@link #canGetIncreasedScholarship()})
 * учитывают текущее состояние зачётной книжки и могут вызываться
 * до завершения учебного плана.
 */
public class RecordBook {

    /** Список всех аттестаций студента. */
    private final List<Record> records = new ArrayList<>();

    /** Текущая форма обучения. */
    private StudyForm studyForm;

    /** Номер текущего семестра. */
    private int currentSemester;

    /** Оценка за квалификационную работу (может быть ещё не выставлена). */
    private Grade qualificationWorkGrade;

    /**
     * Создаёт зачётную книжку студента.
     *
     * @param studyForm       начальная форма обучения
     * @param currentSemester номер текущего семестра (>= 1)
     * @throws NullPointerException     если {@code studyForm} равен {@code null}
     * @throws IllegalArgumentException если номер семестра меньше 1
     */
    public RecordBook(StudyForm studyForm, int currentSemester) {
        this.studyForm = Objects.requireNonNull(studyForm, "studyForm must not be null");
        if (currentSemester < 1) {
            throw new IllegalArgumentException("currentSemester must be >= 1");
        }
        this.currentSemester = currentSemester;
    }

    /**
     * Добавляет запись об аттестации.
     *
     * @param record запись об аттестации
     * @throws NullPointerException если {@code record} равен {@code null}
     */
    public void addRecord(Record record) {
        records.add(Objects.requireNonNull(record, "record must not be null"));
    }

    /**
     * Возвращает текущую форму обучения.
     *
     * @return форма обучения
     */
    public StudyForm getStudyForm() {
        return studyForm;
    }

    /**
     * Возвращает номер текущего семестра.
     *
     * @return номер текущего семестра
     */
    public int getCurrentSemester() {
        return currentSemester;
    }

    /**
     * Устанавливает текущий семестр.
     *
     * @param currentSemester номер семестра (>= 1)
     * @throws IllegalArgumentException если номер семестра меньше 1
     */
    public void setCurrentSemester(int currentSemester) {
        if (currentSemester < 1) {
            throw new IllegalArgumentException("currentSemester must be >= 1");
        }
        this.currentSemester = currentSemester;
    }

    /**
     * Устанавливает оценку за квалификационную работу.
     *
     * @param grade оценка (или {@code null}, если ещё не выставлена)
     */
    public void setQualificationWorkGrade(Grade grade) {
        this.qualificationWorkGrade = grade;
    }

    /**
     * Вычисляет текущий средний балл за всё время обучения.
     *
     * <p>Среднее арифметическое числовых значений всех выставленных оценок.
     * Если записей нет, возвращается {@code 0.0}.
     *
     * @return текущий средний балл
     */
    public double calculateAverageGrade() {
        if (records.isEmpty()) {
            return 0.0;
        }
        int sum = 0;
        for (Record record : records) {
            sum += record.getGrade().getValue();
        }
        return (double) sum / records.size();
    }

    /**
     * Проверяет возможность перевода с платной формы обучения на бюджетную.
     *
     * <p>Перевод возможен, если студент на платной форме и за последние две
     * экзаменационные сессии нет оценок «удовлетворительно» по экзаменам.
     * По дифференцированным зачётам «удовлетворительно» допустима.
     *
     * @return {@code true}, если перевод возможен
     */
    public boolean canTransferToBudget() {
        if (studyForm != StudyForm.PAID) {
            return false;
        }
        int latest = 0;
        int secondLatest = 0;
        for (Record record : records) {
            int s = record.getSemester();
            if (s > latest) {
                secondLatest = latest;
                latest = s;
            } else if (s > secondLatest && s != latest) {
                secondLatest = s;
            }
        }
        for (Record record : records) {
            int s = record.getSemester();
            boolean inLastTwo = (s == latest) || (s == secondLatest);
            if (inLastTwo
                    && record.getAssessmentType() == AssessmentType.EXAM
                    && record.getGrade() == Grade.SATISFACTORY) {
                return false;
            }
        }
        return true;
    }

    /**
     * Переводит студента с платной формы на бюджетную, если это возможно.
     *
     * @return {@code true}, если перевод выполнен
     * @see #canTransferToBudget()
     */
    public boolean transferToBudget() {
        if (canTransferToBudget()) {
            studyForm = StudyForm.BUDGET;
            return true;
        }
        return false;
    }

    /**
     * Прогнозирует возможность получения диплома с отличием.
     *
     * <p>Условия: не менее 75% оценок — «отлично»; отсутствие итоговых
     * «удовлетворительно» и «неудовлетворительно»; квалификационная работа
     * на «отлично».
     *
     * @return {@code true}, если при текущем состоянии студент может
     *         претендовать на диплом с отличием
     */
    public boolean canGetHonorsDiploma() {
        if (records.isEmpty()) {
            return false;
        }
        int excellentCount = 0;
        for (Record record : records) {
            Grade g = record.getGrade();
            if (g == Grade.SATISFACTORY || g == Grade.FAIL) {
                return false;
            }
            if (g == Grade.EXCELLENT) {
                excellentCount++;
            }
        }
        double excellentShare = (double) excellentCount / records.size();
        if (excellentShare < 0.75) {
            return false;
        }
        return qualificationWorkGrade == Grade.EXCELLENT;
    }

    /**
     * Определяет возможность получения повышенной стипендии в текущем семестре.
     *
     * <p>Стипендия назначается, если за предыдущий семестр есть оценки
     * и все они — «отлично» или «хорошо».
     *
     * @return {@code true}, если студент может получать повышенную стипендию
     */
    public boolean canGetIncreasedScholarship() {
        int previousSemester = currentSemester - 1;
        if (previousSemester < 1) {
            return false;
        }
        boolean hasRecords = false;
        for (Record record : records) {
            if (record.getSemester() == previousSemester) {
                hasRecords = true;
                Grade g = record.getGrade();
                if (g == Grade.SATISFACTORY || g == Grade.FAIL) {
                    return false;
                }
            }
        }
        return hasRecords;
    }

    /**
     * Возвращает неизменяемую копию списка записей.
     *
     * @return список записей
     */
    public List<Record> getRecords() {
        return List.copyOf(records);
    }
}
