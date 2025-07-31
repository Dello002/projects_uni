package gui.controller;

import gui.JavaFXGUI;
import gui.constants.GameText;
import gui.utils.AlertFactory;
import gui.utils.ResourceLoader;
import javafx.application.Platform;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextArea;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToolBar;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import logic.cards.CardType;
import logic.dice.DiceType;
import logic.errors.Error;
import logic.game.PiratesLogic;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static gui.constants.WindowSize.NEW_GAME;

/**
 * Controller für die Benutzeroberfläche des Spiels.
 * Steuert die Interaktion zwischen GUI und Spiel-Logik.
 * Initialisiert Spielfelder, Menüs und verarbeitet Nutzereingaben.
 *
 * @author Dalshad Ahmad.
 */
public class UserInterfaceController {

    /**
     * Bereich für das Spielfeld.
     */
    @FXML private Pane gameField;

    /**
     * Bereich für die geschützten Würfel.
     */
    @FXML private Pane lockedField;

    /**
     * Bereich für die gesicherten Würfel.
     */
    @FXML private Pane securedField;

    /**
     * Label zur Anzeige des aktuellen Kartentyps.
     */
    @FXML private Label lblCard;

    /**
     * Toolbar für Spielmanipulation.
     */
    @FXML private ToolBar toolBarCheats;
    /**
     * Menübutton zur Auswahl/Anzeige der aktuellen Karte.
     */
    @FXML private MenuButton btnCurrCard;

    /**
     * Menübutton zur Auswahl/Anzeige der aktuellen Würfeltypen.
     */
    @FXML private MenuButton btnCurrDice;
    /**
     * Menübutton zur Auswahl/Anzeige der Würfeltypen.
     */
    @FXML private MenuButton btnNewDice;

    /**
     * Button zum Werfen.
     */
    @FXML private Button btnRoll;
    /**
     * Button zur Auswertung.
     */
    @FXML private Button btnEvaluate;

    /**
     * Labels zur Anzeige der Spielernamen.
     */
    @FXML private Label player1;
    @FXML private Label player2;
    @FXML private Label player3;
    @FXML private Label player4;

    /**
     * ImageView zur Anzeige der aktuellen Karte.
     */
    @FXML private ImageView imgViewCurrCard;

    /**
     * Textbereich für die Spielereignisse.
     */
    @FXML private TextArea logArea;
    /**
     * Aufklappbare Pane für die Spielereignisse.
     */
    @FXML private TitledPane logPane;

    /**
     * Textbereich für allgemeine Informationen.
     */
    @FXML private TextArea infoBox;
    /**
     * Das Spiel
     */
    private PiratesLogic game;
    /**
     * Ausgewähltes Item für Typ konvertierung.
     */
    private int selectedItemIdx;

    /**
     * Initialisiert das Spiel und die Benutzeroberfläche.
     * Erstellt die GUI- und Logik-Instanzen.
     */
    @FXML public void initialize() {

        List<Label> lblsPlayer = new ArrayList<>(List.of(player1, player2, player3, player4));
        ArrayList<Button> btns = new ArrayList<>(List.of(btnRoll, btnEvaluate));

        JavaFXGUI gui = new JavaFXGUI(btns, lblsPlayer, gameField, lockedField, securedField,
                imgViewCurrCard, lblCard, infoBox, logArea, diceOnClicked);

        this.game = new PiratesLogic(gui);
        //Initialisiert die Cheats.
        initializeCheatBar();
        //Ausgewähltes Item, -1 bedeutet keins.
        selectedItemIdx = -1;
    }

    /**
     * Startet das Spiel mit den angegebenen Spielern.
     *
     * @param players die erfassten Spieler
     */
    public void initialize(ArrayList<String> players) {
        game.startGame(players);
    }

    /**
     * Lädt ein gespeichertes Spiel aus einer Datei und stellt sicher,
     * dass die Initialisierung im JavaFX-Thread erfolgt.
     * Falls der Ladevorgang fehlschlägt, wird ins Hauptmenü gewechselt.
     *
     * @param loadFile Spielstandsdatei.
     */
    public void initialize(File loadFile) {
        Platform.runLater(() -> {
            if (loadFile != null) {
                if (!game.loadGame(loadFile)) {
                    switchToMainMenu();
                }

            }
        });
    }

    /**
     * Wechselt die Ansicht zu einer neuen Szene mit den angegebenen Parametern.
     * Schließt das aktuelle Fenster und öffnet eine neue Stage mit der angegebenen FXML-Datei.
     *
     * @param path  Der Pfad zur FXML-Datei der neuen Ansicht.
     * @param title Der Titel des neuen Fensters.
     */
    private void switchToView(String path, String title) {
        Stage mainMenuStage = (Stage) gameField.getScene().getWindow();
        mainMenuStage.close();
        Parent root = ResourceLoader.loadFXML(path);
        Stage stage = new Stage();
        stage.setTitle(title);
        stage.setScene(new Scene(root, NEW_GAME.width, NEW_GAME.height));
        stage.show();
    }

    /**
     * Wechselt zur Hauptmenü-Ansicht.
     */
    private void switchToMainMenu() {
        switchToView(ResourceLoader.MAIN_MENU_VIEW_PATH, GameText.TITLE_MAIN_MENU.getText());
    }

    /**
     * Wechselt zur Ansicht für die Spieler Erfassung.
     */
    private void switchToNewGameView() {
        switchToView(ResourceLoader.NEW_GAME_VIEW_PATH, GameText.TITLE_NEW_GAME.getText());
    }

