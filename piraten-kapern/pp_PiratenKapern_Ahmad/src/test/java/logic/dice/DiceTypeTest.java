package logic.dice;

import logic.cards.CardType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DiceTypeTest {

    @Test void gemstoneIsTrue() {
        assertTrue(DiceType.DIAMOND.isGemstone());
        assertTrue(DiceType.GOLDCOIN.isGemstone());
    }

    @Test void gemstoneIsFalse() {
        assertFalse(DiceType.PARROT.isGemstone());
        assertFalse(DiceType.SKULL.isGemstone());
    }

    @Test void animalIsTrue() {
        assertTrue(DiceType.PARROT.isAnimal());
        assertTrue(DiceType.MONKEY.isAnimal());
    }

    @Test void animalIsFalse() {
        assertFalse(DiceType.DIAMOND.isAnimal());
        assertFalse(DiceType.SABER.isAnimal());
    }

    @Test void cardToDiceTypeIsCorrect() {
        assertEquals(DiceType.DIAMOND, DiceType.getCorrespondingDiceType(CardType.DIAMOND));
        assertEquals(DiceType.GOLDCOIN, DiceType.getCorrespondingDiceType(CardType.GOLDCOIN));
        assertEquals(DiceType.SKULL, DiceType.getCorrespondingDiceType(CardType.SKULL1));
        assertEquals(DiceType.SKULL, DiceType.getCorrespondingDiceType(CardType.SKULL2));
    }

    @Test void cardToDiceTypeIsNull() {
        assertNull(DiceType.getCorrespondingDiceType(CardType.PIRATE));
        assertNull(DiceType.getCorrespondingDiceType(CardType.PIRATESHIP2));
    }
}
