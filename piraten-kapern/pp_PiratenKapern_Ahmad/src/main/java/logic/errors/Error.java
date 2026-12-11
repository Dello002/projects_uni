package logic.errors;

/**
 * Definiert verschiedene Fehlertypen mit zugehörigen Fehlermeldungen.
 *
 * @author Dalshad Ahmad
 */
public enum Error {

    /**
     * SaveLoad Error
     */
    PLAYER_NOT_READY_TO_SAVE("Speichern ist nur möglich, wenn ein Spieler neu am Zug ist."),
    SAVE_FAILED("Fehler beim Speichern des Spielstands."),
    INVALID_JSON_FILE("Datei konnte nicht geladen werden, ungültige JSON-Datei."),
    FILE_LOAD_ERROR("Fehler beim Laden der Datei."),

    FILE_NOT_PROVIDED("Keine Datei angegeben! Spielstand nicht gespeichert / geladen!"),
    /**
     * ValidationError
     */
    NONE("Kein Fehler"),
    GAME_STATE_NULL("Der Spielstand ist null."),
    INVALID_CURR_PLAYER("Der aktuelle Spielerindex muss zwischen 1 und 4 liegen."),
    INVALID_PLAYER_COUNT("Es müssen mindestens 2 und maximal 4 Spieler vorhanden sein."),
    INVALID_PLAYER_STRUCTURE("Jeder Spieler muss einen gültigen Namen haben. Mindestens drei Zeichen!"),
    INVALID_DECK_SIZE("Das Deck muss genau 35 Karten enthalten."),
    INVALID_CASTS_OF_DICE("Alle Werte in castsOfDice müssen zwischen 0 und 5 liegen."),
    INVALID_DECK_DISTRIBUTION(
            "Die Verteilung der Karten im Deck entspricht nicht der erwarteten Struktur."),
    INVALID_CARDTYPE("Das Deck beinhaltet einen invaliden Kartentyp."),
    DUPLICATE_PLAYER_NAMES("Ein Spielername darf nur einmal vorkommen!"),

    /**
     * FXML
     */

    FXML_LOAD_ERROR("Fehler beim Laden der FXML Datei."),

    /**
     * Cheats
     */
    NO_DICE_SELECTED("Kein Würfel ausgewählt!");

    /**
     * Die Fehlermeldung für den jeweiligen Fehler.
     */
    private final String message;

    /**
     * Erstellt einen Fehler mit einer zugehörigen Nachricht.
     *
     * @param message Die Beschreibung des Fehlers.
     */
    Error(String message) {
        this.message = message;
    }

    /**
     * Gibt die Fehlermeldung des Fehlers zurück.
     *
     * @return Die Fehlermeldung als String.
     */
    public String getMessage() {
        return message;
    }

}
