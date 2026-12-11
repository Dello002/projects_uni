package gui.main;

import gui.constants.GameText;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

import static gui.constants.WindowSize.NEW_GAME;

/**
 * Startet die JavaFX-Anwendung und initialisiert das Hauptfenster.
 *
 * @author Dalshad Ahmad.
 */
public class ApplicationMain extends Application {

    /**
     * Erstellt und zeigt das Hauptfenster der Anwendung.
     * Setzt die Fenstergröße und den Titel.
     *
     * @param stage Das Hauptfenster der Anwendung.
     * @throws IOException Falls das Laden der FXML-Datei fehlschlägt.
     */
    @Override public void start(Stage stage) throws IOException {

        FXMLLoader fxmlLoader =
                new FXMLLoader(ApplicationMain.class.getResource("/gui/MainMenuView.fxml"));
        Parent root = fxmlLoader.load();

        Scene scene = new Scene(root, NEW_GAME.width, NEW_GAME.height);
        stage.setMinWidth(NEW_GAME.width);
        stage.setMinHeight(NEW_GAME.height);
        stage.setTitle(GameText.TITLE_MAIN_MENU.getText());
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Startet die Anwendung.
     *
     * @param args Kommandozeilenargumente.
     */
    public static void main(String... args) {
        launch(args);
    }
}
