package logic.state;

import logic.cards.Deck;
import logic.dice.Dice;
import logic.errors.Error;
import logic.players.Player;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class GameStateTest {

    @Test void loadValidGameState() {
        File file = new File("src/test/java/logic/files/gamestate_valid.json");
        LoadResult result = GameState.loadGameState(file);
        assertEquals(Error.NONE, result.error());

        GameState state = result.gameState();
        assertNotNull(state);

        assertEquals(1, state.getCurrPlayer());

        List<Player> players = state.getPlayers();
        assertEquals(3, players.size());
        assertEquals("Jack Sparrow", players.get(0).getName());
        assertEquals(200, players.get(0).getPoints());

        List<Integer> deck = state.getDeck();
        assertEquals(35, deck.size());

        List<List<Integer>> casts = state.getCastsOfDiceInt();
        assertNotNull(casts);
        assertEquals(2, casts.size());
    }

    @Test void loadGameStateMissingCastsOfDice() {
        File file = new File("src/test/java/logic/files/gamestate_missing_casts.json");
        LoadResult result = GameState.loadGameState(file);
        assertEquals(Error.NONE, result.error());
        GameState state = result.gameState();
        assertNotNull(state);
        //CastsOfDice muss null sein.
        assertNull(state.getCastsOfDice());
    }

    @Test void saveAndReloadGameState() {
        Player p1 = new Player("Alice", 100);
        Player p2 = new Player("Bob", 150);
        List<Player> players = List.of(p1, p2);
        Deck cardDeck = new Deck();
        List<Integer> deck = cardDeck.toIntegerList();
        List<List<Integer>> castsOfDice =
                List.of(List.of(0, 1, 2, 3, 4, 5, 2, 2), List.of(0, 2, 5, 4, 3, 2, 1, 0));
        GameState state = new GameState(1, players, deck, castsOfDice);

        //Spielstand speichern.
        File tempFile = new File("src/test/java/logic/files/temp_gamestate.json");
        Error saveError = state.saveGameState(tempFile);
        assertEquals(Error.NONE, saveError);

        //Spielstand laden.
        LoadResult loadResult = GameState.loadGameState(tempFile);
        assertEquals(Error.NONE, loadResult.error());
        GameState loadedState = loadResult.gameState();
        assertNotNull(loadedState);
        assertEquals(state.getCurrPlayer(), loadedState.getCurrPlayer());
        assertEquals(state.getPlayers().size(), loadedState.getPlayers().size());
        assertEquals(state.getDeck(), loadedState.getDeck());
        assertEquals(state.getCastsOfDiceInt(), loadedState.getCastsOfDiceInt());

        //Casts überprüfen.
        List<List<Dice>> diceCasts = loadedState.getCastsOfDice();
        assertNotNull(diceCasts);
        assertEquals(2, diceCasts.size());
    }

    @Test void loadInvalidCurrPlayer() {
        File file = new File("src/test/java/logic/files/gamestate_invalid_currPlayer.json");
        LoadResult res = GameState.loadGameState(file);
        assertEquals(Error.INVALID_CURR_PLAYER, res.error());
        assertNull(res.gameState());
    }

    @Test void loadInvalidPlayerCount() {
        File file = new File("src/test/java/logic/files/gamestate_invalid_player_count.json");
        LoadResult res = GameState.loadGameState(file);
        assertEquals(Error.INVALID_PLAYER_COUNT, res.error());
        assertNull(res.gameState());
    }

    @Test void loadInvalidPlayerStructure() {
        File file = new File("src/test/java/logic/files/gamestate_invalid_player_structure.json");
        LoadResult res = GameState.loadGameState(file);
        assertEquals(Error.INVALID_PLAYER_STRUCTURE, res.error());
        assertNull(res.gameState());
    }

    @Test void loadDuplicatePlayerNames() {
        File file = new File("src/test/java/logic/files/gamestate_duplicate_player_names.json");
        LoadResult res = GameState.loadGameState(file);
        assertEquals(Error.DUPLICATE_PLAYER_NAMES, res.error());
        assertNull(res.gameState());
    }

    @Test void loadInvalidDeckSize() {
        File file = new File("src/test/java/logic/files/gamestate_invalid_deck_size.json");
        LoadResult res = GameState.loadGameState(file);
        assertEquals(Error.INVALID_DECK_SIZE, res.error());
        assertNull(res.gameState());
    }

    @Test void loadInvalidCardtype() {
        File file = new File("src/test/java/logic/files/gamestate_invalid_cardtype.json");
        LoadResult res = GameState.loadGameState(file);
        assertEquals(Error.INVALID_CARDTYPE, res.error());
        assertNull(res.gameState());
    }

    @Test void loadInvalidDeckDistribution() {
        File file = new File("src/test/java/logic/files/gamestate_invalid_deck_distribution.json");
        LoadResult res = GameState.loadGameState(file);
        assertEquals(Error.INVALID_DECK_DISTRIBUTION, res.error());
        assertNull(res.gameState());
    }

    @Test void loadInvalidCastsOfDice() {
        File file = new File("src/test/java/logic/files/gamestate_invalid_casts_of_dice.json");
        LoadResult res = GameState.loadGameState(file);
        assertEquals(Error.INVALID_CASTS_OF_DICE, res.error());
        assertNull(res.gameState());
    }

    @Test void loadNullState() {
        File file = new File("src/test/java/logic/files/gamestate_invalid.json");
        LoadResult res = GameState.loadGameState(file);
        assertEquals(Error.GAME_STATE_NULL, res.error());
        assertNull(res.gameState());
    }

}
