package logic.game;

import gui.constants.GameText;
import javafx.animation.PauseTransition;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import logic.cards.CardType;
import logic.cards.Deck;
import logic.dice.Dice;
import logic.dice.DiceType;
import logic.errors.Error;
import logic.interfaces.GUIConnector;
import logic.players.Player;
import logic.state.GameState;
import logic.state.LoadResult;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Zentrale Logikklasse für das Piratenkapern-Spiel.
 * Verwaltet Spieler, Karten, Würfel und Spielfortschritt.
 * Implementiert Würfelmechanik, Kartenaktionen und Siegbedingungen.
 *
 * @author Dalshad Ahmad.
 */
public class PiratesLogic {

    /**
     * Punkte pro Goldmünze oder Diamant.
     */
    private static final int GEMSTONE_POINTS = 100;
    /**
     * Faktor bei der Piratenkarte.
     */
    private final static int PIRATE_FACTOR = 2;
    /**
     * Grenze für Wächterin-Effekt & Zugende
     */
    private static final int SKULL_LIMIT = 3;
    /**
     * Grenze für die Totenkopfinsel.
     */
    private static final int SKULL_ISLAND = 4;
    /**
     * Mindestanzahl für eine gültige Kombination.
     */
    private static final int COMBO_MIN = 3;
    /**
     * Punkte, um das Spiel zu gewinnen.
     */
    private static final int WINNING_SCORE = 6000;
    /**
     * Totenkopfinsel Standardstrafe pro Skull.
     */
    private static final int SKULL_ISLAND_PENALTY = 100;

    /**
     * Mindestlänge der kombination für Piratenmagie.
     * Bei Edelsteinkarten und Goldmünzen-Karte.
     */
    private static final int MIN_MAGIC_COMBO = 8;
    /**
     * Mindestlänge der kombination für Piratenmagie.
     * Bei der Karte SKULL2.
     */
    private static final int MIN_MAGIC_SKULL2 = 7;

    /**
     * Pause-übergangszeit.
     */
    private final static double PAUSE_DURATION = 2;
    /**
     * Mindestanzahl an Würfeln, die geworfen werden können.
     */
    private static final int MIN_ROLLABLE_DICE = 2;

    /**
     * Bonuspunkte für eine volle Schatzkiste.
     */
    private static final int FULL_TREASURE_CHEST_BONUS = 500;
    /**
     * Maximale Anzahl an Würfeln im Spiel.
     */
    private static final int MAX_DICE_COUNT = 8;

    /**
     * Gibt an, ob sich der Spieler im Totenkopfmodus befindet.
     */
    private boolean isSkullIslandMode;

    /**
     * Speichert die Anzahl der zuletzt gewürfelten Totenköpfe.
     */
    private int lastSkullCount;

    /**
     * Das Kartendeck des Spiels.
     */
    private final Deck cardDeck;
    /**
     * Die aktuell gezogene Karte.
     */
    private CardType currCard;
    /**
     * Liste aller Spieler im Spiel.
     */
    private final ArrayList<Player> players;

    /**
     * Protokolliert Spielereignisse.
     */
    private final Logger logger;
    /**
     * Schnittstelle zur Benutzeroberfläche.
     */
    private final GUIConnector gui;
    /**
     * Sammlung aller aktuellen Würfel im Spiel.
     */
    private List<Dice> dicePool;

    /**
     * Index des aktuellen Spielers in der Spielerliste.
     * Wird zu Spielbeginn erhöht.
     */
    int idxCurrPlayer = -1;
    /**
     * Zählt die Anzahl der bisherigen Würfe in einem Zug.
     */
    private int throwCount;
    /**
     * Gibt an, ob die Wächterin-Karte bereits verwendet wurde.
     */
    private boolean isGuardianUsed;

    /**
     * Erstwürfe der Spieler.
     */
    private List<List<Dice>> castOfDices;

    /**
     * Liste mit den geworfenen Würfeln.
     */
    private List<Integer> rolled;

    /**
     * Erstellt eine neue Spielinstanz mit einer GUI-Verbindung.
     *
     * @param gui Die Schnittstelle zur Benutzeroberfläche.
     */
    public PiratesLogic(GUIConnector gui) {
        this.gui = gui;
        this.dicePool = generateDicePool();
        this.players = new ArrayList<>();
        this.cardDeck = new Deck();
        this.rolled = new ArrayList<>();
        this.logger = new Logger(gui, players);
    }

    /**
     * Erstellt eine neue Spielinstanz und startet das Spiel mit den gegebenen Spielern.
     *
     * @param playerNames Die Namen der Spieler.
     * @param gui         Die Schnittstelle zur Benutzeroberfläche.
     */
    public PiratesLogic(ArrayList<String> playerNames, GUIConnector gui) {
        this(gui);
        startGame(playerNames);
    }

    /**
     * Erstellt eine Spielinstanz mit einem bereits laufenden Spielzustand.
     *
     * @param players       Die Spieler im aktuellen Spiel.
     * @param idxCurrPlayer Der Index des aktuellen Spielers.
     * @param currCard      Die aktuelle Karte.
     * @param dicePool      Die bisherigen Würfel.
     * @param gui           Die Schnittstelle zwischen Logik und der Oberfläche.
     */
    protected PiratesLogic(ArrayList<String> players, int idxCurrPlayer, CardType currCard,
            List<Dice> dicePool, GUIConnector gui) {
        this(gui);
        players.forEach(this::addNewPlayer);
        this.dicePool = dicePool;
        this.currCard = currCard;
        this.idxCurrPlayer = idxCurrPlayer;
        logger.logPlayerTurn(idxCurrPlayer);
    }

