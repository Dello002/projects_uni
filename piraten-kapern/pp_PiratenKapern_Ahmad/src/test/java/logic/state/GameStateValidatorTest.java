package logic.state;

import logic.players.Player;
import logic.errors.Error;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GameStateValidatorTest {

    /**
     * Hilfsmethoden.
     */

    private GameState createValidGameState() {
        return new GameState(1, createValidPlayers(), createValidDeck(), createValidCastsOfDice());
    }

    private List<Player> createValidPlayers() {
        return new ArrayList<>(
                Arrays.asList(new Player("Jack Sparrow", 200), new Player("Hooky", 0),
                        new Player("Blackbeard", 0)));
    }

    private List<Integer> createValidDeck() {
        return new ArrayList<>(
                Arrays.asList(10, 1, 0, 0, 1, 1, 10, 4, 8, 2, 3, 6, 0, 8, 5, 9, 10, 4, 9, 0, 10, 3,
                        4, 7, 2, 3, 8, 4, 1, 7, 2, 6, 2, 5, 3));
    }

    private List<List<Integer>> createValidCastsOfDice() {
        return new ArrayList<>(Arrays.asList(new ArrayList<>(Arrays.asList(0, 1, 2, 3, 4, 5, 0, 1)),
                new ArrayList<>(Arrays.asList(1, 1, 1, 1, 1, 1, 1, 1))));
    }

    @Test void validate_ValidGameState() {
        GameState gameState = createValidGameState();
        assertEquals(Error.NONE, GameStateValidator.validateGameState(gameState));
    }

    @Test void validate_NullGameState() {
        assertEquals(Error.GAME_STATE_NULL, GameStateValidator.validateGameState(null));
    }

    @Test void validate_InvalidPlayerCount() {
        GameState gameState = createValidGameState();
        gameState.getPlayers().remove(0);
        gameState.getPlayers().remove(1);
        assertEquals(Error.INVALID_PLAYER_COUNT, GameStateValidator.validateGameState(gameState));
    }

    @Test void validate_DuplicatePlayerNames() {
        GameState gameState = createValidGameState();
        gameState.getPlayers().add(new Player("Jack Sparrow"));
        assertEquals(Error.DUPLICATE_PLAYER_NAMES, GameStateValidator.validateGameState(gameState));
    }

    @Test void validate_InvalidDeckSize() {
        GameState gameState = createValidGameState();
        gameState.getDeck().remove(0); // Deckgröße ändern
        assertEquals(Error.INVALID_DECK_SIZE, GameStateValidator.validateGameState(gameState));
    }

    @Test void validate_InvalidCardTypes() {
        GameState gameState = createValidGameState();
        gameState.getDeck().set(0, 99);
        assertEquals(Error.INVALID_CARDTYPE, GameStateValidator.validateGameState(gameState));
    }

    @Test void validate_InvalidDiceCasts() {
        GameState gameState = createValidGameState();
        gameState.getCastsOfDiceInt().get(0).set(0, 99);
        assertEquals(Error.INVALID_CASTS_OF_DICE, GameStateValidator.validateGameState(gameState));
    }

    @Test void validate_invalidPlayerStructure() {
        // Spieler mit ungültigen Namen (leer oder weniger als 3 Zeichen)
        List<Player> players = new ArrayList<>(
                Arrays.asList(new Player("J", 100), new Player("", 200),
                        new Player("Blackbeard", 300)));

        GameState gameState =
                new GameState(1, players, createValidDeck(), createValidCastsOfDice());

        Error result = GameStateValidator.validateGameState(gameState);

        assertEquals(Error.INVALID_PLAYER_STRUCTURE, result);
    }

    @Test void validate_invalidDeckDistribution() {
        // Ungültige Kartenverteilung, hier sind alle Karten "0"
        List<Integer> invalidDeck = new ArrayList<>(Collections.nCopies(35, 0));

        GameState gameState =
                new GameState(1, createValidPlayers(), invalidDeck, createValidCastsOfDice());

        Error result = GameStateValidator.validateGameState(gameState);

        assertEquals(Error.INVALID_DECK_DISTRIBUTION, result);
    }

    @Test void validate_invalidCardType() {
        List<Integer> deck = createValidDeck();
        // Ungültige Kartentypen
        deck.set(0, -1);
        deck.set(5, 99);

        GameState gameState =
                new GameState(1, createValidPlayers(), deck, createValidCastsOfDice());

        Error result = GameStateValidator.validateGameState(gameState);

        assertEquals(Error.INVALID_CARDTYPE, result);
    }

}
