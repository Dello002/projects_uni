package gui.constants;

import logic.cards.CardType;
import logic.dice.DiceType;

import java.util.HashMap;
import java.util.Map;

import static logic.dice.DiceType.ANIMAL;
import static logic.dice.DiceType.DIAMOND;
import static logic.dice.DiceType.GOLDCOIN;
import static logic.dice.DiceType.MONKEY;
import static logic.dice.DiceType.PARROT;
import static logic.dice.DiceType.SABER;
import static logic.dice.DiceType.SKULL;

/**
 * Enum zur Verwaltung von Spieltexten, wie Kartenerklärungen, Fehlermeldungen oder UI-Texte.
 *
 * @author Dalshdd Ahmad.
 */
public enum GameText {
    /**
     * Siegermeldungen.
     */
    MAGIC_WINNER_TITLE("Siegermeldung"), MAGIC_WINNER_HEADER("Piraten-Magie entfesselt!"),
    MAGIC_WINNER_CONTENT("Arrr, {0}, du bist der ruhmreiche Gewinner dieser Kaperfahrt!"),

    WINNER_TITLE("Siegermeldung"), WINNER_HEADER("Ein wahrer Piratenkapitän wurde gekrönt!"),
    WINNER_CONTENT("Arrr, {0}, mit stolzen {1} Punkten!"),

    /**
     * Fehlermeldung.
     */
    ERROR_TITLE("FEHLERMELDUNG: {0}"),

    /**
     * Spielende-Dialog.
     */
    GAME_END_TITLE("Arrr! Soll das Spiel enden?"),
    GAME_END_HEADER("Möchtet Ihr das Abenteuer wirklich verlassen?"),
    GAME_END_CONTENT("Der Spielstand geht verloren, falls er nicht gespeichert wurde."),

    /**
     * Neues Spiel Dialog
     */

    NEW_GAME_TITLE("Arr! Soll ein neues Spiel gestartet werden? "),
    NEW_GAME_HEADER("Möchtet ihr ein neues Abenteuer beginnen?"),
    NEW_GAME_CONTENT("Oder doch nicht heute?"),

    /**
     * Buttons
     */
    YES("Ja"), NO("Nein"),

    BUTTON_CURR_DICE("Aktueller Würfel"),

    /**
     * Würfelminimum - Warnung.
     */
    DICE_MINIMUM_TITLE("Arrr, ein Problem!"), DICE_MINIMUM_HEADER("Kein mutiger Wurf in Sicht!"),
    DICE_MINIMUM_CONTENT(
            "Ein neuer Wurf braucht mindestens zwei Würfel, die keine Totenköpfe zeigen!"),
    DICE_MINIMUM_BUTTON("Aye, Captain!"),

    /**
     * Fenstertitel der Views.
     */
    GAME_TITLE("Piraten Kapern - Spiel"), TITLE_NEW_GAME("Piraten Kapern - Spieler erfassen"),
    TITLE_MAIN_MENU("Piraten Kapern - MainMenü"), TITLE_WIKIPEDIA("Piraten Kapern - Wikipedia"),

    /**
     * Dateidialoge.
     */
    FILE_DIALOG_LOAD("Spielstand laden"),

    FILE_DIALOG_SAVE("Spielstand speichern"),

    JSON_FILE_DESCRIPTION("JSON Dateien"),

    /**
     * Hints
     */

    PIRATE_HINT(
            "Die erzielten Punkte auf der Kaperfahrt werden verdoppelt. Auf der Totenkopfinsel doppelter Abzug."),
    SKULL_HINT("Totenkopfkarten werden zu den gewürfelten Totenköpfen hinzugezählt."),
    PIRATESHIP_HINT(
            "Die abgebildete Anzahl an Schwertern würfeln, um den Bonus zu bekommen. Sonst Punktabzug in Höhe des Bonus."),
    TREASUREISLAND_HINT("Auf der Schatzinsel können Würfel gesichert werden."),
    GOLDCOIN_DIAMOND_HINT(
            "Ein Edelstein, zählt für den Spieler Punkte sowohl einzeln als auch in Kombination."),
    ANIMALS_HINT("Affen & Papageien zählen als ein Typ."),
    GUARDIAN_HINT("Ein Skull darf einmalig durchs Anklicken gewürfelt werden."),

    /**
     * CardLabels
     */

