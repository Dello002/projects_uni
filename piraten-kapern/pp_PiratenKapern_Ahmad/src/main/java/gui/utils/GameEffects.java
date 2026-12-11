package gui.utils;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.control.Button;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.InnerShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.util.List;

/**
 * Verwaltet visuelle Effekte für das Spielfeld, wie Animationen und Hervorhebungen.
 *
 * @author Dalshad Ahmad.
 */
public class GameEffects {

    /**
     * Spielfeld style
     */
    private final String gameFieldDefaultStyle;

    /**
     * Totenkopfinsel-Effekte
     */
    private static final String BLINK_COLOR = "-fx-background-color: #ffcccb;";
    private static final double BLINK_ON_DURATION = 0.2;
    private static final double BLINK_OFF_DURATION = 0.4;
    private static final int BLINK_CYCLE_COUNT = 4;
    private static final double RESET_DELAY_SECONDS = 2.0;
    private static final String BORDER_STYLE = "-fx-border-width: 4; -fx-border-radius: 5;";

    /**
     * Schatzkiste Inner-Shadow Animation
     */
    private static final Color INNER_SHADOW_COLOR = Color.rgb(255, 193, 115);
    private static final double SHADOW_WIDTH = 21.0;
    private static final double SHADOW_HEIGHT = 21.0;
    private static final double SHADOW_RADIUS = 10.0;

    private static final double[] CHOKE_VALUES = { 0.1, 0.3, 0.5, 0.7, 0.9 };
    private static final double[] ANIMATION_TIMES = { 0.5, 1, 2, 2.5, 3 };
    private static final BlurType BLUR_TYPE = BlurType.THREE_PASS_BOX;

    /**
     * Totenkopf - Effekt
     */
    private static final double SKULL_DROPSHADOW_SIZE = 21.0;
    private static final double SKULL_DROPSHADOW_RADIUS = 10.0;

    /**
     * Button-Hovering Effekt
     */
    private static final String BUTTON_HOVER_COLOR = "#ae6f2a";
    private static final String BUTTON_BORDER_RADIUS = "40";
    private static final String BUTTON_BORDER_WIDTH = "4";
    private static final String BUTTON_BACKGROUND_COLOR = "#C6C02E";

    private static final String BUTTON_DEFAULT_STYLE =
            "-fx-background-radius: " + BUTTON_BORDER_RADIUS + "; " + "-fx-background-color: "
                    + BUTTON_BACKGROUND_COLOR + ";";

    private static final String BUTTON_HOVER_STYLE =
            "-fx-border-color: " + BUTTON_HOVER_COLOR + "; " + "-fx-border-width: "
                    + BUTTON_BORDER_WIDTH + "; " + "-fx-border-radius: " + BUTTON_BORDER_RADIUS
                    + "; " + BUTTON_DEFAULT_STYLE;

    /**
     * Konstruktor: Erstellt eine Instanz von GameEffects und speichert den Standardstil des Spielfelds.
     *
     * @param gameFieldStyle Der ursprüngliche Stil des Spielfelds.
     */
    public GameEffects(String gameFieldStyle) {
        gameFieldDefaultStyle = gameFieldStyle;
    }

    /**
     * Setzt einen roten Effekt auf Totenkopf-Würfel.
     *
     * @param imageView Der Totenkopfwürfel.
     * @param c         Die Farbe des Effekts.
     */
    public void applySkullEffect(ImageView imageView, Color c) {
        DropShadow dropShadow = new DropShadow();
        dropShadow.setHeight(SKULL_DROPSHADOW_SIZE);
        dropShadow.setWidth(SKULL_DROPSHADOW_RADIUS);
        dropShadow.setRadius(SKULL_DROPSHADOW_RADIUS);
        dropShadow.setBlurType(BLUR_TYPE);
        dropShadow.setColor(c);

        imageView.setEffect(dropShadow);
    }

    /**
     * Hebt das Spielfeld mit einer farbigen Umrandung hervor.
     *
     * @param color Die Farbe der Umrandung (z. B. "red" oder "orange").
     */
    public void highlightField(String color, Pane gameField) {
        //Umrandung rot markieren.
        gameField.setStyle(String.format("-fx-border-color: %s; %s", color, BORDER_STYLE));

        // Nach 2 Sekunden zurücksetzen.
        new Timeline(new KeyFrame(Duration.seconds(RESET_DELAY_SECONDS),
                event -> gameField.setStyle(gameFieldDefaultStyle)
                //Standardstil wiederherstellen.
        )).play();
    }

    public void applyBlinkEffect(Pane gameField) {
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(BLINK_ON_DURATION),
                event -> gameField.setStyle(BLINK_COLOR)),
                new KeyFrame(Duration.seconds(BLINK_OFF_DURATION),
                        event -> gameField.setStyle(gameFieldDefaultStyle))
        );
        //2x mal blinken (Ein/Aus zählt als ein Zyklus).
        timeline.setCycleCount(BLINK_CYCLE_COUNT);
        timeline.play();
    }

    /**
     * Erstellt eine animierte Innenbeleuchtung für die aktuelle Karte.
     * Anwendung bei der Schatzkiste, um hervorzuheben, dass die Würfel auch auf der Karte gesichert werden können
     *
     * @param imgViewCurrCard Das ImageView der aktuellen Karte, auf die der Effekt angewendet wird.
     */

    public void applyInnerShadowAnimation(ImageView imgViewCurrCard) {
        //InnerShadow Effekt für die Schatzinselkarte.
        InnerShadow innerShadow = new InnerShadow();
        innerShadow.setColor(INNER_SHADOW_COLOR);
        innerShadow.setWidth(SHADOW_WIDTH);
        innerShadow.setHeight(SHADOW_HEIGHT);
        innerShadow.setRadius(SHADOW_RADIUS);
        innerShadow.setBlurType(BLUR_TYPE);
        // Initialwert.
        innerShadow.setChoke(0.2);

        //Effekt auf das Imageview anwenden.
        imgViewCurrCard.setEffect(innerShadow);

        //Timeline für die Animation erstellen.
        Timeline timeline = new Timeline();
        for (int i = 0; i < CHOKE_VALUES.length; i++) {
            timeline.getKeyFrames().add(new KeyFrame(Duration.seconds(ANIMATION_TIMES[i]),
                    new KeyValue(innerShadow.chokeProperty(), CHOKE_VALUES[i])));
        }

        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.setAutoReverse(true);

        //Animation starten.
        timeline.play();
    }

    /**
     * Fügt allen Buttons einen Hover-Effekt hinzu.
     * Beim Hovern wird die Umrandung farblich geändert, beim Verlassen zurückgesetzt.
     *
     * @param btns Buttons der Main-Menü.
     */
    public static void applyButtonHoverEffects(List<Button> btns) {
        //Effekt bei allen Buttons setzen.
        btns.forEach(b -> {
            b.setStyle(BUTTON_DEFAULT_STYLE);

            b.setOnMouseEntered(event -> b.setStyle(BUTTON_HOVER_STYLE));
            b.setOnMouseExited(
                    event -> b.setStyle("-fx-border-color: transparent; " + BUTTON_DEFAULT_STYLE));
        });
    }

}
