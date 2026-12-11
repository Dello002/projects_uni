package gui.utils;

import javafx.scene.Node;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

import java.util.Random;

/**
 * Verantwortlich für die Berechnung der Würfelpositionen in verschiedenen Bereichen des Spielfelds.
 *
 * @author Dalshad Ahmad.
 */
public class DicePositioner {

    /**
     * Zufallsgenerator.
     */
    private final Random random = new Random();

    /**
     * Standardgröße für gesperrte Würfel.
     */
    private static final int LOCKED_DICE_SIZE = 30;

    /**
     * Abstand zwischen gesperrten Würfeln.
     */
    private static final int DICE_SPACING_LOCKED = 10;

    /**
     * Abstand zwischen gesicherten Würfeln.
     */
    private static final int DICE_SPACING_SECURED = 5;

    /**
     * Maximale Anzahl an Spalten im gesperrten Bereich.
     */
    private static final int MAX_COLUMNS_LOCKED = 4;

    /**
     * Maximale Anzahl an Spalten im gesicherten Bereich.
     */
    private static final int MAX_COLUMNS_SECURED = 3;

    /**
     * Mindestabstand zwischen Würfeln, um Überlappungen zu vermeiden.
     */
    private static final int MIN_DISTANCE = 60;

    /**
     * Berechnet eine zufällige, gültige Position für einen Würfel im Spielfeld.
     * Die Methode bestimmt eine zufällige Position innerhalb des Spielfelds,
     * wobei sichergestellt wird, dass der Würfel innerhalb der Spielfeldgrenzen bleibt
     * und nicht zu nah an anderen bereits platzierten Würfeln liegt.
     *
     * @return Ein Array mit zwei Werten: [x, y] – die berechneten Koordinaten der Position.
     */

    public double[] findDicePosInGameField(Pane gameField, double diceSize) {
        double x = 0, y = 0;
        boolean positionIsValid = false;
        while (!positionIsValid) {
            diceSize *= 1.1;
            //Zufällige Position innerhalb der Fläche berechnen.
            x = random.nextDouble() * (gameField.getWidth() - diceSize);
            y = random.nextDouble() * (gameField.getHeight() - diceSize);

            //Grenzen überprüfen.
            x = Math.min(Math.max(x, diceSize), gameField.getWidth() - diceSize);
            y = Math.min(Math.max(y, diceSize), gameField.getHeight() - diceSize);

            //Startannahme: Position ist gültig.
            positionIsValid = true;

            //Überprüfen, ob die neue Position mit bestehenden Würfeln überlappt.
            for (Node node : gameField.getChildren()) {
                ImageView existingDice = (ImageView) node;
                double distance = calculateEuclideanDistance(x, y, existingDice.getLayoutX(),
                        existingDice.getLayoutY());

                //Wenn der Abstand zu klein ist, setze die Position als ungültig.
                if (distance < MIN_DISTANCE) {
                    positionIsValid = false;
                    break;
                }

            }
        }

        return new double[] { x, y };
    }

    /**
     * Berechnet den euklidischen Abstand zwischen zwei Punkten.
     *
     * @param x1 Die x-Koordinate des ersten Punktes.
     * @param y1 Die y-Koordinate des ersten Punktes.
     * @param x2 Die x-Koordinate des zweiten Punktes.
     * @param y2 Die y-Koordinate des zweiten Punktes.
     * @return Der euklidische Abstand zwischen den beiden Punkten.
     */
    public double calculateEuclideanDistance(double x1, double y1, double x2, double y2) {
        return Math.sqrt(Math.pow(x1 - x2, 2) + Math.pow(y1 - y2, 2));
    }

    /**
     * Berechnet eine systematische Position für einen Würfel im gesicherten Bereich.
     *
     * @param securedField Das Pane, in dem der Würfel positioniert wird.
     * @param imgView      Die Karte, auf der der Würfel liegt.
     * @return Die berechnete Position als [x, y] Koordinaten.
     */
    public double[] findDicePosInSecuredField(Pane securedField, ImageView imgView) {
        return findSystematicPos(securedField, imgView.getFitWidth(), imgView.getFitHeight(),
                MAX_COLUMNS_SECURED, DICE_SPACING_SECURED);
    }

    /**
     * Berechnet eine systematische Position für einen Würfel im geschützten Bereich.
     *
     * @param lockedField Das Pane, in dem der Würfel positioniert wird.
     * @return Die berechnete Position als [x, y] Koordinaten.
     */
    public double[] findDicePosInLockedField(Pane lockedField) {
        return findSystematicPos(lockedField, lockedField.getWidth(), lockedField.getHeight(),
                MAX_COLUMNS_LOCKED, DICE_SPACING_LOCKED);
    }

    /**
     * Findet eine systematische Position für einen Würfel basierend auf Zeilen- und Spaltenprinzip.
     *
     * @param pane       Das Pane, in dem der Würfel positioniert wird.
     * @param width      Die verfügbare Breite.
     * @param height     Die verfügbare Höhe.
     * @param maxColumns Maximale Anzahl an Spalten.
     * @param cellSize   Größe einer Zelle inkl. Würfelgröße und Abstand.
     * @return Die berechnete Position als [x, y] Koordinaten.
     */
    private double[] findSystematicPos(Pane pane, double width, double height, int maxColumns,
            double cellSize) {
        //Zellgröße.
        cellSize += LOCKED_DICE_SIZE;
        //Linker Rand
        double xOffset = width / 10;
        //Oberer Rand
        double yOffset = height / 4;

        //Erste freie Position suchen.
        //Zeilen & Spalten durchlaufen.
        for (int row = 0; ; row++) {
            for (int column = 0; column < maxColumns; column++) {
                double x = column * cellSize + xOffset;
                double y = row * cellSize + yOffset;

                // Prüfen, ob die Position bereits belegt ist.
                boolean positionOccupied = pane.getChildren().stream().map(node -> (ImageView) node)
                        .anyMatch(img -> img.getLayoutX() == x && img.getLayoutY() == y);

                if (!positionOccupied) {
                    //Freie Position gefunden.
                    return new double[] { x, y };
                }
            }
        }
    }

}
