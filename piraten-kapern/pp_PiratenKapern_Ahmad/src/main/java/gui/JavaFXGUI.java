package gui;

import gui.constants.GameText;
import gui.utils.AlertFactory;
import gui.utils.DicePositioner;
import gui.utils.GameEffects;
import gui.utils.ResourceLoader;
import javafx.event.EventHandler;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import logic.cards.CardType;
import logic.dice.DiceType;
import logic.errors.Error;
import logic.interfaces.GUIConnector;
import logic.players.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static gui.constants.WindowSize.NEW_GAME;

/**
 * Diese Klasse verbindet die Logik mit der JavaFX-Oberfläche, um Änderungen
 * im Spielverlauf visuell darzustellen. Sie wird vom UserInterfaceController
 * erstellt und ermöglicht das Aktualisieren von Spielzuständen, Würfeln und
 * Karten auf der Benutzeroberfläche.
 *
 * @author Dalshad Ahmad.
 */
public class JavaFXGUI implements GUIConnector {
    /**
     * Textbereich für allgemeine Informationen.
     */
    private final TextArea infoBox;
    /**
     * Label zur Anzeige des aktuellen Kartentyps.
     */
    private final Label lblCard;
    /**
     * Liste der ImageViews, die die Würfel repräsentieren.
     */
    private ArrayList<ImageView> imageViews;

    /**
     * Buttons auf dem Spielfeld positioniert in einem Array.
     */
    private final ArrayList<Button> btns;
    /**
     * Liste der Labels zur Anzeige der Spielernamen.
     */
    private final List<Label> lblsPlayer;
    /**
     * Bereich für das Spielfeld.
     */
    private final Pane gameField;
    /**
     * Bereich für die geschützten Würfel.
     */
    private final Pane lockedField;
    /**
     * Bereich für die gesicherten Würfel.
     */
    private final Pane securedField;
    /**
     * ImageView zur Anzeige der aktuellen Karte.
     */
    private final ImageView imgViewCurrCard;
    /**
     * Textbereich für die Spielereignisse.
     */
    private final TextArea logArea;

    /**
     * Aktuelle Größe der Würfel.
     */
    private double diceSize;
    /**
     * Breite des Spielfeldes vor der letzten Größenänderung.
     */
    private double previousWidth;
    /**
     * Höhe des Spielfeldes vor der letzten Größenänderung.
     */
    private double previousHeight;
    /**
     * Standardstil für das Spielfeld.
     */
    private final String gameFieldDefaultStyle;

    /**
     * Zufallsgenerator.
     */
    private final Random random;

    /**
     * Konstante Größe für gesperrte Würfel.
     */
    private final static int LOCKED_DICE_SIZE = 30;

    /**
     * Event-Handler, der Aktionen beim Anklicken eines Würfels definiert.
     */
    EventHandler<MouseEvent> diceOnClicked;

    /**
     * Maximale Anzahl der Würfel im Spiel.
     */
    private static final int MAX_DICE_COUNT = 8;

    /**
     * Maximale Rotation eines Würfels auf dem Spielfeld.
     */
    private static final double MAX_DICE_ROTATION = 90.0;
    /**
     * Index des Buttons zur Auswertung eines Wurfs.
     */
    private static final int EVALUATE_BUTTON_INDEX = 1;
    /**
     * Index des Buttons zum Würfeln.
     */
    private static final int ROLL_BUTTON_INDEX = 0;
    /**
     * Standardgröße der Würfel.
     */
    private static final double DEFAULT_DICE_SIZE = 40.00;

    /**
     * Farbe für das Betreten der Totenkopfinsel.
     */
    private static final String ENTER_SKULL_ISLAND_COLOR = "red";
    /**
     * Farbe für das Verlassen der Totenkopfinsel.
     */
    private static final String EXIT_SKULL_ISLAND_COLOR = "orange";

    /**
     * Hilfsklasse zur Berechnung der Würfelpositionen.
     */
    private final DicePositioner dicePositioner;

    /**
     * Hilfsklasse für visuelle Effekte im Spiel.
     */
    private final GameEffects gameEffects;

