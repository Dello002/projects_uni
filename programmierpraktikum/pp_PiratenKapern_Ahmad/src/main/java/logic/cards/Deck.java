package logic.cards;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Repräsentiert ein Deck aus Karten für das Spiel.
 * Enthält Methoden zum Initialisieren, Ziehen der Karten.
 *
 * @author Dalshad Ahmad
 */
public class Deck {

    /**
     * Kartenstapel.
     */
    private Deque<CardType> cards;

    /**
     * Erstellt ein neues Deck und initialisiert die Karten.
     */
    public Deck() {
        this.cards = new ArrayDeque<>();
        initializeDeck();
    }

    /**
     * Initialisiert das Deck mit einer vordefinierten Anzahl an Karten.
     */
    private void initializeDeck() {
        generateCards(CardType.ANIMALS, 4);
        generateCards(CardType.DIAMOND, 4);
        generateCards(CardType.GOLDCOIN, 4);
        generateCards(CardType.GUARDIAN, 4);
        generateCards(CardType.PIRATE, 4);
        generateCards(CardType.TREASUREISLAND, 4);
        generateCards(CardType.SKULL1, 3);
        generateCards(CardType.SKULL2, 2);
        generateCards(CardType.PIRATESHIP2, 2);
        generateCards(CardType.PIRATESHIP3, 2);
        generateCards(CardType.PIRATESHIP4, 2);
        //Mischen.
        shuffle();
    }

    /**
     * Fügt eine bestimmte Anzahl einer Kartenart zum Deck hinzu.
     *
     * @param cardType Der Kartentyp, der hinzugefügt werden soll.
     * @param count    Die Anzahl der Karten dieses Typs.
     */
    private void generateCards(CardType cardType, int count) {
        for (int i = 0; i < count; i++) {
            cards.addLast(cardType);
        }
    }

    /**
     * Gibt die aktuelle Liste der Karten im Deck zurück.
     *
     * @return Eine Liste aller Karten im Deck.
     */
    protected List<CardType> getCards() {
        return cards.stream().toList();
    }

    /**
     * Zieht die oberste Karte aus dem Deck und legt sie wieder ans Ende.
     * Falls das Deck leer ist, wird es neu initialisiert.
     *
     * @return Die gezogene Karte.
     */
    public CardType drawCard() {
        if (cards.isEmpty()) {
            initializeDeck();
        }
        //Oberste Karte ziehen.
        CardType drawnCard = cards.pollFirst();
        //Gezogene Karte ans Ende packen.
        cards.addLast(drawnCard);
        return drawnCard;
    }

    /**
     * Karten mischen.
     */
    private void shuffle() {
        //Deque in eine Liste umwandeln
        List<CardType> shuffledList = new ArrayList<>(cards);
        //Liste mischen
        java.util.Collections.shuffle(shuffledList);
        cards.clear();
        cards.addAll(shuffledList);
    }

    /**
     * Konvertiert das aktuelle Deck in eine Liste von Integer-Werten, die den Karten entsprechen.
     *
     * @return Eine Liste mit den numerischen Werten der Karten.
     */
    public List<Integer> toIntegerList() {
        List<Integer> list =
                this.cards.stream().map(CardType::ordinal).collect(Collectors.toList());
        //Letzte gezogene Karte nach vorne packen.
        Collections.rotate(list, 1);
        return list;
    }

    /**
     * Erstellt das Deck aus einer Liste von Integer-Werten.
     *
     * @param integerList Eine Liste mit numerischen Kartenwerten.
     */
    public void fromIntegerList(List<Integer> integerList) {
        this.cards = integerList.stream().map(index -> CardType.values()[index])
                .collect(Collectors.toCollection(ArrayDeque::new));
    }

}