    /**
     * Fügt einen neuen Spieler hinzu
     *
     * @param playerName Spielername
     */
    private void addNewPlayer(String playerName) {
        this.players.add(new Player(playerName));
    }

    /**
     * startet ein Spiel.
     *
     * @param playerNames Spielernamen
     */
    public void startGame(List<String> playerNames) {
        logger.logNewGame();
        playerNames.forEach(this::addNewPlayer);
        nextPlayer();
    }

    /**
     * Wechselt zum nächsten Spieler und setzt die Spielparameter zurück.
     * Aktualisiert die Spielstände, zieht eine neue Karte und aktualisiert die GUI.
     */
    protected void nextPlayer() {
        idxCurrPlayer = (idxCurrPlayer + 1) % players.size();
        resetTurnVariables();
        logger.logPlayerTurn(idxCurrPlayer);
        drawCard();
        updateGUI();
    }

    /**
     * Setzt rundenbasierte Variablen für den neuen Spielerzug zurück.
     */
    private void resetTurnVariables() {
        throwCount = 0;
        lastSkullCount = 0;
        isGuardianUsed = false;
        isSkullIslandMode = false;
    }

    /**
     * Aktualisiert die GUI und setzt die Spielfläche für den neuen Spielerzug zurück.
     */
    private void updateGUI() {
        gui.setCurrentPlayer(idxCurrPlayer);
        gui.updatePlayers(players);
        gui.clearAllFields();
        gui.setRollBtnDisabled(false);
        gui.setEvaluateBtnDisabled(true);
        gui.resetEffects();
    }

    /**
     * Methode zur Erzeugung von einem Würfelpool.
     *
     * @return Eine Liste mit zufälligen Würfelelementen
     */
    protected List<Dice> generateDicePool() {
        Supplier<Dice> diceSupplier = Dice::new;
        List<Dice> dicePool = new ArrayList<>();
        for (int i = 0; i < MAX_DICE_COUNT; i++) {
            dicePool.add(diceSupplier.get());
        }
        return dicePool;
    }

    /**
     * Prüft, ob mindestens zwei würfelbare Würfel vorhanden sind.
     * Ein Würfel ist würfelbar, wenn er nicht gesperrt ist und kein Totenkopf ist.
     *
     * @param dicePool Würfelpool.
     * @return true, wenn mindestens zwei würfelbare Würfel vorhanden sind, sonst false.
     */
    protected boolean canRoll(List<Dice> dicePool) {
        return dicePool.stream()
                .filter(dice -> !dice.isLocked() && dice.getType() != DiceType.SKULL).count()
                >= MIN_ROLLABLE_DICE;
    }

    /**
     * Initialisiert den Würfelpool für den aktuellen Spieler.
     * Falls gespeicherte Würfelergebnisse vorhanden sind, werden diese genutzt,
     * ansonsten wird ein neuer Würfelpool erstellt.
     *
     * @param castOfDices Erstwürfe der Spieler.
     * @param dicePool    Würfelpool.
     */
    protected List<Dice> initializeDicePool(List<List<Dice>> castOfDices, List<Dice> dicePool) {
        if (castOfDices != null && !castOfDices.isEmpty()) {
            List<Dice> firstRoll = castOfDices.remove(0);
            //Setze die Würfel für den Spieler
            logger.logCastOfDice();
            dicePool = new ArrayList<>(firstRoll);
        } else {
            //Alle Würfel neu Würfeln.
            dicePool.forEach(Dice::forceRoll);

        }
        return dicePool;
    }

    /**
     * Führt einen Würfelwurf durch. Beim ersten Wurf wird der Würfelpool initialisiert,
     * danach werden die Würfel normal geworfen.
     *
     * @param throwCount Wurfzähler.
     * @param dicePool   Würfelpool.
     */
    private List<Dice> rollDicePool(int throwCount, List<Dice> dicePool) {

        //Wenn ein neuer Spieler am Zug ist
        if (throwCount == 0) {
            return initializeDicePool(castOfDices, dicePool);
        } else {

            rolled.clear();
            //Speichert nur die Würfel, die tatsächlich neu geworfen wurden.
            dicePool.stream().filter(dice -> !dice.isLocked() && dice.getType() != DiceType.SKULL)
                    .forEach(dice -> {
                        dice.roll();
                        rolled.add(dicePool.indexOf(dice));
                    });
        }

        // Falls "castsOfDice" leer ist
        if (castOfDices != null && castOfDices.isEmpty()) {
            // Kein weiterer Erstwurf verfügbar
            castOfDices = null;
        }

        return dicePool;
    }