    CARD_ANIMALS("Tiere"), CARD_DIAMOND("Diamant"), CARD_GOLDCOIN("Goldmünze"),
    CARD_GUARDIAN("Wächterin"), CARD_PIRATE("Pirat"), CARD_PIRATESHIP2("Piratenschiff II"),
    CARD_PIRATESHIP3("Piratenschiff III"), CARD_PIRATESHIP4("Piratenschiff IV"),
    CARD_SKULL1("Totenkopf I"), CARD_SKULL2("Totenkopf II"), CARD_TREASUREISLAND("Schatzinsel"),

    /**
     * Info-box
     */
    MOVE_GUARDIAN_SKULL(
            "Bei 3 Skulls und Wächterin kann nur ein Skull einmalig neu gewürfelt werden."),
    MOVE_RESTRICTED_SKULLS("Keine Bewegungen bei 3+ Skulls."), MOVE_RESTRICTED_SKULL_ISLAND(
            "Auf der Totenkopfinsel sind keine Würfelbewegungen erlaubt. Nur Würfeln möglich."),
    MOVE_SKULL_WITH_GUARDIAN("Ein Skull kann mit der Wächterin-Karte erneut gewürfelt werden."),
    MOVE_NOT_ALLOWED("Skulls können nicht bewegt werden.");

    private final String value;

    /**
     * Konstruktor zur Initialisierung des Enum-Werts.
     *
     * @param value Der zugewiesene Textwert.
     */
    GameText(String value) {
        this.value = value;
    }

    /**
     * Gibt den gespeicherten Textwert zurück.
     *
     * @return Der Text als Zeichenkette.
     */
    public String getText() {
        return value;
    }

    /**
     * Map zur Zuordnung von Würfeltypen zu Abkürzungen.
     * Zur Verwendung bei Logeinträgen.
     */
    private static final Map<DiceType, String> DICE_TYPE_SHORTCUTS = new HashMap<>(
            Map.of(DIAMOND, "DM", GOLDCOIN, "GC", MONKEY, "MK", PARROT, "PR", SABER, "SB", SKULL,
                    "SK", ANIMAL, "AN"));

    /**
     * liefert die passende Würfelbezeichnung zu einem Würfeltyp.
     *
     * @param dice Würfeltyp.
     * @return Würfelbezeichnung
     */
    public static String getDiceShortCut(DiceType dice) {
        return DICE_TYPE_SHORTCUTS.get(dice);
    }

    /**
     * Gibt den passenden Hinweistext für eine gegebene Karte zurück.
     *
     * @param currCard Der aktuelle Kartentyp.
     * @return Der zugehörige Hinweistext.
     */
    public static String getHintes(CardType currCard) {
        return switch (currCard) {
            case PIRATE -> PIRATE_HINT.getText();
            case SKULL1, SKULL2 -> SKULL_HINT.getText();
            case PIRATESHIP2, PIRATESHIP3, PIRATESHIP4 -> PIRATESHIP_HINT.getText();
            case TREASUREISLAND -> TREASUREISLAND_HINT.getText();
            case GOLDCOIN, DIAMOND -> GOLDCOIN_DIAMOND_HINT.getText();
            case ANIMALS -> ANIMALS_HINT.getText();
            case GUARDIAN -> GUARDIAN_HINT.getText();
        };
    }

    /**
     * Gibt die Kartenbezeichnung der übergebenen Karte zurück.
     *
     * @param card übergebener Kartentyp.
     * @return Kartenbezeichnung.
     */
    public static String getCardLabel(CardType card) {
        return switch (card) {
            case ANIMALS -> CARD_ANIMALS.getText();
            case DIAMOND -> CARD_DIAMOND.getText();
            case GOLDCOIN -> CARD_GOLDCOIN.getText();
            case GUARDIAN -> CARD_GUARDIAN.getText();
            case PIRATE -> CARD_PIRATE.getText();
            case PIRATESHIP2 -> CARD_PIRATESHIP2.getText();
            case PIRATESHIP3 -> CARD_PIRATESHIP3.getText();
            case PIRATESHIP4 -> CARD_PIRATESHIP4.getText();
            case SKULL1 -> CARD_SKULL1.getText();
            case SKULL2 -> CARD_SKULL2.getText();
            case TREASUREISLAND -> CARD_TREASUREISLAND.getText();
        };
    }

}



