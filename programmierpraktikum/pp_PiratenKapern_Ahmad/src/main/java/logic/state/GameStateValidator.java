package logic.state;

import logic.errors.Error;
import logic.players.Player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Überprüft die Gültigkeit eines Spielstands.
 *
 * @author Dalshad Ahmad.
 */
public class GameStateValidator {

    /**
     * Mindestanzahl an Spielern.
     */
    private static final int MIN_PLAYERS = 2;
    /**
     * Maximale Anzahl an Spielern.
     */
    private static final int MAX_PLAYERS = 4;

    /**
     * Kleinster Spieler Index.
     */
    private static final int MIN_CURR_PLAYER = 0;

    /**
     * Anzahl der Karten im Deck.
     */
    private static final int DECK_SIZE = 35;

    /**
     * Kartenverteilung im Deck.
     */
    private static final int[] EXPECTED_DISTRIBUTION = { 4, 4, 4, 4, 4, 2, 2, 2, 3, 2, 4 };

    /**
     * Maximale Anzahl an Würfel.
     */
    private static final int MAX_DICE_COUNT = 8;
    /**
     * Kleinster ordinaler Wert für einen Würfeltyp.
     */
    private static final int MIN_DICE_ORDINAL = 0;
    /**
     * Größter ordinaler Wert für einen Würfeltyp.
     */
    private static final int MAX_DICE_ORDINAL = 5;

    /**
     * Validiert den gegebenen Spielstand.
     *
     * @param gameState Der zu überprüfende Spielstand.
     * @return Ein Fehlercode, falls der Spielstand ungültig ist, sonst Error.NONE.
     */
    public static Error validateGameState(GameState gameState) {
        if (gameState == null) {
            return Error.GAME_STATE_NULL;
        }

        if (!isValidCurrPlayer(gameState.getCurrPlayer())) {
            return Error.INVALID_CURR_PLAYER;
        }

        Error playerValidation = validatePlayers(gameState.getPlayers());
        if (playerValidation != Error.NONE) {
            return playerValidation;
        }

        Error deckValidation = validateDeck(gameState.getDeck());
        if (deckValidation != Error.NONE) {
            return deckValidation;
        }

        if (!isValidCastsOfDice(gameState.getCastsOfDiceInt())) {
            return Error.INVALID_CASTS_OF_DICE;
        }

        return Error.NONE;
    }

    /**
     * Überprüft, ob der aktuelle Spielerindex gültig ist.
     *
     * @param currPlayer Der Index des aktuellen Spielers.
     * @return true, wenn der Spielerindex gültig ist, sonst false.
     */
    private static boolean isValidCurrPlayer(int currPlayer) {
        //SPIELER INDEX 0 bis 3
        return currPlayer >= MIN_CURR_PLAYER && currPlayer <= MAX_PLAYERS - 1;
    }

    /**
     * Überprüft die Liste der Spieler auf Gültigkeit.
     *
     * @param players Die Liste der Spieler.
     * @return Ein Fehlercode, falls die Spieler ungültig sind, sonst Error.NONE.
     */
    private static Error validatePlayers(List<Player> players) {
        if (players == null || players.size() < MIN_PLAYERS || players.size() > MAX_PLAYERS) {
            return Error.INVALID_PLAYER_COUNT;
        }

        // Überprüfen auf doppelte Spielernamen mit einer HashSet.
        Set<String> seenNames = new HashSet<>();

        for (Player player : players) {
            if (!isValidPlayer(player)) {
                return Error.INVALID_PLAYER_STRUCTURE;
            }
            // Überprüfen auf doppelte Namen.
            // Add gibt false zurück, wenn der Name bereits vorhanden ist.
            if (!seenNames.add(player.getName().toLowerCase())) {
                return Error.DUPLICATE_PLAYER_NAMES;
            }
        }
        return Error.NONE;
    }

    /**
     * Überprüft die Liste der Spieler auf Gültigkeit.
     *
     * @param playersNames Die Liste der Spielernamen.
     * @return Ein Fehlercode, falls die Spieler ungültig sind, sonst Error.NONE.
     */
    public static Error validatePlayer(ArrayList<String> playersNames) {
        return validatePlayers(playersNames.stream().map(Player::new).collect(Collectors.toList()));
    }

    /**
     * Prüft, ob ein einzelner Spieler gültig ist.
     *
     * @param player Der zu überprüfende Spieler.
     * @return true, wenn der Spieler gültig ist, sonst false.
     */
    private static boolean isValidPlayer(Player player) {
        return player != null && player.getName() != null && !player.getName().isEmpty()
                && player.getName().length() >= 3 && player.getPoints() != null;
    }

    /**
     * Überprüft, ob das Kartendeck gültig ist.
     *
     * @param deck Die Liste der Karten als Integer-Werte.
     * @return Ein Fehlercode, falls das Deck ungültig ist, sonst Error.NONE.
     */
    private static Error validateDeck(List<Integer> deck) {
        if (deck == null || deck.size() != DECK_SIZE) {
            return Error.INVALID_DECK_SIZE;
        }

        // Tatsächliche Verteilung der Karten im Deck
        int[] actualDistribution = new int[EXPECTED_DISTRIBUTION.length];

        for (int card : deck) {
            if (card < 0 || card >= EXPECTED_DISTRIBUTION.length) {
                //Ungültiger Kartentyp
                return Error.INVALID_CARDTYPE;
            }
            actualDistribution[card]++;
        }

        //Überprüfen, ob die tatsächliche Verteilung mit der erwarteten übereinstimmt
        for (int i = 0; i < EXPECTED_DISTRIBUTION.length; i++) {
            if (actualDistribution[i] != EXPECTED_DISTRIBUTION[i]) {
                return Error.INVALID_DECK_DISTRIBUTION;
            }
        }

        return Error.NONE;
    }

    /**
     * Überprüft, ob die gespeicherten Würfelergebnisse gültig sind.
     *
     * @param castsOfDice Die Liste der gespeicherten Würfelergebnisse.
     * @return true, wenn die Würfelergebnisse gültig sind, sonst false.
     */
    private static boolean isValidCastsOfDice(List<List<Integer>> castsOfDice) {
        if (castsOfDice == null) {
            //Optional
            return true;
        }

        for (List<Integer> diceList : castsOfDice) {
            if (diceList.size() != MAX_DICE_COUNT || !isValidDiceOrdinals(diceList)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Überprüft, ob eine Liste von Würfelwerten gültige Würfeltypen enthält.
     *
     * @param diceOrdinals Die Liste der Würfelwerte.
     * @return true, wenn alle Werte gültige Würfeltypen sind, sonst false.
     */
    private static boolean isValidDiceOrdinals(List<Integer> diceOrdinals) {
        return diceOrdinals.stream().allMatch(
                diceOrdinal -> diceOrdinal >= MIN_DICE_ORDINAL && diceOrdinal <= MAX_DICE_ORDINAL);
    }

}
