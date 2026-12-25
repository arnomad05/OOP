package ru.nsu.aimykhelov.task141;

/**
 * Итоговая оценка по дисциплине.
 */
public enum Grade {
    /** Отлично (5). */
    EXCELLENT(5),
    /** Хорошо (4). */
    GOOD(4),
    /** Удовлетворительно (3). */
    SATISFACTORY(3),
    /** Неудовлетворительно (2). */
    FAIL(2);

    private final int value;

    Grade(int value) {
        this.value = value;
    }

    /**
     * Возвращает числовое значение оценки.
     *
     * @return числовое значение оценки (2–5)
     */
    public int getValue() {
        return value;
    }
}
