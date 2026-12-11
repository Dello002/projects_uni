package logic.game;

import gui.constants.GameText;
import logic.cards.CardType;
import logic.dice.Dice;
import logic.dice.DiceType;
import logic.errors.Error;
import logic.interfaces.GUIConnector;
import logic.players.Player;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Protokolliert Spielereignisse und stellt sie in der Benutzeroberfläche dar.
 *
 * @author Dalshad Ahmad.
 */
public class Logger {

    /**
     * Schnittstelle zur GUI für die Anzeige der Logeinträge.
     */
    private final GUIConnector guiConnector;
    /**
     * Trennzeichen für die Logeinträge.
     */
    private static final String SEPARATOR = "--------*---*---*-------";

    /**
     * Liste der Spieler im aktuellen Spiel.
     */
    private final List<Player> players;

    /**
     * Format für Zeitstempel in den Logeinträgen.
     */
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    /**
     * aktueller Spieler.
     */
    private Player currPlayer;

    /**
     * Erstellt eine neue Instanz des Loggers.
     *
     * @param gui     Die GUI-Schnittstelle für die Anzeige der Logeinträge.
     * @param players Die Liste der Spieler.
     */
    public Logger(GUIConnector gui, List<Player> players) {
        this.guiConnector = gui;
        this.players = players;
    }

    /**
     * Fügt einen neuen Eintrag ins Log hinzu und gibt ihn in der Konsole aus.
     *
     * @param entry Die Nachricht, die geloggt wird.
     */
    protected void log(String entry) {
        guiConnector.appendLogEntry(entry);
    }

    /**
     * Fügt eine Trennlinie im Log hinzu.
     */
    protected void logSeparator() {
        log(SEPARATOR);
    }

    /**
     * Löscht alle bisherigen Logeinträge.
     */
    protected void reset() {
        guiConnector.resetLog();
    }

    /**
     * Loggt den Start eines neuen Spiels.
     */
    protected void logNewGame() {
        reset();
        log("Piraten Kapern");
        log("Neues Spiel gestartet!");
        log(getCurrentTime());
    }

    /**
     * Loggt den Zug eines Spielers.
     *
     * @param idxCurrPlayer Der Spieler, der am Zug ist.
     */
    protected void logPlayerTurn(int idxCurrPlayer) {
        this.currPlayer = players.get(idxCurrPlayer);
        logSeparator();
        log("Spieler " + currPlayer.getName() + " ist am Zug.");
    }

    /**
     * Loggt das Ziehen einer neuen Karte.
     *
     * @param cardType Der gezogene Kartentyp.
     */
    protected void logDrawCard(CardType cardType) {
        log("Neue Karte gezogen: " + GameText.getCardLabel(cardType) + ".");
    }

    /**
     * Loggt einen Würfelwurf.
     *
     * @param throwCount Anzahl der bisherigen Würfe.
     * @param dicePool   Die aktuellen Würfel.
     */
    protected void logDiceRoll(int throwCount, List<Dice> dicePool) {
        log(throwCount + ".Wurf:" + "\n" + dicePool);
    }

    /**
     * Loggt die Veränderung eines Totenkopfwürfels.
     *
     * @param diceType Der neue Würfeltyp.
     */
    protected void logSkullChange(DiceType diceType) {
        log(currPlayer.getName() + " würfelt einen Totenkopf zu " + diceType + ".");
    }

    /**
     * Loggt das Betreten der Totenkopfinsel.
     */
    protected void logSkullIslandEnter() {
        log(currPlayer.getName() + " ist auf der Totenkopfinsel.");
    }

    /**
     * Loggt das Verlassen der Totenkopfinsel.
     *
     * @param skullsCount Anzahl der Totenköpfe.
     * @param penalty     Punkteabzug für Gegner.
     */
    protected void logSkullIslandExit(int skullsCount, int penalty) {
        log(currPlayer.getName() + " würfelt keine neuen Totenköpfe.");
        log(currPlayer.getName() + " verlässt die Totenkopfinsel.");
        log("Summe der Totenköpfe: " + skullsCount + ".");
        log("Gegner bekommen " + penalty + " Punkte Abzug.");
        logPlayerScores();
    }

    /**
     * Loggt einen zusätzlichen Totenkopfwurf auf der Totenkopfinsel.
     *
     * @param skullsCount Anzahl der zusätzlichen Totenköpfe.
     */
    protected void logSkullIslandThrow(int skullsCount) {
        log(currPlayer.getName() + " würfelt " + skullsCount + " Totenköpfe mehr.");
    }

    /**
     * Loggt das Spielende mit dem Gewinner.
     */
    protected void logGameEnd() {
        log("Spiel beendet. Gewinner: " + currPlayer.getName() + " mit " + currPlayer.getPoints()
                + " Punkten.");
    }

    /**
     * Loggt einen ungültigen Wurf aufgrund zu weniger würfelbarer Würfel.
     */
    protected void logDiceMinimum() {
        log("Nicht genügend würfelbare Würfel verfügbar.");
    }

    /**
     * Loggt das Schützen eines Würfels.
     *
     * @param clickedDice Der gesperrte Würfel.
     */
    protected void logDiceLock(Dice clickedDice) {
        log(currPlayer.getName() + " schützt ein " + clickedDice.getType() + ".");
    }

