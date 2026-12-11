package logic.players;

/**
 * Repräsentiert einen Spieler mit Namen und Punktestand.
 *
 * @author Dalshad Ahmad.
 */
public class Player {

    /**
     * Name des Spielers.
     */
    private final String name;
    /**
     * Punktestand des Spielers.
     */
    private Integer points;

    /**
     * Erstellt einen neuen Spieler mit Namen und Startpunkten.
     *
     * @param name   Der Name des Spielers.
     * @param points Die Startpunkte des Spielers.
     */
    public Player(String name, Integer points) {
        this.name = name;
        this.points = points;

    }

    /**
     * Erstellt einen neuen Spieler mit Namen und Null Punkten.
     *
     * @param name   Der Name des Spielers.
     */
    public Player(String name) {
        this(name, 0);
    }

    /**
     * Gibt den Namen des Spielers zurück.
     *
     * @return Der Name des Spielers.
     */
    public String getName() {
        return this.name;
    }

    /**
     * Gibt die aktuellen Punkte des Spielers zurück.
     *
     * @return Der Punktestand des Spielers.
     */
    public Integer getPoints() {
        return this.points;
    }


    /**
     * Setzt die Punkte des Spielers auf null zurück.
     */
    public void resetPoints() {
        this.points = 0;
    }

    /**
     * Fügt dem Punktestand des Spielers neue Punkte hinzu.
     *
     * @param points Die Punkte, die hinzugefügt werden sollen.
     */
    public void addPoints(Integer points) {
        this.points += points;
    }

    /**
     * Gibt eine textuelle Repräsentation des Spielers zurück.
     *
     * @return Der Name und die Punkte des Spielers als String.
     */
    @Override public String toString() {
        return this.name + ":" + " " + this.points;
    }
}


