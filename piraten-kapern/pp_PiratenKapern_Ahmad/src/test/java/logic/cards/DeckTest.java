package logic.cards;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeckTest {

    private Deck deck;

    @BeforeEach void setup() {
        deck = new Deck();
    }

    @Test void initialization_HasCorrectNumberOfCards() {
        List<CardType> cards = deck.getCards();
        assertEquals(35, cards.size());
        assertEquals(4, Collections.frequency(cards, CardType.ANIMALS));
        assertEquals(4, Collections.frequency(cards, CardType.DIAMOND));
        assertEquals(4, Collections.frequency(cards, CardType.GOLDCOIN));
        assertEquals(4, Collections.frequency(cards, CardType.GUARDIAN));
        assertEquals(4, Collections.frequency(cards, CardType.PIRATE));
        assertEquals(4, Collections.frequency(cards, CardType.TREASUREISLAND));
        assertEquals(3, Collections.frequency(cards, CardType.SKULL1));
        assertEquals(2, Collections.frequency(cards, CardType.SKULL2));
        assertEquals(2, Collections.frequency(cards, CardType.PIRATESHIP2));
        assertEquals(2, Collections.frequency(cards, CardType.PIRATESHIP3));
        assertEquals(2, Collections.frequency(cards, CardType.PIRATESHIP4));
    }

    @Test void drawCard_RotatesCardToEnd() {
        List<CardType> initialCards = deck.getCards();
        CardType firstCard = initialCards.get(0);
        CardType drawnCard = deck.drawCard();
        assertEquals(firstCard, drawnCard);
        List<CardType> newCards = deck.getCards();
        assertEquals(35, newCards.size());
        assertEquals(firstCard, newCards.get(newCards.size() - 1));
        assertEquals(initialCards.get(1), newCards.get(0));
    }

    @Test void toIntegerList_ReturnsCorrectSizeAndValues() {
        List<Integer> integerList = deck.toIntegerList();
        assertEquals(35, integerList.size());
        for (int i : integerList) {
            assertTrue(i >= 0 && i < CardType.values().length);
        }
    }

    @Test void fromIntegerList_RebuildsDeckCorrectly() {
        List<Integer> integerList = deck.toIntegerList();
        Deck newDeck = new Deck();
        newDeck.fromIntegerList(integerList);
        Collections.rotate(integerList, 1);
        assertEquals(integerList, newDeck.toIntegerList());
    }

    @Test void drawCard_FromEmptyDeck_ReinitializesDeck() {
        deck.fromIntegerList(new ArrayList<>());
        CardType drawnCard = deck.drawCard();
        List<CardType> cards = deck.getCards();
        assertEquals(35, cards.size());
        assertNotNull(drawnCard);
    }
}
