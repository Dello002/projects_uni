package logic.dice;

/**
 * Klasse zur Repräsentation eines Würfelzustands.
 * @author Dalshad Ahmad.
 */
public enum DiceState {
    /**
     * Der Würfel ist nicht gesperrt und kann geworfen werden.
     */
    UNLOCKED,
    /**
     * Der Würfel ist gesperrt und kann nicht geworfen werden.
     */
    LOCKED,
    /**
     * Der Würfel ist gesichert und kann nicht geworfen werden.
     */
    SECURED
}