    /**
     * Zeigt alle geworfenen Würfel an und aktualisiert die GUI.
     * Sperrt gesicherte Würfel aus der Anzeige aus.
     */
    private void displayAllRolledDices() {
        Map<Integer, DiceType> rolledDices = new HashMap<>();

        if (throwCount == 1) {
            //Im ersten Wurf alles anzeigen.
            dicePool.forEach(dice -> rolledDices.put(dicePool.indexOf(dice), dice.getType()));
        } else {
            //Sonst nur neu gewürfelte Würfel mit ihrem neuen Typ anzeigen.
            rolled.forEach(idx -> rolledDices.put(idx, dicePool.get(idx).getType()));
        }

        gui.clearGameField();
        gui.displayAllRolledDices(rolledDices);
        markSkulls();

    }

    /**
     * Würfelt alle erlaubten Würfel und aktualisiert die GUI.
     * - Totenköpfe bleiben, außer bei Wächterin.
     * - Protokolliert den Wurf und prüft Piratenmagie.
     * - Verarbeitet Totenköpfe und zeigt Warnungen bei zu wenigen Würfeln.
     */
    public void rollDice() {

        //Den Auswertungsbutton deaktivieren, falls wir auf der Totenkopfinsel sind.
        gui.setEvaluateBtnDisabled(isSkullIslandMode);

        //Die Regel von mindestens 2 darf auf der Totenkopfinsel auch gebrochen werden.
        if (canRoll(dicePool) || isSkullIslandMode || throwCount == 0) {
            //Würfeln.
            this.dicePool = rollDicePool(throwCount, dicePool);
            throwCount++;
            logger.logDiceRoll(throwCount, dicePool);
            //Würfel auf der Spielfläche anzeigen.
            displayAllRolledDices();

            //Piratenmagie 9er oder 10er Kombinationen.
            if (hasPirateMagicCombination(dicePool, currCard)) {
                announceMagicVictory();
                return;
            }

            //Bedingungen überprüfen.
            processSkulls();
        } else {
            //Mindestens 2 Würfel-Warnung.
            logger.logDiceMinimum();
            gui.alertDiceMinimum();
            gui.setRollBtnDisabled(true);
        }

    }

    /**
     * Setzt das Spiel zurück, indem die Punkte aller Spieler auf null gesetzt werden,
     * die Spieleranzeige aktualisiert und das Spielfeld geleert wird.
     */
    private void resetGame() {
        logger.logGameEnd();
        players.forEach(Player::resetPoints);
        gui.updatePlayers(players);
        gui.clearAllFields();
        logger.reset();
        gui.setButtonsDisabled(true);
    }

    /**
     * Überprüft und verarbeitet die geworfenen Totenköpfe.
     * Aktiviert die Totenkopfinsel, wenn mindestens 4 im ersten Wurf geworfen wurden.
     * Setzt die Wächterin-Regel um und beendet den Zug, wenn nötig.
     */
    protected void processSkulls() {
        int skullsCount = countSkulls();
        markSkulls();
        //Totenkopfinsel überprüfen.
        if (skullsCount >= SKULL_ISLAND) {
            handleSkullIslandMode(skullsCount);
        }

        //Wächterin-Effekt einmalig.
        if (skullsCount == SKULL_LIMIT && currCard == CardType.GUARDIAN && !isGuardianUsed) {
            //Der Spieler muss ein Skull anklicken.
            gui.setButtonsDisabled(true);
            return;
        }

        //Zugende, bewertet werden nur Piratenschiff und Schatzinsel.
        if (skullsCount >= SKULL_LIMIT && !isSkullIslandMode) {
            endTurnOnSkulls();
        }

    }

    /**
     * Beendet den Zug, wenn der Spieler 3 oder mehr Skulls geworfen hat.
     * Sperrt die Spielfläche, startet eine kurze Animation und wertet den Zug aus.
     * Falls die Schatzinsel- oder Piratenschiff-Karte aktiv ist, werden nur gesicherte Würfel berücksichtigt.
     */
    private void endTurnOnSkulls() {
        //Zug ist vorbei, Animation
        gui.blinkGameField();
        markSkulls();
        gui.setButtonsDisabled(true);
        //Wartezeit von 1 Sekunde, bevor die Würfel gelöscht werden.
        PauseTransition pause = new PauseTransition(Duration.seconds(PAUSE_DURATION));
        pause.setOnFinished(event -> {
            //Bei 3 Skulls und mehr & die Karte Schatzinsel: Nur die gesicherten Würfel auswerten.
            //Bei 3 Skulls und mehr & die Karte Piratenschiff 2,3,4 soll ausgewertet werden.
            if (currCard == CardType.TREASUREISLAND || currCard.isPirateShip()) {
                evaluate();
            } else {
                logger.logThreeOrMoreSkulls(countSkulls());
                nextPlayer();
            }

        });
        pause.play();
    }

