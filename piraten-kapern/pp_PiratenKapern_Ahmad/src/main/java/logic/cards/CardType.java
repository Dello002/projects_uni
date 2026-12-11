package logic.cards;

/**
 * Klasse zur Repräsentation einer Spielkarte
 *
 * @author Dalshad Ahmad.
 */

public enum CardType {
    /**
     * Tiere.
     */
    ANIMALS,
    /**
     * Diamant.
     */
    DIAMOND,
    /**
     * Goldmünze
     */
    GOLDCOIN,
    /**
     * Wächterin.
     */
    GUARDIAN,
    /**
     * Pirat.
     */
    PIRATE,

    /**
     * Piratenschiff II.
     */
    PIRATESHIP2,
    /**
     * Piratenschiff III.
     */
    PIRATESHIP3,
    /**
     * Piratenschiff IV.
     */
    PIRATESHIP4,

    /**
     * Totenkopf I.
     */
    SKULL1,

    /**
     * Totenkopf II.
     */
    SKULL2,
    /**
     * Schatzkiste.
     */
    TREASUREISLAND;

    /**
     * Typgetter.
     *
     * @return Kartentyp.
     */
    public CardType getType() {
        return this;
    }

    /**
     * Gibt den Bonus der aktuellen Karte zurück, falls der Kartentype Piratenschiff ist.
     * Für andere Kartentypen wird 0 zurückgegeben.
     *
     * @return Bonus oder 0 Punkte wenn nicht zutreffend.
     */
    public Integer getBonus() {
        return switch (this) {
            case PIRATESHIP2 -> 300;
            case PIRATESHIP3 -> 500;
            case PIRATESHIP4 -> 1000;
            default -> 0;

        };
    }

    /**
     * überprüft, ob die aktuelle Karte vom Typ Skull ist.
     *
     * @return true, wenn die aktuelle Karte Totenkopf I oder Totenkopf II ist. Sonst false.
     */
    public boolean isSkullCard() {
        return this == SKULL1 || this == SKULL2;
    }

    /**
     * Gibt die Mindestanzahl an Säbeln zurück, die bei Piratenschiff-Karten gewürfelt werden müssen.
     * Für andere Kartentypen wird -1 zurückgegeben.
     *
     * @return Mindestanzahl an Säbeln oder -1, wenn nicht zutreffend
     */
    public int getRequiredSabers() {
        return switch (this) {
            case PIRATESHIP2 -> 2;
            case PIRATESHIP3 -> 3;
            case PIRATESHIP4 -> 4;
            default -> -1;
        };
    }

    /**
     * Überprüft, ob die aktuelle Karte eine Edelkarte ist.
     *
     * @return true, wenn die aktuelle Karte vom Typ Diamant oder Goldmünze ist. Sonst false.
     */
    public boolean isGemstone() {
        return this == GOLDCOIN || this == DIAMOND;
    }

    /**
     * Überprüft, ob die aktuelle Karte eine PiratenSchiffkarte ist.
     *
     * @return true, wenn die aktuelle Karte vom Typ Piratenschiff II, II oder IV ist. Sonst false.
     */
    public boolean isPirateShip() {
        return this == PIRATESHIP2 || this == PIRATESHIP3 || this == PIRATESHIP4;
    }

}
