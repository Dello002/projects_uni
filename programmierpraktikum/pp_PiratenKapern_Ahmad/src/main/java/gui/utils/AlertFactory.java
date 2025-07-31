package gui.utils;

import gui.constants.GameText;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import logic.errors.Error;

import java.util.Optional;

/**
 * Klasse zur Erstellung von standardisierten Alert-Fenstern.
 *
 * @author Dalshad Ahmad.
 */

public class AlertFactory {

    /**
     * Erstellt einen allgemeinen Alert-Dialog.
     *
     * @param type    Typ des Alerts (INFO, WARNUNG, ERROR etc.)
     * @param title   Titel des Fensters
     * @param header  Überschrift im Dialog
     * @param content Inhalt der Meldung
     * @return Der erstellte Alert-Dialog
     */

    public static Alert createAlert(Alert.AlertType type, String title, String header,
            String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        return alert;
    }

    /**
     * Zeigt eine Abfrage zum Spielende und gibt die Benutzerentscheidung zurück.
     *
     * @return true, wenn der Benutzer das Spiel beenden möchte, sonst false.
     */
    public static boolean confirmGameEnd() {
        return createConfirmationAlert(GameText.GAME_END_TITLE, GameText.GAME_END_HEADER,
                GameText.GAME_END_CONTENT);
    }

    /**
     * Zeigt eine Abfrage, ob der Benutzer ein neues Spiel starten möchte, und gibt die Entscheidung zurück.
     *
     * @return true, wenn der Benutzer ein neues Spiel starten möchte, sonst false.
     */
    public static boolean askForNewGame() {
        return createConfirmationAlert(GameText.NEW_GAME_TITLE, GameText.NEW_GAME_HEADER,
                GameText.NEW_GAME_CONTENT);
    }

    /**
     * Erstellt ein Confirmation Alert mit den übergebenen Texten.
     *
     * @param title   Dialog Titel.
     * @param header  Dialog Header.
     * @param content Dialog Content.
     * @return true, wenn der Benutzer JA klickt, sonst false.
     */
    private static boolean createConfirmationAlert(GameText title, GameText header,
            GameText content) {
        // Alert erstellen.
        Alert alert = createAlert(Alert.AlertType.CONFIRMATION, title.getText(), header.getText(),
                content.getText());

        // Buttons hinzufügen.
        ButtonType yesButton = new ButtonType(GameText.YES.getText(), ButtonBar.ButtonData.OK_DONE);
        ButtonType noButton =
                new ButtonType(GameText.NO.getText(), ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(yesButton, noButton);

        // Anzeigen und Ergebnis zurückgeben.
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == yesButton;
    }

    /**
     * Erstellt einen Alert für den Piraten-Magie-Gewinner.
     *
     * @param winner Name des Gewinners
     */
    public static void announceMagicWinner(String winner) {
        String content = GameText.MAGIC_WINNER_CONTENT.getText().replace("{0}", winner);
        Alert alert =
                createAlert(Alert.AlertType.INFORMATION, GameText.MAGIC_WINNER_TITLE.getText(),
                        GameText.MAGIC_WINNER_HEADER.getText(), content);
        alert.showAndWait();
    }

    /**
     * Erstellt einen Alert für den Spielgewinner.
     *
     * @param winner Name des Gewinners
     * @param points Erzielte Punktzahl
     */
    public static void announceWinner(String winner, Integer points) {
        String content = GameText.WINNER_CONTENT.getText().replace("{0}", winner)
                .replace("{1}", points.toString());
        Alert alert = createAlert(Alert.AlertType.INFORMATION, GameText.WINNER_TITLE.getText(),
                GameText.WINNER_HEADER.getText(), content);
        alert.showAndWait();
    }

    /**
     * Zeigt eine Fehlermeldung basierend auf einem Error-Typ an.
     *
     * @param error Der aufgetretene Fehler
     */
    public static void displayError(Error error) {
        String title = GameText.ERROR_TITLE.getText().replace("{0}", error.toString());
        String content = error.getMessage();
        Alert alert = createAlert(Alert.AlertType.ERROR, title, null, content);
        alert.showAndWait();
    }

    /**
     * Zeigt einen Alert, wenn nicht genügend Würfel geworfen wurden.
     */
    public static void showDiceMinimumAlert() {
        Alert alert =
                createAlert(Alert.AlertType.CONFIRMATION, GameText.DICE_MINIMUM_TITLE.getText(),
                        GameText.DICE_MINIMUM_HEADER.getText(),
                        GameText.DICE_MINIMUM_CONTENT.getText());
        ButtonType btnOk = new ButtonType(GameText.DICE_MINIMUM_BUTTON.getText(),
                ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(btnOk);
        alert.showAndWait();
    }

}