    /**
     * Verarbeitet den Totenkopfinsel-Modus, wenn der Spieler 4 oder mehr Skulls geworfen hat.
     * Aktiviert den Modus, wenn es der erste Wurf ist, oder beendet ihn, falls keine neuen Skulls geworfen wurden.
     * Falls der Spieler weiter Skulls würfelt, wird der Wert aktualisiert.
     *
     * @param skullsCount Die aktuelle Anzahl an Skulls im Wurf.
     */
    private void handleSkullIslandMode(int skullsCount) {
        //Totenkopfinsel modus aktivieren.
        if (throwCount == 1) {
            logger.logSkullIslandEnter();
            isSkullIslandMode = true;
            gui.activateSkullIslandMode();
            //Um später zu wissen, ob mehr Skulls gewürfelt wurden.
            lastSkullCount = skullsCount;
            //SonderFall im ersten Wurf direkt 8
            if (countSkulls() == MAX_DICE_COUNT) {
                evaluateSkullIsland(skullsCount);
                exitSkullIslandMode();
            }
        } else {
            //Sobald der Spieler keine neuen Skulls würfelt, oder 8 Skulls hat
            //Zug vorbei, bewerten und nächster Spieler ist dran.
            //lastSkullCount > 0 -> isSkullIslandMode
            if ((skullsCount - lastSkullCount) <= 0 || skullsCount == MAX_DICE_COUNT) {
                evaluateSkullIsland(skullsCount);
                exitSkullIslandMode();
            } else if (isSkullIslandMode) {
                logger.logSkullIslandThrow(skullsCount - lastSkullCount);
                lastSkullCount = skullsCount;
            }

        }
    }

    /**
     * Beendet den Totenkopfinsel-Modus und setzt das Spiel fort.
     * Nach einer kurzen Verzögerung wird das Spielfeld geleert und der nächste Spieler beginnt.
     */
    private void exitSkullIslandMode() {
        gui.exitSkullIslandMode();
        // Wartezeit von 1 Sekunde, bevor die Würfel gelöscht werden
        PauseTransition pause = new PauseTransition(Duration.seconds(PAUSE_DURATION));
        pause.setOnFinished(event -> {
            gui.clearGameField();
            nextPlayer();
        });
        pause.play();
    }

    /**
     * Zieht eine Karte aus dem Karten Stapel.
     * Setzt die aktuelle Karte in der GUI.
     */
    private void drawCard() {
        this.currCard = cardDeck.drawCard();
        markSkulls();
        logger.logDrawCard(currCard);
        gui.setCurrCard(currCard);
    }

    /**
     * Markiert alle geworfenen Totenköpfe auf dem Spielfeld.
     * - Falls die Wächterin-Karte aktiv ist und noch nicht genutzt wurde, werden die Totenköpfe grün markiert.
     * - Andernfalls werden die Totenköpfe rot markiert.
     */
    private void markSkulls() {
        int[] skulls = dicePool.stream().filter(dice -> dice.getType() == DiceType.SKULL)
                .mapToInt(dice -> dicePool.indexOf(dice)).toArray();

        if (currCard == CardType.GUARDIAN && !isGuardianUsed && !isSkullIslandMode
                && countSkulls() <= SKULL_LIMIT) {
            gui.markSkulls(skulls, Color.GREEN);
        } else {
            gui.markSkulls(skulls, Color.RED);
        }
    }

    /**
     * Bewegt einen Würfel basierend auf den Spielregeln.
     * - Wächterin-Karte: Bei 3 Skulls kann nur ein Skull erneut gewürfelt werden.
     * - Ab 3 Skulls oder auf der Totenkopfinsel sind keine Bewegungen erlaubt.
     * - Skulls können nicht gewürfelt werden, außer mit der Wächterin-Karte.
     * - Roll-Button wird deaktiviert, wenn weniger als 2 Würfel verfügbar sind.
     *
     * @param diceIdx Index des gewählten Würfels.
     */
    public void moveDice(int diceIdx) {

        Dice clickedDice = this.dicePool.get(diceIdx);
        boolean isClickedDiceSkull = clickedDice.getType() == DiceType.SKULL;
        //Bei 3 Skulls und Wächterin können nur Skulls angeklickt werden
        if (countSkulls() == SKULL_LIMIT && currCard == CardType.GUARDIAN && !isGuardianUsed
                && !isClickedDiceSkull) {
            gui.infoBoxSetText(GameText.MOVE_GUARDIAN_SKULL.getText());
            return;
        }
        //Kein Schützen oder Sichern bei 3 Skulls und mehr.
        if ((countSkulls() >= SKULL_LIMIT) && currCard != CardType.GUARDIAN) {
            gui.infoBoxSetText(GameText.MOVE_RESTRICTED_SKULLS.getText());
            return;
        }
        //Prüfen, ob Totenkopfinsel-Modus aktiv ist. Keine Würfelbewegungen möglich.
        if (isSkullIslandMode) {
            gui.infoBoxSetText(GameText.MOVE_RESTRICTED_SKULL_ISLAND.getText());
            return;
        }

        //Wächterin-Karte: Ein Skull darf einmalig gewürfelt werden
        if (isClickedDiceSkull && currCard == CardType.GUARDIAN && !isGuardianUsed) {
            rollSkull(diceIdx);
            //Bedingungen überprüfen aufgrund Würfeländerung
            processSkulls();
            return;
        }

        //Würfelbewegung: Nur Nicht-Skull-Würfel dürfen bewegt werden
        if (!isClickedDiceSkull) {
            handleDiceMovement(clickedDice, diceIdx);
        } else {
            gui.infoBoxSetText(GameText.MOVE_NOT_ALLOWED.getText());
        }

        //Roll-Button deaktivieren, wenn weniger als 2 Würfel verfügbar sind
        gui.setRollBtnDisabled(!canRoll(dicePool));

    }

