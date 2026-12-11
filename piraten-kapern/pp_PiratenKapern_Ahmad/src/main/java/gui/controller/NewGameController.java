package gui.controller;

import gui.constants.GameText;
import gui.utils.AlertFactory;
import gui.utils.ResourceLoader;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import logic.errors.Error;
import logic.state.GameStateValidator;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static gui.constants.WindowSize.GAME;

/**
 * Steuert die Ansicht zur Erstellung eines neuen Spiels.
 * Ermöglicht das Eingeben von Spielernamen und das Starten des Spiels.
 *
 * @author Dalshad Ahmad.
 */

public class NewGameController {

    /**
     * Button für das Starten des Spiels.
     */
    @FXML private Button btnStart;
    /**
     * Button zum Beenden der Spielereingabe.
     */
    @FXML private Button btnCancel;
    /**
     * Hauptfenster.
     */
    @FXML private AnchorPane pnField;
    /**
     * Hintergrundbild.
     */
    @FXML private ImageView imgVwField;
    /**
     * Eingabefelder der Spielernamen.
     */
    @FXML private TextField nameField1;
    @FXML private TextField nameField2;
    @FXML private TextField nameField3;
    @FXML private TextField nameField4;
    /**
     * Alle Eingabefelder.
     */
    private ArrayList<TextField> nameFields;
    /**
     * CheckBox zum Einfügen/Entfernen von Spielern.
     */
    @FXML private CheckBox checkBox3;
    @FXML private CheckBox checkBox4;

    /**
     * Initialisiert die Ansicht für das neue Spiel.
     * Setzt das Hintergrundbild, passt dessen Größe an und bindet die Textfelder an die Checkboxen.
     */
    @FXML public void initialize() {

        imgVwField.setImage(new Image(String.valueOf(getClass().getResource("/images/Background.jpg"))));
        imgVwField.setPreserveRatio(false);
        imgVwField.setSmooth(true);
        //Bindings.
        //Hintergrundbild.
        imgVwField.fitWidthProperty().bind(pnField.widthProperty());
        imgVwField.fitHeightProperty().bind(pnField.heightProperty());
        //Checkbox & Textfelder - Verhalten.
        setupCheckboxBinding(checkBox3, nameField3);
        setupCheckboxBinding(checkBox4, nameField4);
        this.nameFields = new ArrayList<>(List.of(nameField1, nameField2, nameField3, nameField4));

    }

    /**
     * Bindet eine CheckBox an ein zugehöriges TextField, deaktiviert es und leert es bei Deaktivierung.
     *
     * @param checkBox  die CheckBox.
     * @param textField Texteingabefeld.
     */
    private void setupCheckboxBinding(CheckBox checkBox, TextField textField) {
        textField.disableProperty().bind(checkBox.selectedProperty().not());
        checkBox.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
            if (!isSelected) {
                textField.clear();
            }
        });
    }

    /**
     * Startet ein neues Spiel mit den eingegebenen Spielernamen.
     * Wechselt zur Spielansicht und übergibt die Spielernamen an den UserInterfaceController.
     */
    @FXML private void btnStartOnClick() throws IOException {
        //Spielernamen holen.
        ArrayList<String> players =
                nameFields.stream().map(TextInputControl::getText).filter(text -> !text.isEmpty())
                        .collect(Collectors.toCollection(ArrayList::new));

        Error error = GameStateValidator.validatePlayer(players);
        if (error != Error.NONE) {
            AlertFactory.displayError(error);
            return;
        }

        //Aktuelles Fenster schließen.
        Stage newGameStage = (Stage) btnStart.getScene().getWindow();
        newGameStage.close();

        FXMLLoader loader =
                new FXMLLoader(getClass().getResource(ResourceLoader.USER_INTERFACE_PATH));
        Parent root = loader.load();

        //Controller initialisieren.
        UserInterfaceController userInterfaceController = loader.getController();
        userInterfaceController.initialize(players);

        //Neues Fenster erstellen & anzeigen.
        Stage userInterfaceStage = new Stage();
        userInterfaceStage.setTitle(GameText.GAME_TITLE.getText());
        userInterfaceStage.setScene(new Scene(root, GAME.width, GAME.height));
        userInterfaceStage.setMinWidth(GAME.width);
        userInterfaceStage.setMinHeight(GAME.height);
        userInterfaceStage.show();
    }

    /**
     * Bricht die Erstellung eines neuen Spiels ab und schließt das aktuelle Fenster.
     */
    @FXML private void btnCancelOnClick() {
        Stage newGameStage = (Stage) btnCancel.getScene().getWindow();
        newGameStage.close();
    }

}
