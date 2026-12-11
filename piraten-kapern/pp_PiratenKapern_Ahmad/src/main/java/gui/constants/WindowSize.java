package gui.constants;

/**
 * Definiert die vordefinierten Fenstergrößen für verschiedene Spielansichten.
 * @author Dalshad Ahmad.
 */
public enum WindowSize {

    /**
     * Fenstergröße für die Spielerstellung & das Main-Menü.
     */
    NEW_GAME(600, 400),

    /**
     * Fenstergröße für das Hauptspiel.
     */
    GAME(800, 650);

    /**
     * Die Breite des Fensters.
     */
    public final double width;

    /**
     * Die Höhe des Fensters.
     */
    public final double height;

    /**
     * Konstruktor zur Initialisierung der Fenstergrößen.
     *
     * @param width  Die Fensterbreite.
     * @param height Die Fensterhöhe.
     */
    WindowSize(double width, double height) {
        this.width = width;
        this.height = height;
    }
}


