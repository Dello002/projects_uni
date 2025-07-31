package logic.dice;

import gui.constants.GameText;

import java.util.Random;

/**
 * Repräsentiert einen Würfel mit verschiedenen Würfelseiten und Zuständen.
 *
 * @author Dalshad Ahmad
 */
public class Dice {
    /**
     * Anzahl der Würfelseiten ohne die Tier-Kombination.
     */
    private final static int ALL_EXCEPT_ANIMAL = DiceType.values().length - 1;
    /**
     * Zufallsgenerator für das Würfeln.
     */
    private static final Random RANDOM = new Random();
    /**
     * Der aktuelle Typ der gewürfelten Seite.
     */
    private DiceType type;
    /**
     * Der aktuelle Zustand des Würfels.
     */
    private DiceState state;

    /**
     * Erstellt einen neuen Würfel mit zufälligem Typ und setzt den Zustand auf "unlocked".
     */
    public Dice() {
        this.type = pickRandomType();
        this.state = DiceState.UNLOCKED;
    }

    /**
     * Erstellt einen Würfel mit einem bestimmten Würfeltyp.
     *
     * @param type Der gewünschte Würfeltyp.
     */
    public Dice(DiceType type) {
        this.type = type;
        this.state = DiceState.UNLOCKED;
    }

    /**
     * Würfelt den Würfel neu, falls er nicht gesperrt ist und kein Totenkopf ist.
     */
    public void roll() {
        this.type = pickRandomType();
    }

    /**
     * Erzwingt das Würfeln, unabhängig vom aktuellen Zustand.
     */
    public void forceRoll() {
        this.state = DiceState.UNLOCKED;
        this.type = pickRandomType();
    }

    /**
     * Wählt zufällig eine Würfelseite aus.
     *
     * @return Der zufällig ausgewählte Würfeltyp.
     */
    private static DiceType pickRandomType() {
        int randomIdx = RANDOM.nextInt(ALL_EXCEPT_ANIMAL);
        return DiceType.values()[randomIdx];

    }

    /**
     * Gibt den aktuellen Würfeltyp zurück.
     *
     * @return Der aktuelle Würfeltyp.
     */
    public DiceType getType() {
        return this.type;
    }

    /**
     * Sperrt den Würfel, sodass er nicht erneut gewürfelt werden kann.
     */
    public void lock() {
        this.state = DiceState.LOCKED;
    }

    /**
     * Gibt den Würfel frei, sodass er erneut gewürfelt werden kann.
     */
    public void unlock() {
        this.state = DiceState.UNLOCKED;
    }

    /**
     * Überprüft, ob der Würfel gesperrt ist.
     *
     * @return true, wenn der Würfel gesperrt (geschützt oder gesichert) ist, sonst false.
     */
    public Boolean isLocked() {
        return this.state == DiceState.LOCKED;
    }

    /**
     * Gibt eine Abkürzung des Würfeltyps als String zurück.
     *
     * @return Die Abkürzung des aktuellen Würfeltyps.
     */
    @Override public String toString() {
        return GameText.getDiceShortCut(type);
    }

}