    /**
     * Hilfsmethode zum Testen.
     * Bewegt mehrere Würfel gleichzeitig.
     *
     * @param dices Indexliste der Würfel, die bewegt werden.
     */
    protected void moveDices(List<Integer> dices) {
        dices.forEach(this::moveDice);
    }

    /**
     * Lässt einen Totenkopf-Würfel erneut würfeln, wenn die Wächterin-Karte aktiv ist.
     * Der Würfeltyp wird zufällig geändert und die GUI entsprechend aktualisiert.
     *
     * @param diceIdx Der Index des Würfels in der Würfelliste.
     */
    private void rollSkull(int diceIdx) {
        isGuardianUsed = true;
        //Den Würfeltyp ändern und in der GUI aktualisieren.
        dicePool.remove(diceIdx);
        dicePool.add(diceIdx, new Dice());
        logger.logSkullChange(dicePool.get(diceIdx).getType());
        //gui
        gui.setButtonsDisabled(false);
        gui.updateDice(diceIdx, dicePool.get(diceIdx).getType());
        gui.rollSkull(diceIdx);
        markSkulls();
    }

    /**
     * Bewegt einen Würfel zwischen Spielfeld, gesichertem Bereich und gesperrtem Bereich.
     * Falls der Würfel gesperrt ist, wird er entsperrt und zurück ins Spielfeld bewegt.
     * Andernfalls wird er je nach aktueller Karte entweder gesichert oder gesperrt.
     *
     * @param clickedDice Der ausgewählte Würfel.
     * @param diceIdx     Der Index des Würfels in der Würfelliste.
     */
    private void handleDiceMovement(Dice clickedDice, int diceIdx) {
        if (clickedDice.isLocked()) {
            // Entsperren und zurück ins Spielfeld bewegen
            clickedDice.unlock();
            gui.moveDiceToGameField(diceIdx);
            logger.logDiceUnlock(clickedDice);
        } else {
            // Sperren und ins entsprechende Feld bewegen
            clickedDice.lock();
            if (currCard == CardType.TREASUREISLAND) {
                gui.moveDiceToSecuredField(diceIdx);
                logger.logDiceSecure(clickedDice);
            } else {
                gui.moveDiceToLockedField(diceIdx);
                logger.logDiceLock(clickedDice);
            }
        }
    }

    /**
     * Zählt die Anzahl der geworfenen Totenköpfe inklusive der aktuellen Skull-Karte.
     *
     * @return Anzahl der Totenköpfe im aktuellen Wurf.
     */
    protected int countSkulls() {
        //Skullkarten werden mitberücksichtigt.
        int count = switch (currCard) {
            case SKULL1 -> 1;
            case SKULL2 -> 2;
            default -> 0;
        };
        count += countDiceType(DiceType.SKULL, dicePool);
        return count;
    }

    /**
     * Zählt die Anzahl der Würfel eines bestimmten Typs im Würfelpool.
     *
     * @param type     Der gesuchte Würfeltyp.
     * @param dicePool Die Liste aller Würfel im Spiel.
     * @return Anzahl der Würfel dieses Typs.
     */
    protected int countDiceType(DiceType type, List<Dice> dicePool) {
        return (int) dicePool.stream().filter(dice -> dice.getType() == type).count();
    }

    /**
     * Verkündet einen Piratenmagie-Sieg, wenn eine spezielle Würfelkombination erreicht wurde.
     * Protokolliert den Sieg, zeigt eine Nachricht an und setzt das Spiel zurück.
     */
    private void announceMagicVictory() {
        logger.logPirateMagic(DiceType.getCorrespondingDiceType(currCard));
        gui.announceMagicWinner(players.get(idxCurrPlayer).getName());
        resetGame();
    }

    /**
     * Überprüft, ob der Spieler die Piratenschiff-Karte erfolgreich bestehen konnte.
     * Der Erfolg hängt von der Anzahl der geworfenen Säbel ab.
     * Falls nicht genügend Säbel geworfen wurden oder zu viele Skulls vorhanden sind,
     * wird ein Punktabzug vorgenommen.
     *
     * @param currCard Die aktuelle Spielkarte.
     * @param dicePool Der aktuelle Würfelpool.
     * @return int, Bonus den der Spieler bekommt.
     */
    protected int checkPirateShipSuccess(CardType currCard, List<Dice> dicePool) {
        //Wenn COuntSkulls >= 3 ist der Zug unfreiwillig beendet, Spieler b
        //bekommt Abzug unabhängig davon ob er die Sabers hat oder nicht.

        boolean isSuccessful =
                countDiceType(DiceType.SABER, dicePool) >= currCard.getRequiredSabers()
                        && countSkulls() < SKULL_LIMIT;

        logger.logPirateShip(currCard, countDiceType(DiceType.SABER, dicePool), isSuccessful);
        return isSuccessful ? currCard.getBonus() : -currCard.getBonus();

    }

    /**
     * Wendet kartenspezifische Effekte auf die Würfel an.
     * Einige Karten fügen Würfel hinzu oder beeinflussen bestehende Würfel.
     *
     * @param dicePool Der aktuelle Würfelpool.
     * @return Die modifizierte Würfelliste.
     */
    protected List<Dice> applyCardEffects(List<Dice> dicePool) {

        List<Dice> modifiedPool = new ArrayList<>(dicePool);

        switch (currCard) {
            case DIAMOND -> modifiedPool.add(new Dice(DiceType.DIAMOND));
            case GOLDCOIN -> modifiedPool.add(new Dice(DiceType.GOLDCOIN));
            case TREASUREISLAND -> {
                //Bei 3+ Skulls nur die gesicherten Würfel auswerten.
                if (countSkulls() >= SKULL_LIMIT) {
                    modifiedPool = modifiedPool.stream().filter(Dice::isLocked)
                            .collect(Collectors.toList());
                }
            }

        }
        return modifiedPool;
    }

