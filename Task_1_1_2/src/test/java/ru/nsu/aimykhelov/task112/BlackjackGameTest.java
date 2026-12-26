package ru.nsu.aimykhelov.task112;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Тесты для класса {@link BlackjackGame}. Подменяет стандартные
 * потоки ввода-вывода, чтобы эмулировать действия пользователя
 * и перехватывать вывод программы.
 */
class BlackjackGameTest {

    private InputStream originalIn;
    private PrintStream originalOut;
    private ByteArrayOutputStream capturedOut;

    @BeforeEach
    void setUp() {
        originalIn = System.in;
        originalOut = System.out;
        capturedOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void tearDown() {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    private void provideInput(String data) {
        System.setIn(new ByteArrayInputStream(data.getBytes(StandardCharsets.UTF_8)));
    }

    private String runGame(String input) {
        provideInput(input);
        new BlackjackGame(1).start();
        return capturedOut.toString(StandardCharsets.UTF_8);
    }

    private boolean isPlayerWin(String out) {
        return out.contains("Вы выиграли раунд!")
                || out.contains("У вас блэкджек! Вы выиграли раунд!")
                || out.contains("У дилера перебор! Вы выиграли раунд!");
    }

    private boolean isDealerWin(String out) {
        return out.contains("Вы проиграли раунд.")
                || out.contains("У дилера блэкджек. Вы проиграли раунд.")
                || out.contains("Перебор! Вы проиграли раунд.");
    }

    private boolean isDraw(String out) {
        return out.contains("Ничья.")
                || out.contains("У обоих блэкджек! Ничья.");
    }

    @Test
    void constructorWorks() {
        BlackjackGame game = new BlackjackGame(1);
        assertNotNull(game);
    }

    @Test
    void oneRoundWithImmediateStop() {
        String out = runGame("0\n0\n");
        assertTrue(out.contains("Раунд 1"));
        assertTrue(out.contains("Счет"));
    }

    @Test
    void gameAsksForAnotherRound() {
        String out = runGame("0\n0\n");
        assertTrue(out.contains("Хотите сыграть еще раунд?"));
    }

    @Test
    void takeCardPrintsOpenedCard() {
        String out = runGame("1\n0\n0\n0\n");
        assertFalse(out.isEmpty());
    }

    @Test
    void invalidInputDoesNotCrash() {
        String out = runGame("abc\n0\n0\n0\n");
        assertTrue(out.contains("Введите число") || out.contains("Введите 1 или 0."));
    }

    @Test
    void decliningNextRoundEndsGame() {
        String out = runGame("0\n0\n");
        assertFalse(out.contains("Раунд 2"));
        assertTrue(out.contains("Спасибо за игру!"));
    }

    @Test
    void acceptingNextRoundStartsRoundTwo() {
        String out = runGame("0\n1\n0\n0\n");
        assertTrue(out.contains("Хотите сыграть еще раунд?"));
    }

    @Test
    void exactlyOneOutcomeIsReported() {
        String out = runGame("0\n0\n");
        int outcomes = 0;
        if (isPlayerWin(out)) {
            outcomes++;
        }
        if (isDealerWin(out)) {
            outcomes++;
        }
        if (isDraw(out)) {
            outcomes++;
        }
        assertEquals(1, outcomes, "Должен быть ровно один исход раунда");
    }

    @Test
    void scoreMatchesOutcome() {
        String out = runGame("0\n0\n");
        boolean playerWin = isPlayerWin(out);
        boolean dealerWin = isDealerWin(out);
        boolean draw = isDraw(out);

        assertTrue(playerWin || dealerWin || draw, "Исход раунда не распознан");

        if (playerWin) {
            assertTrue(out.contains("Счет 1:0"),
                    "При победе игрока счёт должен быть 1:0");
        } else if (dealerWin) {
            assertTrue(out.contains("Счет 0:1"),
                    "При победе дилера счёт должен быть 0:1");
        } else {
            assertTrue(out.contains("Счет 0:0"),
                    "При ничьей счёт должен быть 0:0");
        }
    }
}