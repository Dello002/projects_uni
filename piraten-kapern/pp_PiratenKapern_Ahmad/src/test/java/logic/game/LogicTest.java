package logic.game;

import logic.FakeGUI;
import logic.cards.CardType;
import logic.dice.Dice;
import logic.dice.DiceType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static logic.dice.DiceType.GOLDCOIN;
import static logic.dice.DiceType.MONKEY;
import static logic.dice.DiceType.SKULL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LogicTest {

    ArrayList<String> players = new ArrayList<>(List.of("Toni", "Max"));
    FakeGUI gui = new FakeGUI();
    PiratesLogic game = new PiratesLogic(players, gui);
    private List<Dice> dicePool;

    @BeforeEach void setUp() {
        dicePool = new ArrayList<>();

    }

    private List<Dice> createDicePool(List<DiceType> diceTypes) {
        return diceTypes.stream().map(Dice::new).collect(Collectors.toList());
    }

    private void generateDice(DiceType diceType, Integer count, List<Dice> diceList) {
        for (int i = 0; i < count; i++) {
            diceList.add(new Dice(diceType));
        }
    }

    @Test public void canRollAllDiamonds() {
        List<Dice> dicePool = new ArrayList<>();
        generateDice(DiceType.DIAMOND, 8, dicePool);
        assertEquals(8, dicePool.size());
        assertTrue(game.canRoll(dicePool));
    }

    @Test public void canRollAllSkulls() {

        List<Dice> dicePool = new ArrayList<>();
        generateDice(SKULL, 8, dicePool);

        assertEquals(8, dicePool.size());
        assertFalse(game.canRoll(dicePool));
    }

    @Test public void canRollAllDiceLocked() {
        List<Dice> dicePool = new ArrayList<>();
        generateDice(MONKEY, 8, dicePool);
        dicePool.forEach(Dice::lock);

        assertEquals(8, dicePool.size());
        assertFalse(game.canRoll(dicePool));
    }

    @Test public void canRollOnDiceUnlocked() {
        generateDice(MONKEY, 4, dicePool);
        dicePool.forEach(Dice::lock);
        generateDice(SKULL, 3, dicePool);
        generateDice(DiceType.PARROT, 1, dicePool);
        //[MK, MK, MK, MK, SK, SK, SK, PR]
        //[ X,  X,  X,  X,  X,  X,  X,   ] locked
        assertEquals(8, dicePool.size());
        assertFalse(game.canRoll(dicePool));
    }

    @Test public void canRollTwoDiceUnlocked() {
        generateDice(MONKEY, 6, dicePool);
        dicePool.forEach(Dice::lock);
        generateDice(DiceType.PARROT, 2, dicePool);
        //[MK, MK, MK, MK, MK, MK, PR, PR]
        //[ X,  X,  X,  X,  X,  X,   ,   ] locked
        assertEquals(8, dicePool.size());
        assertTrue(game.canRoll(dicePool));
    }

    @Test public void generateDicePool() {
        generateDice(DiceType.GOLDCOIN, 8, dicePool);
        //[GC, GC, GC, GC, GC, GC, GC, GC] + GOLDCOIN Card
        assertEquals(8, dicePool.size());
        assertTrue(game.hasPirateMagicCombination(dicePool, CardType.GOLDCOIN));
    }

    @BeforeEach void setUp2() {
        dicePool = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            dicePool.add(new Dice());
        }
    }

    @Test public void initializeDicePool_UseStoredRolls() {
        List<List<Dice>> castOfDices = new ArrayList<>();
        List<Dice> storedRoll = List.of(new Dice(DiceType.SABER), new Dice(DiceType.PARROT));

        castOfDices.add(storedRoll);
        List<Dice> result = game.initializeDicePool(castOfDices, dicePool);
        // Prüfen, ob die gespeicherten Würfel übernommen wurden.
        assertEquals(storedRoll.size(), result.size());
        assertEquals(storedRoll.get(0).getType(), result.get(0).getType());
        assertEquals(storedRoll.get(1).getType(), result.get(1).getType());

        // Prüfen, ob `castOfDices` nach der Verwendung leer ist.
        assertTrue(castOfDices.isEmpty());

    }

    @Test void rollNewDice() {
        List<List<Dice>> castOfDices = new ArrayList<>();
        List<Dice> result = game.initializeDicePool(castOfDices, dicePool);

        assertEquals(dicePool.size(), result.size());
        // Alle Würfel müssen gewürfelt sein
        assertTrue(result.stream().allMatch(d -> d.getType() != null));
    }

    @Test void emptyCastOfDices() {
        List<List<Dice>> castOfDices = new ArrayList<>();
        List<Dice> originalPool = new ArrayList<>(dicePool);
        List<Dice> result = game.initializeDicePool(castOfDices, dicePool);
        assertEquals(originalPool.size(), result.size());
        assertTrue(result.stream().allMatch(d -> d.getType() != null && !d.isLocked()));
    }

    @Test void nullCastOfDices() {
        List<Dice> result = game.initializeDicePool(null, dicePool);
        assertEquals(dicePool.size(), result.size());
        assertTrue(result.stream().allMatch(d -> d.getType() != null));
    }

    /**
     * Spielsituationen.
     */

    @Test void guardianEffect_SkullRoll() {
        dicePool = createDicePool(
                List.of(MONKEY, MONKEY, MONKEY, GOLDCOIN, SKULL, GOLDCOIN, GOLDCOIN, GOLDCOIN));
        game = new PiratesLogic(players, 0, CardType.GUARDIAN, dicePool, gui);
        Dice skull = dicePool.get(4);
        //Skull wieder gewürfelt.
        game.moveDice(4);
        assertFalse(game.getDicePool().get(4).isLocked());
        assertNotEquals(skull, game.getDicePool().get(4));
    }

    @Test void lockAllDicesExceptSkull() {
        dicePool = createDicePool(
                List.of(MONKEY, MONKEY, MONKEY, GOLDCOIN, SKULL, GOLDCOIN, GOLDCOIN, GOLDCOIN));
        game = new PiratesLogic(players, 0, CardType.GUARDIAN, dicePool, gui);
        //Alle schützen.
        game.moveDices(List.of(0, 1, 2, 3, 4, 5, 6, 7));
        assertEquals(7, game.getDicePool().stream().filter(Dice::isLocked).count());
    }

    @Test void countSkulls_Skull2() {
        dicePool = createDicePool(
                List.of(MONKEY, MONKEY, MONKEY, GOLDCOIN, SKULL, GOLDCOIN, GOLDCOIN, GOLDCOIN));
        game = new PiratesLogic(players, 0, CardType.SKULL2, dicePool, gui);
        assertEquals(3, game.countSkulls());
    }

    @Test void countSkulls_Skull1() {
        dicePool = createDicePool(
                List.of(MONKEY, MONKEY, MONKEY, GOLDCOIN, SKULL, GOLDCOIN, GOLDCOIN, GOLDCOIN));
        game = new PiratesLogic(players, 0, CardType.SKULL1, dicePool, gui);
        assertEquals(2, game.countSkulls());
    }

}