    /**
     * Loggt das Entsperren eines Würfels.
     *
     * @param clickedDice Der entsperrte Würfel.
     */
    protected void logDiceUnlock(Dice clickedDice) {
        log(currPlayer.getName() + " entsperrt ein " + clickedDice.getType() + ".");
    }

    /**
     * Loggt das Sichern eines Würfels.
     *
     * @param clickedDice Der gesicherte Würfel.
     */
    protected void logDiceSecure(Dice clickedDice) {
        log(currPlayer.getName() + " sichert ein " + clickedDice.getType() + ".");
    }

    /**
     * Loggt den Effekt der Piratenmagie.
     *
     * @param diceType Der betroffene Würfeltyp.
     */
    protected void logPirateMagic(DiceType diceType) {
        log("Piratenmagie!");
        log("Es wurden mindestens 9 Würfel vom Typ " + diceType + " gewürfelt.");
    }

    /**
     * Loggt den aktuellen Punktestand aller Spieler.
     */
    protected void logPlayerScores() {
        log("Punktstand: " + players.stream()
                .map(player -> String.valueOf(player.getPoints())) // Map die Punkte zu Strings
                .collect(Collectors.joining("/")));
    }

    /**
     * Loggt das Würfeln von drei oder mehr Totenköpfen.
     *
     * @param skullsCount Anzahl der Totenköpfe.
     */
    protected void logThreeOrMoreSkulls(int skullsCount) {
        log(currPlayer.getName() + " würfelt " + skullsCount + " Totenköpfe.");
        log(currPlayer.getName() + "'s Zug ist vorbei!");
        logPlayerScores();
    }

    /**
     * Loggt die Auswirkungen einer Piratenschiff-Karte.
     *
     * @param currCard     Die aktuelle Piratenkarte.
     * @param saberCount   Anzahl der gewürfelten Säbel.
     * @param isSuccessful Zielerfüllung
     */
    protected void logPirateShip(CardType currCard, int saberCount, boolean isSuccessful) {
        log(currPlayer.getName() + " würfelt " + saberCount + " von " + currCard.getRequiredSabers()
                + " Schwertern.");

        if (isSuccessful) {
            log(currPlayer.getName() + " bekommt einen Bonus von " + currCard.getBonus()
                    + " Punkten.");
        } else {
            log(currPlayer.getName() + " bekommt einen Abzug von " + currCard.getBonus()
                    + " Punkten.");
        }

    }

    /**
     * Gibt die aktuelle Uhrzeit formatiert als String zurück.
     *
     * @return Die aktuelle Uhrzeit als String.
     */
    private String getCurrentTime() {
        return LocalTime.now().format(TIME_FORMATTER);
    }

    /**
     * Loggt den Bonus für eine volle Schatzkiste.
     */
    protected void logFullTreasureBonus() {
        log(currPlayer.getName() + " erzielt die volle Schatzkiste!");
        log(currPlayer.getName() + " bekommt 500 Bonus dafür.");
    }

    /**
     * Loggt den Punktebonus durch die Piratenkarte.
     *
     * @param points Die verdoppelten Punkte.
     */
    protected void logPirateEffect(int points) {
        log("Piraten-Karte: Alle erzielten Punkte werden verdoppelt!");
        log("Piraten-Karte: 2 * " + points / 2 + "=" + points + ".");
    }

    /**
     * Loggt eine manipulierte Würfeländerung.
     *
     * @param oldType Der ursprüngliche Würfeltyp.
     * @param newType Der neue Würfeltyp.
     */
    protected void logDiceCheat(DiceType oldType, DiceType newType) {
        log("Würfeltyp gecheatet: ");
        log(oldType + " => " + newType + ".");
    }

    /**
     * Loggt eine manipulierte Kartenauswahl.
     *
     * @param card Die gecheatete Karte.
     */
    protected void logCardCheat(CardType card) {
        log("Karte gecheatet: " + card + ".");
    }

    /**
     * Loggt die Punkte für eine bestimmte Würfelkombination.
     *
     * @param type   Der Würfeltyp.
     * @param count  Die Anzahl der Würfel dieses Typs.
     * @param points Die dafür erhaltenen Punkte.
     */
    protected void logPoints(DiceType type, int count, int points) {

        log(count + "x " + type + " = " + points + ".");
    }

    /**
     * Loggt einen Fehler.
     *
     * @param error Der Fehler, der geloggt wird.
     */
    protected void logError(Error error) {
        log(error.getMessage());
    }

    protected void logFileSaved(String file) {
        log("Spielstand erfolgreich gespeichert.");
        log("Spielstandsdatei: " + file + ".");
    }

    protected void logFileLoaded(String file) {
        logNewGame();
        log("Spielstand erfolgreich geladen.");
        log("Spielstandsdatei: " + file + ".");
    }

    /**
     * loggt den neuen Abschnitt: Auswertung.
     */

    protected void logEvaluate() {
        log("=> Auswertung:");
    }

    /**
     * loggt die summe der Punkte.
     *
     * @param points die erreichten Punkte.
     */
    protected void logSum(int points) {

        log("=> Summe = " + points);
    }

    /**
     * loggt die Übernahme eines Erstwurfes aus der Spielstandsdatei.
     */
    protected void logCastOfDice() {
        log("Erstwurf der Spielstandsdatei entnommen.");
    }
}
