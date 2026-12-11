package logic.game;

import logic.FakeGUI;
import logic.cards.CardType;
import logic.dice.Dice;
import logic.dice.DiceType;
import logic.interfaces.GUIConnector;
import logic.players.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static logic.cards.CardType.PIRATE;
import static logic.cards.CardType.TREASUREISLAND;
import static logic.dice.DiceType.DIAMOND;
import static logic.dice.DiceType.GOLDCOIN;
import static logic.dice.DiceType.MONKEY;
import static logic.dice.DiceType.PARROT;
import static logic.dice.DiceType.SABER;
import static logic.dice.DiceType.SKULL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class EvaluateTest {

    List<Dice> dicePool = new ArrayList<>();
    ArrayList<String> players = new ArrayList<>(List.of("Toni", "Samuel"));
    GUIConnector gui = new FakeGUI();
    PiratesLogic game = new PiratesLogic(players, gui);

    /**
     * Punkte für ein Edelstein.
     */
    private static final int GEMSTONE_POINTS = 100;

    /**
     * Hilfsmethoden.
     */

    private void lockDices(List<Integer> diceIdx) {
        diceIdx.forEach(idx -> dicePool.get(idx).lock());
    }

    private List<Dice> createDicePool(List<DiceType> diceTypes) {
        return diceTypes.stream().map(Dice::new).collect(Collectors.toList());
    }

    @BeforeEach void setUp() {
        game.getPlayers().forEach(Player::resetPoints);
    }

    /**
     * Wächerin.
     */

    @Test void evaluateGuardian_1() {
        dicePool = createDicePool(
                List.of(MONKEY, MONKEY, MONKEY, PARROT, PARROT, SABER, SABER, SKULL));
        //3x MONKEY = 100.
        game = new PiratesLogic(players, 0, CardType.GUARDIAN, dicePool, gui);
        game.evaluate();
        assertEquals(100, game.getPlayers().get(0).getPoints());
    }

    @Test void evaluateGuardian_2() {
        // 3x MONKEY = 100, 3x PARROT = 100.
        dicePool = createDicePool(
                List.of(MONKEY, MONKEY, MONKEY, PARROT, PARROT, PARROT, SKULL, SKULL));
        game = new PiratesLogic(players, 0, CardType.GUARDIAN, dicePool, gui);
        game.evaluate();
        assertEquals(200, game.getPlayers().get(0).getPoints());
    }

    @Test void evaluateGuardian_3() {
        // 2x MONKEY, 2x PARROT, 2x SABER, 2x SKULL -> keine Punkte.
        dicePool =
                createDicePool(List.of(MONKEY, MONKEY, PARROT, PARROT, SABER, SABER, SKULL, SKULL));
        game = new PiratesLogic(players, 0, CardType.GUARDIAN, dicePool, gui);
        game.evaluate();
        assertEquals(0, game.getPlayers().get(0).getPoints());
    }

    @Test void evaluateGuardian_4() {
        // 5x GOLDCOIN: 500 für Kombination, 5*100 für Goldmünze.
        dicePool = createDicePool(
                List.of(GOLDCOIN, GOLDCOIN, GOLDCOIN, GOLDCOIN, GOLDCOIN, SABER, SABER));
        game = new PiratesLogic(players, 0, CardType.GUARDIAN, dicePool, gui);
        game.evaluate();
        assertEquals(1000, game.getPlayers().get(0).getPoints());
    }

    @Test void evaluateGuardian_5() {
        // 8x MONKEY: 4000 für 8er Kombination, 500 Bonus.
        dicePool = createDicePool(
                List.of(MONKEY, MONKEY, MONKEY, MONKEY, MONKEY, MONKEY, MONKEY, MONKEY));
        game = new PiratesLogic(players, 0, CardType.GUARDIAN, dicePool, gui);
        game.evaluate();
        assertEquals(4500, game.getPlayers().get(0).getPoints());
    }

    @Test void evaluateGuardian_6() {
        // 8x DIAMOND: 4000 für 8er Kombination, 8*100 für DIAMOND, 500 Bonus.
        dicePool = createDicePool(
                List.of(DIAMOND, DIAMOND, DIAMOND, DIAMOND, DIAMOND, DIAMOND, DIAMOND, DIAMOND));
        game = new PiratesLogic(players, 0, CardType.GUARDIAN, dicePool, gui);
        game.evaluate();
        assertEquals(5300, game.getPlayers().get(0).getPoints());
    }

    @Test void evaluateGuardian_7() {
        // 4x MONKEY: 200, 4x PARROT: 200 + 500 Bonus.
        dicePool = createDicePool(
                List.of(MONKEY, MONKEY, MONKEY, MONKEY, PARROT, PARROT, PARROT, PARROT));
        game = new PiratesLogic(players, 0, CardType.GUARDIAN, dicePool, gui);
        game.evaluate();
        assertEquals(900, game.getPlayers().get(0).getPoints());
    }

    @Test void evaluateGuardian_8() {
        // 2x SKULL, 3x GOLDCOIN: (100 Kombination + 300 Bonus), 2x PARROT, 1x SABER.
        dicePool = createDicePool(
                List.of(SKULL, SKULL, GOLDCOIN, GOLDCOIN, GOLDCOIN, PARROT, PARROT, SABER));
        game = new PiratesLogic(players, 0, CardType.GUARDIAN, dicePool, gui);
        game.evaluate();
        assertEquals(400, game.getPlayers().get(0).getPoints());
    }

    @Test void evaluateGuardian_9() {
        // 3x SKULL, 2x GOLDCOIN: 200 Bonus, 2x PARROT, 1x SABER
        dicePool = createDicePool(
                List.of(SKULL, SKULL, SKULL, GOLDCOIN, GOLDCOIN, PARROT, PARROT, SABER));
        game = new PiratesLogic(players, 0, CardType.GUARDIAN, dicePool, gui);
        game.evaluate();
        assertEquals(0, game.getPlayers().get(0).getPoints());
    }

    /**
     * Schatzkiste.
     */

    @Test void evaluateTreasureIsland_1() {
        // 4x DIAMOND: 4er Kombi (200) + 4*Bonus (400),
        // 3x GOLDCOIN: 3er Kombi (100) + 3*Bonus (300)
        dicePool = createDicePool(
                List.of(DIAMOND, DIAMOND, DIAMOND, DIAMOND, GOLDCOIN, GOLDCOIN, GOLDCOIN, SABER));
        game = new PiratesLogic(players, 0, TREASUREISLAND, dicePool, gui);
        //sichern. 3 Goldmünzen.
        game.moveDices(List.of(4, 5, 6));
        game.evaluate();
        assertEquals(1000, game.getPlayers().get(0).getPoints());
    }

    @Test public void evaluateTreasureIsland_2() {

        dicePool = createDicePool(
                List.of(GOLDCOIN, GOLDCOIN, GOLDCOIN, SKULL, SKULL, SKULL, SABER, SABER));
        //3 gesicherte Goldmünzen.
        lockDices(List.of(0, 1, 2));
        game = new PiratesLogic(players, 0, TREASUREISLAND, dicePool, gui);
        //moveDice ist hier nicht möglich, weil bei 3+ Skulls keine
        //Würfelbewegungen (schützen/sichern) möglich sind.
        game.evaluate();
        //3x GoldCoin = 100 + 300
        assertEquals(400, game.getPlayers().get(0).getPoints());
    }

    @Test public void evaluateTreasureIsland_3() {
        //4 Diamanten, die anderen Würfel geben keine Punkte für die Wertung.
        dicePool = createDicePool(
                List.of(DIAMOND, DIAMOND, DIAMOND, DIAMOND, SKULL, SKULL, SABER, SABER));
        game = new PiratesLogic(players, 0, TREASUREISLAND, dicePool, gui);
        game.evaluate();
        //4x Diamanten = 200 + 400
        assertEquals(600, game.getPlayers().get(0).getPoints());
    }

    @Test public void evaluateTreasureIsland_4() {
        //0 gesicherten Würfeln, 3 Totenköpfe, 2 Goldmünzen, die anderen Würfel geben keine Punkte für die Wertung.
        dicePool = createDicePool(
                List.of(SKULL, SKULL, SKULL, GOLDCOIN, GOLDCOIN, MONKEY, SABER, SABER));
        game = new PiratesLogic(players, 0, TREASUREISLAND, dicePool, gui);
        game.evaluate();
        //Bei 3 Totenköpfen und mehr nichts gesichert.
        assertEquals(0, game.getPlayers().get(0).getPoints());
    }

    /**
     * Diamanten-Karte.
     */

    @Test public void evaluateDiamond_1() {
        dicePool = createDicePool(
                List.of(DIAMOND, DIAMOND, DIAMOND, DIAMOND, SABER, SABER, PARROT, PARROT));
        game = new PiratesLogic(players, 0, CardType.DIAMOND, dicePool, gui);
        game.evaluate();
        //5x DIAMOND = 1000.
        assertEquals(1000, game.getPlayers().get(0).getPoints());
    }

    @Test public void evaluateDiamond_2() {
        dicePool = createDicePool(
                List.of(DIAMOND, DIAMOND, DIAMOND, DIAMOND, GOLDCOIN, GOLDCOIN, GOLDCOIN, PARROT));
        game = new PiratesLogic(players, 0, CardType.DIAMOND, dicePool, gui);
        game.evaluate();
        //3x GOLDCOIN = 400.
        //5x DIAMOND = 1000.
        assertEquals(1400, game.getPlayers().get(0).getPoints());

    }

    /**
     * Piratenschiff.
     */

    @Test public void evaluatePirateShip3_2Sabers() {
        dicePool = createDicePool(
                List.of(SABER, SABER, GOLDCOIN, GOLDCOIN, PARROT, PARROT, SKULL, SKULL));
        game = new PiratesLogic(players, 0, CardType.PIRATESHIP3, dicePool, gui);
        game.evaluate();
        //Anzahl an Sabers nicht erfüllt.
        assertEquals(-500, game.getPlayers().get(0).getPoints());
    }

    @Test public void evaluatePirateShip3_3Sabers() {
        dicePool = createDicePool(
                List.of(SABER, SABER, SABER, GOLDCOIN, GOLDCOIN, PARROT, SKULL, SKULL));
        game = new PiratesLogic(players, 0, CardType.PIRATESHIP3, dicePool, gui);
        game.evaluate();
        //500 Bonus.
        //3x SABER = 100.
        //2x GOLDCOIN = 200.
        assertEquals(800, game.getPlayers().get(0).getPoints());
    }

    @Test public void evaluatePirateShip3_3Sabers_3Skulls() {
        dicePool =
                createDicePool(List.of(SABER, SABER, SABER, SKULL, SKULL, SKULL, PARROT, PARROT));
        game = new PiratesLogic(players, 0, CardType.PIRATESHIP3, dicePool, gui);
        game.evaluate();
        //Nicht freiwillig beendet.
        assertEquals(-500, game.getPlayers().get(0).getPoints());
    }

    /**
     * Volle Schatzkiste.
     */
    @Test public void evaluateFullTreasure_GemstoneCard_With_7ScoringDices() {
        //Eine Edelsteinkarte + 7 punktträchtigen Würfel.
        dicePool = createDicePool(
                List.of(GOLDCOIN, GOLDCOIN, GOLDCOIN, DIAMOND, DIAMOND, DIAMOND, DIAMOND, MONKEY));
        game = new PiratesLogic(players, 0, CardType.GOLDCOIN, dicePool, gui);
        game.evaluate();
        //Kein Bonus, da Edelsteinkarten bei der vollen Schatzkiste nicht mitzählen..
        //4x DIAMOND = 600.
        //4x GOLDCOIN = 600.
        assertEquals(1200, game.getPlayers().get(0).getPoints());
    }

    @Test public void evaluateFullTreasure_Skull1Card() {
        //8 scoring Dices.
        dicePool = createDicePool(
                List.of(GOLDCOIN, GOLDCOIN, GOLDCOIN, DIAMOND, DIAMOND, DIAMOND, DIAMOND, DIAMOND));
        game = new PiratesLogic(players, 0, CardType.SKULL1, dicePool, gui);
        game.evaluate();
        //Kein Bonus, da ein Skull vorhanden.
        //3x GOLDCOIN = 400.
        //5x DIAMOND = 1000.
        assertEquals(1400, game.getPlayers().get(0).getPoints());
    }

    @Test public void evaluateFullTreasure_Skull2Card() {
        //8 scoring Dices.
        dicePool = createDicePool(
                List.of(GOLDCOIN, GOLDCOIN, GOLDCOIN, DIAMOND, DIAMOND, DIAMOND, DIAMOND, DIAMOND));
        game = new PiratesLogic(players, 0, CardType.SKULL2, dicePool, gui);
        game.evaluate();
        //Kein Bonus, da ein Skull vorhanden.
        //3x GOLDCOIN = 400.
        //5x DIAMOND = 1000.
        assertEquals(1400, game.getPlayers().get(0).getPoints());
    }

    @Test public void evaluateFullTreasure_PirateShip2_Penalty() {
        //8 scoring Dices.
        dicePool = createDicePool(
                List.of(GOLDCOIN, GOLDCOIN, GOLDCOIN, DIAMOND, DIAMOND, DIAMOND, DIAMOND, DIAMOND));
        game = new PiratesLogic(players, 0, CardType.PIRATESHIP2, dicePool, gui);
        game.evaluate();
        //Null Punkte für den Wurf. Abzug, da nicht mindestens 2 Sabers gewürfelt.
        //3x GOLDCOIN = 400.
        //5x DIAMOND = 1000.
        assertEquals(-300, game.getPlayers().get(0).getPoints());
    }

    @Test public void evaluateFullTreasure_PirateShip2_With_Bonus1() {
        //8 scoring Dices.
        dicePool = createDicePool(
                List.of(SABER, SABER, SABER, DIAMOND, DIAMOND, DIAMOND, DIAMOND, DIAMOND));
        game = new PiratesLogic(players, 0, CardType.PIRATESHIP2, dicePool, gui);
        game.evaluate();
        //300 Pirateship Bonus.
        //500 FullTreasure.
        //5x DIAMOND = 1000.
        //3x SABER = 100.
        assertEquals(1900, game.getPlayers().get(0).getPoints());
    }

    @Test public void evaluateFullTreasure_PirateShip2_With_Bonus2() {
        //8 scoring Dices.
        dicePool = createDicePool(
                List.of(SABER, SABER, DIAMOND, DIAMOND, DIAMOND, DIAMOND, DIAMOND, GOLDCOIN));
        game = new PiratesLogic(players, 0, CardType.PIRATESHIP2, dicePool, gui);
        game.evaluate();
        //300 Pirateship Bonus.
        //500 FullTreasure.
        //5x DIAMOND = 1000.
        //1x GOLDCOIN = 100.
        assertEquals(1900, game.getPlayers().get(0).getPoints());
    }

    @Test public void evaluateFullTreasure_AnimalsCard1() {
        dicePool = createDicePool(
                List.of(MONKEY, MONKEY, MONKEY, MONKEY, PARROT, PARROT, PARROT, PARROT));
        game = new PiratesLogic(players, 0, CardType.ANIMALS, dicePool, gui);
        game.evaluate();
        //8x Animals = 4000.
        //8 Scoring Dices = 500 Bonus.
        assertEquals(4500, game.getPlayers().get(0).getPoints());
    }

    @Test public void evaluateFullTreasure_AnimalsCard2() {
        dicePool = createDicePool(
                List.of(MONKEY, MONKEY, PARROT, GOLDCOIN, GOLDCOIN, GOLDCOIN, GOLDCOIN, GOLDCOIN));
        game = new PiratesLogic(players, 0, CardType.ANIMALS, dicePool, gui);
        game.evaluate();
        //3x Animals = 100.
        //5x Goldcoins = 500 + 500.
        //8 Scoring Dices = 500 Bonus.
        assertEquals(1600, game.getPlayers().get(0).getPoints());
    }

    @Test public void evaluateFullTreasure_TreasureIsland() {
        dicePool = createDicePool(
                List.of(MONKEY, MONKEY, MONKEY, GOLDCOIN, GOLDCOIN, GOLDCOIN, GOLDCOIN, GOLDCOIN));

        game = new PiratesLogic(players, 0, TREASUREISLAND, dicePool, gui);
        game.evaluate();
        //Alle schützen.
        game.moveDices(List.of(0, 1, 2, 3, 4, 5, 6, 7));
        //3x Monkeys = 100.
        //5x Goldcoins = 500 + 500.
        //8 Scoring Dices = 500 Bonus.
        assertEquals(1600, game.getPlayers().get(0).getPoints());
    }

    /**
     * Piraten-Karte.
     */

    @Test public void evaluatePirateCard_With_FullTreasure() {
        //Bonus soll auch mit verdoppelt werden.
        dicePool = createDicePool(
                List.of(MONKEY, MONKEY, MONKEY, GOLDCOIN, GOLDCOIN, GOLDCOIN, GOLDCOIN, GOLDCOIN));
        game = new PiratesLogic(players, 0, CardType.PIRATE, dicePool, gui);
        game.evaluate();
        //3x Monkeys = 100.
        //5x GoldCoins = 500 + 500.
        //8 Scoring Dices = 500 Bonus.
        //2*1600 = 3200
        assertEquals(3200, game.getPlayers().get(0).getPoints());
    }

    @Test public void evaluatePirateCard_SkullIsland() {
        dicePool = createDicePool(
                List.of(MONKEY, MONKEY, MONKEY, GOLDCOIN, SKULL, SKULL, SKULL, SKULL));
        game = new PiratesLogic(players, 0, PIRATE, dicePool, gui);
        game.evaluateSkullIsland(4);
        //4 Skulls
        // 2* 100 * 4 = 800 Abzug.
        assertEquals(-800, game.getPlayers().get(1).getPoints());
    }

    /**
     * Piraten-Magie.
     */

    @Test public void evaluatePirateMagic_Diamonds() {
        dicePool = createDicePool(
                List.of(DIAMOND, DIAMOND, DIAMOND, DIAMOND, DIAMOND, DIAMOND, DIAMOND, DIAMOND));
        //8xDiamonds + 1 DM Karte.
        assertTrue(game.hasPirateMagicCombination(dicePool, CardType.DIAMOND));

    }

    @Test public void evaluatePirateMagic_GoldCoins() {
        dicePool = createDicePool(
                List.of(GOLDCOIN, GOLDCOIN, GOLDCOIN, GOLDCOIN, GOLDCOIN, GOLDCOIN, GOLDCOIN,
                        GOLDCOIN));
        //8xGoldCoins + 1 GoldCoin Karte.
        assertTrue(game.hasPirateMagicCombination(dicePool, CardType.GOLDCOIN));
    }

    @Test public void evaluatePirateMagic_Skull1() {
        dicePool = createDicePool(List.of(SKULL, SKULL, SKULL, SKULL, SKULL, SKULL, SKULL, SKULL));
        //8xSKULL+ 1 SKULL1 Karte.
        assertTrue(game.hasPirateMagicCombination(dicePool, CardType.SKULL1));
    }

    @Test public void evaluatePirateMagic_Skull2Card_9Dices() {
        dicePool = createDicePool(List.of(SKULL, SKULL, SKULL, SKULL, SKULL, SKULL, SKULL, PARROT));
        //7xSKULL+ 2 SKULL2 Karte.
        assertTrue(game.hasPirateMagicCombination(dicePool, CardType.SKULL2));
    }

    @Test public void evaluatePirateMagic_Skull2Card_10Dices() {
        dicePool = createDicePool(List.of(SKULL, SKULL, SKULL, SKULL, SKULL, SKULL, SKULL, SKULL));
        //8xSKULL+ 2 SKULL2 Karte.
        assertTrue(game.hasPirateMagicCombination(dicePool, CardType.SKULL2));
    }

    /**
     * Auswertung Kombination.
     */

    @Test void evaluateCombination_nonGemstoneThree() {
        int result = game.evaluateHelper(DiceType.MONKEY, 3);
        assertEquals(100, result);
    }

    @Test void evaluateCombination_nonGemstoneFour() {
        int result = game.evaluateHelper(DiceType.MONKEY, 4);
        assertEquals(200, result);
    }

    @Test void evaluateCombination_gemstoneBelowMinimum() {
        int result = game.evaluateHelper(DiceType.DIAMOND, 2);
        assertEquals(2 * GEMSTONE_POINTS, result);
    }

    @Test void evaluateCombination_gemstoneAtMinimum() {
        int result = game.evaluateHelper(DiceType.DIAMOND, 3);
        assertEquals(3 * GEMSTONE_POINTS + 100, result);
    }

    @Test void evaluateCombination_goldCoinCombination() {
        int result = game.evaluateHelper(DiceType.GOLDCOIN, 5);
        assertEquals(5 * GEMSTONE_POINTS + 500, result);
    }

}
