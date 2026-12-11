package gui.utils;

import gui.constants.GameText;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import logic.cards.CardType;
import logic.dice.DiceType;
import logic.errors.Error;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static gui.constants.WindowSize.GAME;

/**
 * Hilfsklasse zum Laden von Spielressourcen (Bilder, Dateien, Pfade).
 *
 * @author Dalshad Ahmad.
 */
public class ResourceLoader {

    /**
     * Viewpfade. Für Controller zugänglich.
     */
    public static final String NEW_GAME_VIEW_PATH = "/gui/NewGameView.fxml";
    public static final String USER_INTERFACE_PATH = "/gui/UserInterface.fxml";
    public static final String MAIN_MENU_VIEW_PATH = "/gui/MainMenuView.fxml";

    /**
     * Wiki Link.
     */
    private static final String PIRATE_WIKI_URL = "https://de.wikipedia.org/wiki/Piraten_kapern";

    /**
     * Bilderpfade.
     */
    private static final String DICE_IMAGE_PATH = "/images/dice/";
    private static final String CARD_IMAGE_PATH = "/images/cards/";
    /**
     * JSON-Dateiendung.
     */
    private static final String JSON_FILE_EXTENSION = "*.json";

    /**
     * Zuordnung von Würfeltypen zu ihren Bilddateien.
     */
    private static final Map<DiceType, String> diceTypeImages = new HashMap<>(
            Map.of(DiceType.SKULL, "DiceSkull.png", DiceType.PARROT, "DiceParrot.png",
                    DiceType.DIAMOND, "DiceDiamond.png", DiceType.GOLDCOIN, "DiceGoldCoin.png",
                    DiceType.SABER, "DiceSaber.png", DiceType.MONKEY, "DiceMonkey.png"));

    /**
     * Zuordnung von Kartentypen zu ihren Bilddateien.
     */
    private static final Map<CardType, String> cardTypeImages = new HashMap<>(
            Map.ofEntries(Map.entry(CardType.DIAMOND, "CardDiamond.jpg"),
                    Map.entry(CardType.GOLDCOIN, "CardGoldCoin.jpg"),
                    Map.entry(CardType.GUARDIAN, "CardGuardian.jpg"),
                    Map.entry(CardType.SKULL1, "CardSkull1.jpg"),
                    Map.entry(CardType.SKULL2, "CardSkull2.jpg"),
                    Map.entry(CardType.PIRATE, "CardPirate.jpg"),
                    Map.entry(CardType.PIRATESHIP2, "CardPirateShip2.jpg"),
                    Map.entry(CardType.PIRATESHIP3, "CardPirateShip3.jpg"),
                    Map.entry(CardType.PIRATESHIP4, "CardPirateShip4.jpg"),
                    Map.entry(CardType.ANIMALS, "CardAnimals.jpg"),
                    Map.entry(CardType.TREASUREISLAND, "CardTreasureIsland.jpg")));

    /**
     * Lädt das Bild einer Karte basierend auf ihrem Typ.
     *
     * @param cardType Der Kartentyp, für den das Bild geladen wird.
     * @return Das entsprechende Bild als Image-Objekt.
     */
    public static Image loadCardImage(CardType cardType) {
        return loadImage(CARD_IMAGE_PATH + cardTypeImages.get(cardType));
    }

    /**
     * Lädt das Bild eines Würfels basierend auf seinem Typ.
     *
     * @param type Der Würfeltyp, für den das Bild geladen wird.
     * @return Das entsprechende Bild als Image-Objekt.
     */
    public static Image loadDiceImage(DiceType type) {
        return loadImage(DICE_IMAGE_PATH + diceTypeImages.get(type));
    }

    /**
     * Lädt ein Bild basierend auf dem angegebenen Pfad.
     *
     * @param path Der Pfad zur Bilddatei.
     * @return Das geladene Bild als Image-Objekt.
     */
    private static Image loadImage(String path) {
        return new Image(String.valueOf(ResourceLoader.class.getResource(path)));
    }

    /**
     * Öffnet einen Datei-Dialog zum Laden einer JSON-Datei.
     */
    private static File openFileChooser(String title) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(title);
        fileChooser.getExtensionFilters()
                .add(new FileChooser.ExtensionFilter("JSON-Dateien", JSON_FILE_EXTENSION));
        return fileChooser.showOpenDialog(null);
    }

    /**
     * Öffnet einen Datei-Lade-Dialog zum Laden einer JSON-Datei.
     */
    public static File openFileLoader() {
        return openFileChooser(GameText.FILE_DIALOG_LOAD.getText());
    }

    /**
     * Öffnet einen Datei-Speicher-Dialog zum Speichern eines Spielstandes.
     */
    public static File openFileSaver() {
        return openFileChooser(GameText.FILE_DIALOG_SAVE.getText());

    }

    /**
     * Lädt die übergebene FXML Datei.
     *
     * @param path Pfad zur Datei.
     * @return FXML Layout als Parent.
     */
    public static Parent loadFXML(String path) {
        FXMLLoader loader = new FXMLLoader(ResourceLoader.class.getResource(path));
        try {
            return loader.load();
        } catch (IOException e) {
            AlertFactory.displayError(Error.FXML_LOAD_ERROR);
        }
        return null;
    }

    /**
     * Lädt die Wikipedia-Seite
     *
     * @return Stage Wikipedia-Seite als Fenster.
     */
    public static Stage loadWiki() {
        WebView webView = new WebView();
        WebEngine webEngine = webView.getEngine();
        //WIKI Seite laden
        webEngine.load(PIRATE_WIKI_URL);
        //Wiki-Fenster erstellen
        Stage stage = new Stage();
        stage.setTitle(GameText.TITLE_WIKIPEDIA.getText());
        Scene scene = new Scene(new StackPane(webView), GAME.width, GAME.height);
        stage.setScene(scene);
        return stage;
    }
}