    /**
     * Konstruktor der JavaFXGUI-Klasse. Initialisiert alle benötigten Komponenten der Oberfläche,
     * die von der Spiel-Logik aktualisiert werden müssen, sowie Event-Handler für Interaktionen.
     * Zudem werden Größenänderungs-Listener hinzugefügt, um die Anzeige der Würfel dynamisch
     * an die Fenstergröße anzupassen.
     *
     * @param btns            Buttons des Spielfelds, die Aktionen wie Würfeln oder Auswerten auslösen.
     * @param lblsPlayer      Liste der Label-Elemente zur Anzeige der Spielernamen.
     * @param gameField       Pane für das Hauptspielfeld, auf dem die Würfel platziert werden.
     * @param lockedField     Pane für das Feld der geschützten Würfel.
     * @param securedField    Pane für das Feld der gesicherten Würfel.
     * @param imgViewCurrCard ImageView zur Anzeige der aktuellen Karte.
     * @param lblCard         Label zur Anzeige des aktuellen Kartentyps.
     * @param infoBox         TextArea für allgemeine Spielinformationen und Anweisungen.
     * @param logArea         TextArea für die Protokollierung von Spielereignissen.
     * @param diceOnClicked   EventHandler, der die Aktionen beim Anklicken eines Würfels definiert.
     */
    public JavaFXGUI(ArrayList<Button> btns, List<Label> lblsPlayer, Pane gameField,
            Pane lockedField, Pane securedField, ImageView imgViewCurrCard, Label lblCard,
            TextArea infoBox, TextArea logArea, EventHandler<MouseEvent> diceOnClicked) {
        this.diceOnClicked = diceOnClicked;
        this.btns = btns;
        this.lblsPlayer = lblsPlayer;
        this.gameField = gameField;
        this.lockedField = lockedField;
        this.securedField = securedField;
        this.imgViewCurrCard = imgViewCurrCard;
        this.lblCard = lblCard;
        this.logArea = logArea;
        this.infoBox = infoBox;
        this.diceSize = DEFAULT_DICE_SIZE;
        this.gameFieldDefaultStyle = gameField.getStyle();
        this.random = new Random();
        this.dicePositioner = new DicePositioner();
        this.gameEffects = new GameEffects(gameField.getStyle());
        //Ursprüngliche Fenstergröße merken, um später
        //die Vergrößerung auf die Würfel zu übertragen.
        previousWidth = gameField.getWidth();
        previousHeight = gameField.getHeight();
        //Listener für Größenänderungen hinzufügen.
        addResizeListeners(gameField);
        //ImageViews generieren.
        generateImgViews();

    }

    /**
     * Erstellt eine Liste von ImageViews für die Würfel und setzt Event-Handler für Klicks.
     * Jeder Würfel erhält eine eindeutige ID.
     */
    private void generateImgViews() {
        this.imageViews = new ArrayList<>();
        for (int i = 0; i < MAX_DICE_COUNT; i++) {
            ImageView imgView = new ImageView();
            imgView.setId(String.valueOf(i));
            imgView.setOnMouseClicked(diceOnClicked);
            this.imageViews.add(imgView);
        }

    }

    /**
     * Wendet den InnerShadow Effekt auf die aktuelle Karte an,
     * falls die Karte Schatzkiste ist.
     *
     * @param isTreasureCard gibt an, ob die aktuelle Karte Schatzkiste ist.
     */
    private void applyCardEffects(boolean isTreasureCard) {
        if (isTreasureCard) {
            //Bei Schatzkiste Animation.
            gameEffects.applyInnerShadowAnimation(imgViewCurrCard);
        } else {
            //Sonst keine Effekte.
            imgViewCurrCard.setEffect(null);
        }
    }

    /**
     * Gibt Informationen zur Orientierung basierend auf der übergebenen Karte zurück.
     *
     * @param currCard übergebener Kartentyp.
     * @return Informationen zum Kartentyp.
     */
    private String getCardHints(CardType currCard) {
        return GameText.getHintes(currCard);
    }

    /**
     * Bewegt einen Würfel von einem Feld in ein anderes Feld.
     *
     * @param diceIdx Index des Würfels
     * @param source  Pane, in der sich der Würfel gerade befindet
     * @param target  Pane, wo der würfel hinbewegt werden muss
     */
    private void moveDice(int diceIdx, Pane source, Pane target) {
        ImageView clickedDice = imageViews.get(diceIdx);
        source.getChildren().remove(clickedDice);
        setDicePositionInField(target, clickedDice);
        target.getChildren().add(clickedDice);
    }