    /**
     * Event-Handler für das Klicken auf einen Würfel.
     * Der angeklickte Würfel wird im Spiel bewegt.
     */
    EventHandler<MouseEvent> diceOnClicked = e -> {
        ImageView clickedDice = (ImageView) e.getSource();
        int diceIdx = Integer.parseInt(clickedDice.getId());
        //Die logik entscheidet.
        game.moveDice(diceIdx);

    };

    /**
     * Lässt den Spieler würfeln und aktualisiert das Menü entsprechend.
     */
    @FXML private void btnRollOnKlick() {
        game.rollDice();
        //Beim Würfeln verändern sich die Würfelseiten.
        //Das Menü muss auch aktualisiert werden.
        updateCurrDiceMenuBar();
    }

    /**
     * Bewertet den aktuellen Wurf.
     */
    @FXML private void btnEvaluateOnKlick() {
        game.evaluate();
        btnCurrDice.getItems().clear();
    }

    /**
     * Blendet das Log-Fenster ein oder aus.
     */
    @FXML private void btnShowLogOnClick() {
        logPane.setExpanded(!logPane.isExpanded());
    }

    /**
     * Speichert den Index des ausgewählten Items.
     *
     * @param idx Index des Items.
     */
    private void setDiceForChange(int idx) {
        this.selectedItemIdx = idx;
    }

    /**
     * Aktualisiert die Menüleiste für die Würfeloptionen, indem vorhandene
     * Einträge gelöscht und neue Optionen aus der Spiel-Logik hinzugefügt werden.
     */
    private void updateCurrDiceMenuBar() {

        btnCurrDice.getItems().clear();
        btnCurrDice.setText(GameText.BUTTON_CURR_DICE.getText());
        //Aktuelle Würfel holen.
        List<String> diceOptions = game.getDiceOptions();
        for (int i = 0; i < diceOptions.size(); i++) {
            MenuItem menuItem = new MenuItem(diceOptions.get(i));
            final int idx = i;
            //Event-handler für die Items setzen.
            menuItem.setOnAction(event -> {
                btnCurrDice.setText(diceOptions.get(idx));
                setDiceForChange(idx);
            });
            btnCurrDice.getItems().add(menuItem);
        }

    }

    /**
     * Initialisiert zum Beginn, die Menübars der Cheats mit Karten-und-Würfeltypen aus der Logik.
     * Fügt Eventhandler zur Auswahlbehandlung hinzu.
     */
    private void initializeCheatBar() {

        //Cheatsbar:
        //Menübar mit Kartentypen füllen
        List<String> cardNames = game.getCardTypeNames();
        for (int i = 0; i < cardNames.size(); i++) {
            String cardName = cardNames.get(i);
            MenuItem menuItem = new MenuItem((i + 1) + ". " + cardName);
            menuItem.setOnAction(event -> handleCardSelection(cardName));
            btnCurrCard.getItems().add(menuItem);
        }
        //Menübar mit Würfelseitentyp füllen
        List<String> diceNames = game.getDiceTypeNames();
        for (int i = 0; i < diceNames.size() - 1; i++) { //Alle außer Animal
            String diceName = diceNames.get(i);
            MenuItem menuItem = new MenuItem((i + 1) + ". " + diceName);
            menuItem.setOnAction(event -> handleDiceSelection(diceName));
            btnNewDice.getItems().add(menuItem);
        }

    }

    /**
     * Event-Handler für die Kartenauswahl.
     *
     * @param cardName ausgewählter Kartentyp
     */
    private void handleCardSelection(String cardName) {
        game.setCurrCard(CardType.valueOf(cardName));
    }

    /**
     * Event-Handler für die Würfelauswahl
     *
     * @param diceName ausgewählter Würfel
     */
    private void handleDiceSelection(String diceName) {
        btnNewDice.setText(diceName);
        //Falls kein Item ausgewählt.
        if (selectedItemIdx == -1) {
            AlertFactory.displayError(Error.NO_DICE_SELECTED);
            return;
        }
        game.convertDice(selectedItemIdx, DiceType.valueOf(diceName));
        //Menübar aktualisieren
        updateCurrDiceMenuBar();
    }

    /**
     * Zeigt oder versteckt die Cheat-Toolbar.
     */
    @FXML private void btnShowCheatsOnClick() {
        toolBarCheats.setVisible(!toolBarCheats.isVisible());
    }

    /**
     * wechselt zur Spieler-Erfassung, nach Benutzerabfrage.
     */
    @FXML private void btnNewGameOnClick() {
        if (AlertFactory.confirmGameEnd()) {
            switchToNewGameView();
        }
    }

    /**
     * Speichert das aktuelle Spiel in einer Datei.
     */
    @FXML private void btnSaveGameOnClick() {
        if (game.saveRequest()) {
            game.saveGame(ResourceLoader.openFileSaver());
        }
    }

    /**
     * Lädt ein gespeichertes Spiel, nach Benutzerabfrage.
     */
    @FXML private void btnLoadGameOnClick() {
        if (AlertFactory.confirmGameEnd()) {
            game.loadGame(ResourceLoader.openFileLoader());
        }

    }

    /**
     * Beendet das aktuelle Spiel, falls der Spieler zustimmt.
     */
    @FXML private void btnEndGameOnClick() {
        if (AlertFactory.confirmGameEnd()) {
            close();
        }
    }

    /**
     * Öffnet das Tutorial in einem WebView.
     */
    @FXML private void btnHelpOnClick() {
        ResourceLoader.loadWiki().show();
    }

    /**
     * Schließt das aktuelle Spielfenster.
     */
    private void close() {
        Stage userInterfaceStage = (Stage) gameField.getScene().getWindow();
        userInterfaceStage.close();
    }

}

