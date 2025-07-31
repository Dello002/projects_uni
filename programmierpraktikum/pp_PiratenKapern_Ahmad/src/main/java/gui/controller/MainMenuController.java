package gui.controller;

import gui.constants.GameText;
import gui.utils.GameEffects;
import gui.utils.ResourceLoader;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static gui.constants.WindowSize.GAME;
import static gui.constants.WindowSize.NEW_GAME;

/**
 * Steuert das Hauptmenü des Spiels.
 * Ermöglicht das Starten eines neuen Spiels, das Laden eines Spielstands und den Zugriff auf Wikipedia Seite.
 *
 * @author Dalshad Ahmad.
 */
public class MainMenuController {

    /**
     * Hauptfenster.
     */
    @FXML private AnchorPane pnField;
    /**
     * Hintergrundbild.
     */
    @FXML private ImageView imgVwField;
    /**
     * Button zum Laden eines Spiels.
     */
    @FXML private Button btnLoad;
    /**
     * Button zum Starten eines neuen Spiels.
     */
    @FXML private Button btnNewGame;
    /**
     * Button zur Tutorial-Anzeige.
     */
    @FXML private Button btnTutorial;

    /**
     * Initialisiert das Hauptmenü.
     * Setzt den Hintergrund, wendet Hover-Effekte auf die Buttons an und bindet das Hintergrundbild an die Fenstergröße.
     */

    @FXML public void initialize() {
        //Alle Kontrollbuttons.
        ArrayList<Button> btns = new ArrayList<>(List.of(btnNewGame, btnLoad, btnTutorial));
        GameEffects.applyButtonHoverEffects(btns);
        imgVwField.setImage(
                new Image(String.valueOf(getClass().getResource("/images/Background.jpg"))));
        imgVwField.setFitWidth(pnField.getWidth());
        imgVwField.setFitHeight(pnField.getHeight());
        imgVwField.setPreserveRatio(false);
        imgVwField.setSmooth(true);

        //Bindings.
        imgVwField.fitWidthProperty().bind(pnField.widthProperty());
        imgVwField.fitHeightProperty().bind(pnField.heightProperty());

    }

    /**
     * Öffnet ein neues Fenster für die Spielereingabe und schließt das aktuelle Hauptmenü.
     */
    @FXML private void btnNewGameOnClick() {
        //Aktuelles Fenster schließen.
        Stage mainMenuStage = (Stage) btnNewGame.getScene().getWindow();
        mainMenuStage.close();
        //NewGameView laden.
        Parent root = ResourceLoader.loadFXML(ResourceLoader.NEW_GAME_VIEW_PATH);

        //Stage erstellen & Fenster anzeigen.
        Stage newGameStage = new Stage();
        newGameStage.setTitle(GameText.TITLE_NEW_GAME.getText());
        newGameStage.setScene(new Scene(root, NEW_GAME.width, NEW_GAME.height));
        newGameStage.show();
    }

    /**
     * Öffnet einen Datei-Dialog zum Laden eines Spielstands und startet das Spiel,
     * falls eine Datei ausgewählt wird.
     */
    @FXML private void btnLoadOnClick() {

        try {
            //Dateiauswahl.
            File file = ResourceLoader.openFileLoader();
            if (file != null) {

                Stage mainMenuStage = (Stage) btnLoad.getScene().getWindow();
                mainMenuStage.close();

                FXMLLoader loader =
                        new FXMLLoader(getClass().getResource(ResourceLoader.USER_INTERFACE_PATH));
                Parent root = loader.load();

                //Controller holen & initialisieren.
                UserInterfaceController userInterfaceController = loader.getController();
                userInterfaceController.initialize(file);

                //Neues Fenster für die UserInterface-Ansicht.
                Stage userInterfaceStage = new Stage();
                userInterfaceStage.setTitle(GameText.GAME_TITLE.getText());
                userInterfaceStage.setScene(new Scene(root));
                userInterfaceStage.setMinWidth(GAME.width);
                userInterfaceStage.setMinHeight(GAME.height);

                userInterfaceStage.show();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Öffnet ein neues Fenster mit einer eingebetteten WebView-Komponente,
     * die die Wikipedia-Seite zum Spiel lädt.
     */
    @FXML private void btnTutorialOnClick() {
        ResourceLoader.loadWiki().show();
    }

}
