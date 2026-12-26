package ru.nsu.aimykhelov.task112;

import java.util.List;

/**
 * Дилер с собственными правилами поведения: умеет показывать руку
 * со скрытой картой.
 */
public class Dealer extends Participant {

    /**
     * Создаёт дилера с именем «Дилер».
     */
    public Dealer() {
        super("Дилер");
    }

    /**
     * Формирует представление руки дилера до открытия закрытой карты:
     * первая карта показывается как {@code <закрытая карта>},
     * остальные — с номиналом и мастью.
     *
     * @return строковое представление руки со скрытой картой
     */
    public String describeWithHidden() {
        StringBuilder sb = new StringBuilder("[<закрытая карта>");
        for (int i = 1; i < hand.size(); i++) {
            Card c = hand.getCard(i);
            sb.append(", ").append(c.toString()).append(" (").append(c.getBaseValue()).append(")");
        }
        sb.append("]");
        return sb.toString();
    }
}