    /**
     * Platziert einen Würfel an einer zufälligen, freien Position im Spielfeld.
     *
     * @param pane Das Pane, in dem der Würfel platziert werden soll.
     * @param dice Das ImageView des Würfels.
     */
    private void setDicePositionInField(Pane pane, ImageView dice) {
        double[] pos;

        if (pane == gameField) {
            pos = dicePositioner.findDicePosInGameField(gameField, diceSize);
            dice.setRotate(random.nextDouble() * MAX_DICE_ROTATION);
            resizeDice(dice, diceSize);
        } else {
            dice.setRotate(0);
            resizeDice(dice, LOCKED_DICE_SIZE);
            if (pane == lockedField) {
                pos = dicePositioner.findDicePosInLockedField(lockedField);
            } else {
                pos = dicePositioner.findDicePosInSecuredField(securedField, imgViewCurrCard);
            }
        }

        dice.setLayoutX(pos[0]);
        dice.setLayoutY(pos[1]);

    }

    /**
     * Fügt Listener hinzu, um auf Änderungen der Pane-Größe zu reagieren.
     * Dadurch werden die Würfel automatisch skaliert und neu positioniert.
     *
     * @param gameField Das Pane-Element, dessen Größenänderung überwacht wird.
     */
    private void addResizeListeners(Pane gameField) {
        gameField.widthProperty()
                .addListener((obs, oldVal, newVal) -> resizeAndShiftDice(gameField));
        gameField.heightProperty()
                .addListener((obs, oldVal, newVal) -> resizeAndShiftDice(gameField));
    }

    /**
     * Passt die Größe und Position der Würfel proportional zur neuen Pane-Größe an.
     * Verhindert Überlappungen und hält die Würfel innerhalb der Pane-Grenzen.
     *
     * @param gameField Das Pane, in dem die Würfel repositioniert werden.
     */
    private void resizeAndShiftDice(Pane gameField) {
        double newWidth = gameField.getWidth();
        double newHeight = gameField.getHeight();
        //Würfelgröße berechnen.
        updateDiceSize(newWidth, newHeight);

        List<ImageView> diceList = getDiceList(gameField);
        //Würfel verschieben.
        for (ImageView dice : diceList) {
            repositionDice(dice, newWidth, newHeight, diceList);
        }

        updatePreviousSize(newWidth, newHeight);
    }

    /**
     * Berechnet die Würfelgröße basierend auf der kleineren Dimension des Spielfelds.
     * Die Größe bleibt zwischen 30 und 50 Pixel.
     *
     * @param newWidth  Die neue Breite des Spielfelds.
     * @param newHeight Die neue Höhe des Spielfelds.
     */
    private void updateDiceSize(double newWidth, double newHeight) {
        //10% der kleineren Dimension
        double baseSize = Math.min(newWidth, newHeight) * 0.10;
        //Mindestens 30, maximal 50
        diceSize = Math.max(30, Math.min(baseSize, 50));
    }

    /**
     * Gibt alle Würfel innerhalb des gegebenen Pane als Liste zurück.
     *
     * @param pane Das Pane, aus dem die Würfel geholt werden.
     * @return Liste der Würfel (ImageViews) im Pane.
     */
    private List<ImageView> getDiceList(Pane pane) {
        return pane.getChildren().stream().map(node -> (ImageView) node).toList();
    }

    /**
     * Passt Größe und Position eines Würfels an, ohne Kollisionen mit anderen zu verursachen.
     *
     * @param dice      Der Würfel, der angepasst wird.
     * @param newWidth  Die neue Breite des Spielfelds.
     * @param newHeight Die neue Höhe des Spielfelds.
     * @param diceList  Liste aller Würfel im Spielfeld.
     */
    private void repositionDice(ImageView dice, double newWidth, double newHeight,
            List<ImageView> diceList) {
        //Mindestabstand zwischen Würfeln
        double minDistance = diceSize * 1.1;
        //Abstand zum Rand des Spielfelds
        double padding = 5;
        //Verhältnis der neuen Größe zur vorherigen Größe berechnen
        double xRatio = newWidth / previousWidth;
        double yRatio = newHeight / previousHeight;

        resizeDice(dice, diceSize);
        //Neue verschobene Position berechnen.
        double newX = adjustWithinBounds(dice.getLayoutX() * xRatio, padding, newWidth);
        double newY = adjustWithinBounds(dice.getLayoutY() * yRatio, padding, newHeight);
        //Bei Überlappung eine neue Position suchen.
        if (isOverlapping(newX, newY, dice, diceList, minDistance)) {
            double[] adjustedPos = dicePositioner.findDicePosInGameField(gameField, diceSize);
            newX = adjustedPos[0];
            newY = adjustedPos[1];
        }
        //Position setzen.
        dice.setLayoutX(newX);
        dice.setLayoutY(newY);
    }

