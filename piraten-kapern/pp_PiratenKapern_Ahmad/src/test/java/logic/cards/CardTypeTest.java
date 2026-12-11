package logic.cards;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CardTypeTest {

    @Test void bonusIsCorrect() {
        assertEquals(300, CardType.PIRATESHIP2.getBonus());
        assertEquals(500, CardType.PIRATESHIP3.getBonus());
        assertEquals(1000, CardType.PIRATESHIP4.getBonus());
        assertEquals(0, CardType.GUARDIAN.getBonus());
    }

    @Test void skullCardIsTrue() {
        assertTrue(CardType.SKULL1.isSkullCard());
        assertTrue(CardType.SKULL2.isSkullCard());
    }

    @Test void skullCardIsFalse() {
        assertFalse(CardType.PIRATE.isSkullCard());
        assertFalse(CardType.DIAMOND.isSkullCard());
    }

    @Test void sabersRequiredIsCorrect() {
        assertEquals(2, CardType.PIRATESHIP2.getRequiredSabers());
        assertEquals(3, CardType.PIRATESHIP3.getRequiredSabers());
        assertEquals(4, CardType.PIRATESHIP4.getRequiredSabers());
        assertEquals(-1, CardType.GUARDIAN.getRequiredSabers());
    }

    @Test void gemstoneIsTrue() {
        assertTrue(CardType.GOLDCOIN.isGemstone());
        assertTrue(CardType.DIAMOND.isGemstone());
    }

    @Test void gemstoneIsFalse() {
        assertFalse(CardType.PIRATE.isGemstone());
        assertFalse(CardType.SKULL1.isGemstone());
    }

    @Test void pirateShipIsTrue() {
        assertTrue(CardType.PIRATESHIP2.isPirateShip());
        assertTrue(CardType.PIRATESHIP3.isPirateShip());
        assertTrue(CardType.PIRATESHIP4.isPirateShip());
    }

    @Test void pirateShipIsFalse() {
        assertFalse(CardType.PIRATE.isPirateShip());
        assertFalse(CardType.DIAMOND.isPirateShip());
    }
}
