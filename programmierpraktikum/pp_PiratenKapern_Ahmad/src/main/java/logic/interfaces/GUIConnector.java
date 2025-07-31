package logic.interfaces;

import javafx.scene.paint.Color;
import logic.cards.CardType;
import logic.dice.DiceType;
import logic.players.Player;
import logic.errors.Error;

import java.util.ArrayList;
import java.util.Map;

/**
 * Schnittstelle zur Kommunikation zwischen der Spiel-Logik und der GUI.
 * Ermöglicht die Weiterleitung von Aktionen und Informationen an die Oberfläche.
 *
 * @author Dalshad Ahmad
 */
public interface GUIConnector {

    /**
     * Markiert den aktuellen Spieler in Rot, während alle anderen Spieler schwarz bleiben.
     *
     * @param idx Der Index des aktuellen Spielers in der Liste.
     */
    void setCurrentPlayer(int idx);

    /**
     * Lässt das Spielfeld zweimal blinken, um das Zugende zu signalisieren bei 3 Skulls und mehr.
     */
    void blinkGameField();

    /**
     * Aktualisiert die Spieleranzeige mit den aktuellen Punkteständen.
     *
     * @param players Die Liste der Spieler.
     */
    void updatePlayers(ArrayList<Player> players);

    /**
     * Aktualisiert die aktuelle Karte im Interface und zeigt passende Hinweise an.
     *
     * @param card Die aktuell gezogene Karte.
     */
    void setCurrCard(CardType card);

    /**
     * Entfernt alle Würfel von allen Spielfeldern
     */
    void clearAllFields();

    /**
     * Aktiviert oder deaktiviert alle Buttons (Auswerten & Rollen).
     *
     * @param b true, um alle Buttons zu deaktivieren; false, um sie zu aktivieren.
     */
    void setButtonsDisabled(boolean b);

    /**
     * Deaktiviert oder aktiviert den "Evaluate"-Button.
     *
     * @param b true, um den Button zu deaktivieren; false, um ihn zu aktivieren.
     */
    void setEvaluateBtnDisabled(boolean b);

    /**
     * Deaktiviert oder aktiviert den "Roll"-Button.
     *
     * @param b true, um den Button zu deaktivieren; false, um ihn zu aktivieren.
     */
    void setRollBtnDisabled(boolean b);

    /**
     * Bewegt einen Würfel aus dem gesperrten Bereich zurück ins Spielfeld.
     *
     * @param diceIdx Der Index des Würfels.
     */
    void moveDiceToGameField(int diceIdx);

    /**
     * Bewegt einen Würfel in das geschützte Feld.
     *
     * @param diceIdx Der Index des Würfels.
     */
    void moveDiceToLockedField(int diceIdx);

    /**
     * Bewegt einen Würfel in das gesicherte Feld.
     *
     * @param diceIdx Der Index des Würfels.
     */
    void moveDiceToSecuredField(int diceIdx);

    /**
     * Zeigt eine Warnung an, wenn zu wenige Würfel für einen neuen Wurf vorhanden sind.
     */
    void alertDiceMinimum();

    /**
     * Aktiviert den Totenkopf-Insel-Modus, indem der Bewerten-Button deaktiviert
     * und das Spielfeld rot hervorgehoben wird.
     */
    void activateSkullIslandMode();

    /**
     * Deaktiviert alle Buttons und hebt das Spielfeld in Orange hervor,
     * um das Ende des Totenkopf-Insel-Modus zu signalisieren.
     */
    void exitSkullIslandMode();

    /**
     * Aktualisiert das Bild eines Würfels basierend auf seinem neuen Typ.
     *
     * @param diceIdx Der Index des zu aktualisierenden Würfels.
     * @param newType Der neue Würfeltyp.
     */
    void updateDice(int diceIdx, DiceType newType);

    //void displayAllRolledDices(List<Dice> rolledDices);

    /**
     * Platziert alle geworfenen Würfel auf dem Spielfeld und wendet Effekte an.
     *
     * @param rolledDices Eine Map mit Würfel-Index und deren Typen.
     */
    void displayAllRolledDices(Map<Integer, DiceType> rolledDices);

    /**
     * Entfernt alle Würfel vom Spielfeld.
     */
    void clearGameField();

    /**
     * Aktualisiert den Text der Info-Box.
     *
     * @param text Der anzuzeigende Text.
     */
    void infoBoxSetText(String text);

    /**
     * Markiert Totenköpfe in einer bestimmten Farbe.
     *
     * @param skulls Ein Array mit den Indizes der Totenkopf-Würfel.
     * @param c      Die Farbe zur Markierung.
     */
    void markSkulls(int[] skulls, Color c);

    /**
     * Setzt das Spielfeld-Design zurück, indem alle visuellen Effekte entfernt werden.
     */
    void resetEffects();

    /**
     * Zeigt eine Benachrichtigung für den Gewinner der Piratenmagie an.
     *
     * @param winner Der Name des siegreichen Spielers.
     */
    void announceMagicWinner(String winner);

    /**
     * Zeigt eine Meldung an, die den Gewinner des Spiels verkündet.
     *
     * @param winner Der Name des Gewinners.
     * @param points Die erreichten Punkte des Gewinners.
     */
    void announceWinner(String winner, Integer points);

    /**
     * Verschiebt einen Würfel im Spielfeld an eine neue Position.
     *
     * @param diceIdx Der Index des Würfels.
     */
    void rollSkull(int diceIdx);

    /**
     * Fügt eine neue Nachricht zum Log-Bereich hinzu.
     *
     * @param message Die Nachricht, die dem Log hinzugefügt werden soll.
     */
    void appendLogEntry(String message);

    /**
     * Löscht den gesamten Inhalt des Log-Bereichs.
     */
    void resetLog();

    /**
     * Zeigt einen Fehlerdialog an, der die übergebene Fehlermeldung enthält.
     *
     * @param error Der anzuzeigende Fehler.
     */
    void displayError(Error error);

    /**
     * Schließt das aktuelle Fenster der Benutzeroberfläche.
     */
    void close();

}