    /**
     * Prüft, ob der Würfel an der angegebenen Position mit anderen kollidiert.
     *
     * @param x           Die X-Koordinate der neuen Position.
     * @param y           Die Y-Koordinate der neuen Position.
     * @param dice        Der zu überprüfende Würfel.
     * @param diceList    Liste aller Würfel im Spielfeld.
     * @param minDistance Der minimale Abstand zwischen zwei Würfeln.
     * @return true, wenn eine Überlappung vorliegt, sonst false.
     */
    private boolean isOverlapping(double x, double y, ImageView dice, List<ImageView> diceList,
            double minDistance) {
        return diceList.stream().filter(other -> other != dice).anyMatch(other ->
                dicePositioner.calculateEuclideanDistance(x, y, other.getLayoutX(),
                        other.getLayoutY()) < minDistance);
    }

    /**
     * Begrenzung einer Koordinate innerhalb der gültigen Spielfeldgrenzen.
     *
     * @param value   Die ursprüngliche Koordinate.
     * @param padding Der Mindestabstand zum Rand.
     * @param max     Die maximale erlaubte Koordinate.
     * @return Die korrigierte Koordinate innerhalb der erlaubten Grenzen.
     */
    private double adjustWithinBounds(double value, double padding, double max) {
        //Sicherstellen, dass die Koordinaten innerhalb der Spielfeldgrenzen liegt.
        return Math.min(Math.max(value, padding), max - diceSize - padding);
    }

    /**
     * Speichert die aktuelle Spielfeldgröße zur späteren Skalierung.
     *
     * @param newWidth  Die aktuelle Breite des Spielfelds.
     * @param newHeight Die aktuelle Höhe des Spielfelds.
     */
    private void updatePreviousSize(double newWidth, double newHeight) {
        previousWidth = newWidth;
        previousHeight = newHeight;
    }

    /**
     * Setzt die Größe eines Würfels.
     *
     * @param dice     Das ImageView des Würfels.
     * @param diceSize Die neue Größe.
     */
    private void resizeDice(ImageView dice, double diceSize) {
        dice.setFitHeight(diceSize);
        dice.setFitWidth(diceSize);
    }

    /**
     * Erstellt eine Abfrage zu einem neuen Spiel.
     */
    private void askForNewGame() {
        //Alert erstellen.
        if (AlertFactory.askForNewGame()) {
            //Wenn Ja,
            switchToNewGameView();
        }
        //Wenn Nein. Abbrechen und Stage schließen.
        Stage currStage = (Stage) gameField.getScene().getWindow();
        currStage.close();
    }

    /**
     * Wechselt die Ansicht zu einer neuen Szene mit der Spieler Erfassung.
     */
    private void switchToNewGameView() {
        Parent root = ResourceLoader.loadFXML(ResourceLoader.NEW_GAME_VIEW_PATH);
        Stage stage = new Stage();
        stage.setTitle(GameText.TITLE_NEW_GAME.getText());
        stage.setScene(new Scene(root, NEW_GAME.width, NEW_GAME.height));
        stage.show();
    }

    @Override public void setCurrentPlayer(int idx) {
        //Aktuellen Spieler rot markieren, den Rest schwarz.
        lblsPlayer.forEach(
                label -> label.setTextFill(label != lblsPlayer.get(idx) ? Color.BLACK : Color.RED));
    }

    @Override public void activateSkullIslandMode() {
        setEvaluateBtnDisabled(true);
        gameEffects.highlightField(ENTER_SKULL_ISLAND_COLOR, gameField);
    }

    @Override public void exitSkullIslandMode() {
        btns.forEach(btn -> btn.setDisable(true));
        gameEffects.highlightField(EXIT_SKULL_ISLAND_COLOR, gameField);
    }