    /**
     * Gruppiert die Würfel nach Typ und zählt deren Vorkommen.
     * Falls die Tier-Karte aktiv ist, werden Affen und Papageien als ANIMAL gezählt.
     *
     * @param pool Die Würfelliste.
     * @return Eine Map mit Würfeltypen und deren Anzahl.
     */
    protected Map<DiceType, Integer> groupDiceByType(List<Dice> pool) {
        //Alle vorhandenen Würfel gruppieren, eine Kombination bilden und das Vorkommen zählen
        //Bsp: [MK,PA,MK,MK,DM,DM,SK,SK] -> [MK=3,PA=1,DM=2,SK=2]
        return pool.stream().collect(Collectors.groupingBy(
                //Wenn aktuelle Karte Animal ist => Typvereinigung.
                dice -> (currCard == CardType.ANIMALS && (dice.getType().isAnimal())) ?
                        DiceType.ANIMAL :
                        dice.getType(),
                Collectors.collectingAndThen(Collectors.counting(), Long::intValue)));

    }

    /**
     * Filtert nur die für die Punktebewertung relevanten Würfel heraus.
     *
     * @param diceCombinations Eine Map der Würfeltypen mit deren Anzahl.
     * @return Eine Map mit nur den punkteträchtigen Würfeln.
     */
    protected Map<DiceType, Integer> filterScoringDice(Map<DiceType, Integer> diceCombinations) {
        // Nur Würfel beibehalten, welche für die Wertung Punkte geben
        // Bsp: [MK=3,DM=2,SK=2] -> [MK=3,DM=2]
        return diceCombinations.entrySet().stream()
                .filter(e -> e.getKey().isGemstone() // Würfeltyp = Diamond || GoldCoin
                        || (e.getKey() != DiceType.SKULL
                        && e.getValue() >= COMBO_MIN)) //Mindestlänge einer Kombination ist 3.
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    /**
     * Berechnet die Gesamtpunktzahl der gewerteten Würfel.
     * Die Berechnung erfolgt auf Basis der Anzahl und des Würfeltyps.
     *
     * @param scoringDice Eine Map der gewerteten Würfeltypen mit deren Anzahl.
     * @return Die berechnete Gesamtpunktzahl.
     */
    private int calculatePoints(Map<DiceType, Integer> scoringDice) {
        //Punkte kalkulieren mithilfe der HelperMethode, Bonus dazurechnen, wenn alle Würfel punkten.
        return scoringDice.entrySet().stream()
                .mapToInt(entry -> evaluateHelper(entry.getKey(), entry.getValue())).sum();
    }

    /**
     * Bewertet den aktuellen Würfelwurf und berechnet Punkte.
     * Berücksichtigt Spezialeffekte wie Piratenmagie, Schatzinsel und Piratenschiffe.
     * Aktualisiert die Spielstände und die GUI.
     */
    public void evaluate() {
        int points = 0;
        //Piratenmagie
        if (hasPirateMagicCombination(dicePool, currCard)) {
            announceMagicVictory();
            return;
        }

        //Karteneffekte anwenden.
        List<Dice> pool = applyCardEffects(dicePool);
        //Bei PiratenSchiff
        if (currCard.isPirateShip()) {
            //Zielerfüllung überprüfen.
            points = checkPirateShipSuccess(currCard, pool);
            //Bei Abzug nicht weiter evaluieren.
            if (points < 0) {
                //Punktabzug
                players.get(idxCurrPlayer).addPoints(points);
                updateGameStatus();
                return;
            }
        }
        //Im Cheat Modus verhindern, dass bei 3+ Skulls ausgewertet wird.
        if (countSkulls() >= SKULL_LIMIT && currCard != CardType.TREASUREISLAND) {
            updateGameStatus();
            return;
        }

        //3+ Skulls & nichts gesichert, soll auch nicht ausgewertet werden.
        if (!pool.isEmpty()) {

            logger.logEvaluate();
            //Punkte berechnen und ggf. Boni anwenden.
            Map<DiceType, Integer> diceCombinations = groupDiceByType(pool);
            Map<DiceType, Integer> scoringDice = filterScoringDice(diceCombinations);

            points += calculatePoints(scoringDice);
            points += applyFullTreasureBonus(scoringDice, pool);
            points = applyPirateBonus(currCard, points);

            logger.logSum(points);
            //Punkte dem aktuellen Spieler hinzufügen.
            players.get(idxCurrPlayer).addPoints(points);

        }
        updateGameStatus();
    }

    /**
     * Fügt den Bonus für eine volle Schatzkiste hinzu, falls alle Würfel gewertet wurden.
     *
     * @param scoringDice Map der gewerteten Würfeltypen mit deren Häufigkeit.
     * @param dicePool    Liste aller Würfel im aktuellen Wurf.
     * @return Bonus, falls alle Würfel gewertet wurden.
     */
    private int applyFullTreasureBonus(Map<DiceType, Integer> scoringDice, List<Dice> dicePool) {
        //Bonus für volle Schatzkiste
        if (checkAllDiceScored(scoringDice, dicePool)) {
            logger.logFullTreasureBonus();
            return FULL_TREASURE_CHEST_BONUS;
        }
        return 0;
    }

    /**
     * Verdoppelt die Punkte, falls die aktuelle Karte ein Pirat ist.
     *
     * @param currCard Aktuelle Karte.
     * @param points   Aktuelle Punktzahl.
     * @return Verdoppelte Punktzahl, falls die Karte ein Pirat ist.
     */
    private int applyPirateBonus(CardType currCard, int points) {
        // Verdopplung bei Piratenkarte
        if (currCard == CardType.PIRATE) {
            points *= PIRATE_FACTOR;
            logger.logPirateEffect(points);
        }

        return points;
    }

    /**
     * Aktualisiert den Spielstatus nach einem Zug.
     * Falls ein Spieler mehr als 6000 Punkte erreicht, wird das Spiel beendet.
     * Andernfalls wird der nächste Spieler aufgerufen.
     */
    private void updateGameStatus() {
        gui.updatePlayers(players);
        logger.logPlayerScores();
        Player currPlayer = players.get(idxCurrPlayer);
        if (currPlayer.getPoints() > WINNING_SCORE) {
            gui.announceWinner(currPlayer.getName(), currPlayer.getPoints());
            resetGame();
        } else {
            nextPlayer();
        }
    }

    /**
     * Berechnet und verteilt Strafen für andere Spieler, wenn der aktuelle Spieler auf der Totenkopfinsel ist.
     *
     * @param skullCount Anzahl der geworfenen Totenköpfe.
     */
    protected void evaluateSkullIsland(int skullCount) {
        int faktor = currCard == CardType.PIRATE ? PIRATE_FACTOR : 1;
        int penalty = faktor * SKULL_ISLAND_PENALTY * skullCount;
        // Strafe für alle Spieler außer dem aktuellen
        this.players.forEach(player -> {
            if (player != players.get(idxCurrPlayer)) {
                player.addPoints(-penalty);
            }
        });

        logger.logSkullIslandExit(skullCount, penalty);
        gui.updatePlayers(players);

    }

    /**
     * Überprüft, ob der Spieler eine Piratenmagie-Kombination erreicht hat.
     * Diese tritt auf, wenn eine bestimmte Anzahl passender Würfel zur aktuellen Karte geworfen wurde.
     *
     * @param dicePool Liste aller aktuellen Würfel.
     * @param currCard Die aktuell gezogene Karte.
     * @return true, wenn eine gültige Piratenmagie-Kombination vorliegt, sonst false.
     */
    protected boolean hasPirateMagicCombination(List<Dice> dicePool, CardType currCard) {
        //9er und mehr Kombinationen:
        //Goldkarte + 8 Goldmünzen, Diamanten-Karte + 8 Diamanten, Skull1 Karte + 8 Skulls.
        //Skull2 Karte und mindestens 7 Skulls -> hier auch 10er Kombi möglich.
        DiceType diceType = DiceType.getCorrespondingDiceType(currCard);
        int requiredCount = currCard == CardType.SKULL2 ? MIN_MAGIC_SKULL2 : MIN_MAGIC_COMBO;
        return countDiceType(diceType, dicePool) >= requiredCount;
    }

    /**
     * Überprüft, ob alle 8 Würfel für die Wertung Punkte erzielt haben.
     *
     * @param scoringDice Liste aller Würfel, die Punkte gebracht haben.
     * @return true wenn alle 8 Würfel gepunktet haben sonst false
     */
    private boolean checkAllDiceScored(Map<DiceType, Integer> scoringDice, List<Dice> dicePool) {
        //Wenn die aktuelle Karte eine Edelsteinkarte ist, dann müssen alle neun Würfel punkten
        //Mit einem Totenkopf ist kein Bonus möglich.
        if (countSkulls() != 0) {
            return false;
        }
        //Anzahl der punktträchtigen Würfel.
        int totalScoringDice = scoringDice.values().stream().mapToInt(i -> i).sum();
        //SonderFall PiratenSchiff 2
        if (currCard == CardType.PIRATESHIP2
                && countDiceType(DiceType.SABER, dicePool) == currCard.getRequiredSabers()) {
            //2 Schwerter dazuzählen, da diese auch punkte bringen.
            totalScoringDice += currCard.getRequiredSabers();
            logger.logPoints(DiceType.SABER, currCard.getRequiredSabers(), currCard.getBonus());
        }
        //Bei Edelsteinkarten werden für die volle Schatzkiste 9 Würfel benötigt.
        //Edelsteinkarten nicht mitzählen
        return totalScoringDice == (currCard.isGemstone() ? MAX_DICE_COUNT + 1 : MAX_DICE_COUNT);
    }

    /**
     * Berechnet die Punkte für eine gegebene Kombination von Würfeln.
     * Edelsteine (Diamanten und Goldmünzen) erhalten zusätzliche Punkte.
     *
     * @param type  Der Typ der Würfelkombination.
     * @param count Die Anzahl der Würfel dieses Typs.
     * @return Die berechneten Punkte für die Kombination.
     */
    protected Integer evaluateHelper(DiceType type, Integer count) {
        final Map<Integer, Integer> combinationPoints =
                new HashMap<>(Map.of(3, 100, 4, 200, 5, 500, 6, 1000, 7, 2000, 8, 4000));
        int points;
        switch (type) {
            case DIAMOND, GOLDCOIN -> points = GEMSTONE_POINTS * count + ((count >= COMBO_MIN) ?
                    combinationPoints.get(count) :
                    0);
            default -> points = combinationPoints.get(count);

        }

        logger.logPoints(type, count, points);
        return points;

    }

    /**
     * Ändert den Typ eines Würfels zu einem neuen Typ.
     * Aktualisiert die GUI und markiert Totenköpfe neu.
     *
     * @param diceIdx Der Index des zu ändernden Würfels.
     * @param newType Der neue Würfeltyp.
     */
    public void convertDice(int diceIdx, DiceType newType) {
        //DiceTyp verändern.
        Dice oldDice = dicePool.get(diceIdx);
        logger.logDiceCheat(oldDice.getType(), newType);
        dicePool.remove(diceIdx);
        dicePool.add(diceIdx, new Dice(newType));
        gui.updateDice(diceIdx, newType);
        markSkulls();
    }

    /**
     * Gibt eine Liste der verfügbaren Würfeloptionen als Strings zurück.
     *
     * @return Liste mit Würfelnummer und Typ.
     */
    public List<String> getDiceOptions() {
        return dicePool.stream().map(d -> (dicePool.indexOf(d) + 1) + ". " + d.getType().toString())
                .toList();
    }

    /**
     * Gibt eine Liste aller Kartentypen als Strings zurück.
     *
     * @return Liste der Kartennamen.
     */
    public List<String> getCardTypeNames() {
        return Arrays.stream(CardType.values()).map(Enum::toString).toList();
    }

    /**
     * Gibt eine Liste aller Würfeltypen als Strings zurück.
     *
     * @return Liste der Würfeltypen.
     */
    public List<String> getDiceTypeNames() {
        return Arrays.stream(DiceType.values()).map(Enum::toString).toList();
    }

    /**
     * Setzt die aktuelle Karte und aktualisiert die GUI.
     *
     * @param card Die neue Karte, die gesetzt wird.
     */
    public void setCurrCard(CardType card) {
        this.currCard = card;
        gui.setCurrCard(card);
        logger.logCardCheat(card);
        markSkulls();
    }

    /**
     * Erstellt ein GameState-Objekt aus dem aktuellen Spielstand.
     *
     * @return Der aktuelle Spielstand als GameState-Objekt.
     */
    private GameState toGameState() {
        return new GameState(idxCurrPlayer, players, cardDeck.toIntegerList(), null);

    }

    /**
     * Lädt ein GameState-Objekt und setzt den Spielstand zurück.
     *
     * @param state Der gespeicherte Spielstand.
     */
    private void fromGameState(GameState state) {
        this.idxCurrPlayer = state.getCurrPlayer() - 1;
        this.players.clear();
        this.players.addAll(state.getPlayers());
        this.cardDeck.fromIntegerList(state.getDeck());
        this.castOfDices = state.getCastsOfDice();
        this.rolled = new ArrayList<>();
        logger.reset();
        nextPlayer();
    }

    /**
     * Speichert das aktuelle Spiel in eine Datei.
     *
     * @param saveFile Die Datei, in die gespeichert wird.
     */
    public void saveGame(File saveFile) {

        GameState state = toGameState();
        Error error = state.saveGameState(saveFile);
        if (error != Error.NONE) {
            reportError(error);
            return;
        }

        logger.logFileSaved(saveFile.getName());

    }

    /**
     * Überprüft, ob eine Speicheranfrage zur Zeit möglich ist.
     */
    public boolean saveRequest() {
        //Speichern nur dann möglich, wenn ein neuer Spieler am Zug ist.
        if (throwCount != 0) {
            reportError(Error.PLAYER_NOT_READY_TO_SAVE);
            return false;
        }
        return true;
    }

    /**
     * Lädt ein Spiel aus einer JSON-Datei und setzt den Spielstand.
     *
     * @param loadFile Die Datei mit dem gespeicherten Spielstand.
     * @return true, wenn das Laden erfolgreich war, sonst false.
     */
    public boolean loadGame(File loadFile) {
        LoadResult loadResult = GameState.loadGameState(loadFile);
        if (!loadResult.isSuccessful()) {
            reportError(loadResult.error());
            return false;
        }
        fromGameState(loadResult.gameState());
        logger.logFileLoaded(loadFile.getName());
        return true;

    }

    /**
     * Meldet einen Fehler an das Log und zeigt ihn in der GUI an.
     *
     * @param error Der Fehler, der gemeldet wird.
     */
    private void reportError(Error error) {
        logger.logError(error);
        gui.displayError(error);
    }

    /**
     * Methode für Testzwecke
     */
    protected List<Dice> getDicePool() {
        return this.dicePool;
    }

    /**
     * Methode für Testzwecke
     *
     * @return players Alle Spieler.
     */
    protected List<Player> getPlayers() {
        return this.players;
    }
}




