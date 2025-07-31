package logic.dice;

import logic.cards.CardType;

import java.util.HashMap;
import java.util.Map;

/**
 * Repräsentiert einen Würfelseitentyp
 *
 * @author Dalshad Ahmad.
 */

public enum DiceType {
    /**
     * Diamant.
     */
    DIAMOND,
    /**
     * Goldmünze.
     */
    GOLDCOIN,
    /**
     * Affe.
     */
    MONKEY,
    /**
     * Papagei.
     */
    PARROT,
    /**
     * Schwert.
     */
    SABER,
    /**
     * Totenkopf.
     */
    SKULL,
    /**
     * Zusätzlicher Würfelseitentyp Tier.
     * Zur Verwendung bei der Tierkarte.
     */
    ANIMAL;

    /**
     * Überprüft, ob der Würfeltyp ein Edelstein ist.
     *
     * @return true, wenn der WÜrfel vom Typ Diamant oder Goldmünze ist.
     */
    public boolean isGemstone() {
        return this.equals(DIAMOND) || this.equals(GOLDCOIN);
    }

    /**
     * Überprüft, ob der Würfeltyp ein Tier ist.
     *
     * @return true, wenn der WÜrfel vom Typ Affe oder Papagei ist.
     */
    public boolean isAnimal() {
        return this == PARROT || this == MONKEY;
    }

    /**
     * Zuordnung von Karten zu Würfeltypen.
     */
    private final static Map<CardType, DiceType> CARD_TO_DICE_TYPE = new HashMap<>(
            Map.of(CardType.DIAMOND, DiceType.DIAMOND, CardType.GOLDCOIN, DiceType.GOLDCOIN,
                    CardType.SKULL1, DiceType.SKULL, CardType.SKULL2, DiceType.SKULL));

    /**
     * Liefert den passenden Würfeltyp für die angegebene Karte zurück.
     * Wird zur Überprüfung auf PirateMagic genutzt.
     *
     * @param card Die aktuelle Karte.
     * @return Der zugehörige Würfeltyp.
     */
    public static DiceType getCorrespondingDiceType(CardType card) {
        return CARD_TO_DICE_TYPE.get(card);
    }

}