    @Override public void blinkGameField() {
        gameEffects.applyBlinkEffect(gameField);
    }

    @Override public void clearGameField() {
        //Skulls werden nicht entfernt.
        gameField.getChildren().removeAll(
                gameField.getChildren().stream().filter(e -> e.getEffect() == null).toList());
    }

    @Override public void clearAllFields() {
        ArrayList<Pane> allFields = new ArrayList<>(List.of(gameField, lockedField, securedField));
        allFields.forEach(field -> field.getChildren().removeAll(imageViews));

    }

    @Override public void resetEffects() {
        gameField.setStyle(gameFieldDefaultStyle);
    }

    @Override public void setCurrCard(CardType card) {
        imgViewCurrCard.setImage(ResourceLoader.loadCardImage(card));
        lblCard.setText(GameText.getCardLabel(card));
        infoBoxSetText(getCardHints(card));
        applyCardEffects(card == CardType.TREASUREISLAND);
    }

    @Override public void updateDice(int diceIdx, DiceType newType) {
        //Neues Bild laden und setzen.
        Image img = ResourceLoader.loadDiceImage(newType);
        ImageView imgVw = imageViews.get(diceIdx);
        imgVw.setImage(img);
        imgVw.setEffect(null);

    }

    @Override public void moveDiceToGameField(int diceIdx) {
        moveDice(diceIdx, lockedField, gameField);
    }

    @Override public void moveDiceToSecuredField(int diceIdx) {
        moveDice(diceIdx, gameField, securedField);
    }

    @Override public void moveDiceToLockedField(int diceIdx) {
        moveDice(diceIdx, gameField, lockedField);

    }

    @Override public void infoBoxSetText(String text) {
        this.infoBox.setText(text);
    }

    @Override public void displayAllRolledDices(Map<Integer, DiceType> rolledDices) {
        //Alle gewürfelten Seiten
        rolledDices.keySet().forEach(idx -> {
            //Passendes ImageView ermitteln.
            DiceType newDiceType = rolledDices.get(idx);
            ImageView dice = imageViews.get(idx);
            //Neuen Würfeltyp setzen.
            dice.setImage(ResourceLoader.loadDiceImage(newDiceType));
            //Effekte entfernen.
            dice.setEffect(null);
            //Finde eine Position für den Würfel im GameField.
            //Setzt die X und Y Koordinaten.
            setDicePositionInField(gameField, dice);
            gameField.getChildren().add(dice);

        });

    }

    @Override public void markSkulls(int[] skulls, Color c) {
        for (int idx : skulls) {
            ImageView skullDice = imageViews.get(idx);
            gameEffects.applySkullEffect(skullDice, c);
        }

    }

    @Override public void updatePlayers(ArrayList<Player> players) {
        for (int i = 0; i < players.size(); i++) {
            Label l = lblsPlayer.get(i);
            l.setText(players.get(i).toString());
            l.setVisible(true);
        }

    }

    @Override public void rollSkull(int skullIdx) {
        moveDice(skullIdx, gameField, gameField);
    }

    @Override public void setButtonsDisabled(boolean b) {
        btns.forEach(btn -> btn.setDisable(b));
    }

    @Override public void setEvaluateBtnDisabled(boolean b) {
        btns.get(EVALUATE_BUTTON_INDEX).setDisable(b);
    }

    @Override public void setRollBtnDisabled(boolean b) {
        btns.get(ROLL_BUTTON_INDEX).setDisable(b);
    }

    @Override public void appendLogEntry(String message) {
        logArea.appendText(message + "\n");
    }

    @Override public void resetLog() {
        logArea.clear();
    }

    @Override public void close() {
        // Schließe das aktuelle Fenster (NewGame)
        Stage userInterfaceStage = (Stage) gameField.getScene().getWindow();
        userInterfaceStage.close();
    }

    @Override public void announceMagicWinner(String winner) {
        AlertFactory.announceMagicWinner(winner);
        askForNewGame();
    }

    @Override public void announceWinner(String winner, Integer points) {
        AlertFactory.announceWinner(winner, points);
        askForNewGame();
    }

    @Override public void displayError(Error error) {
        AlertFactory.displayError(error);
    }

    @Override public void alertDiceMinimum() {
        AlertFactory.showDiceMinimumAlert();
    }

}
