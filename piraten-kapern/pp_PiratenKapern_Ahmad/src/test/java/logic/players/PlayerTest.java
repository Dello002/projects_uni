package logic.players;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlayerTest {

    private Player player;

    @BeforeEach void setUp() {
        player = new Player("Jack", 100);
    }

    @Test void initWithPoints() {
        assertEquals("Jack", player.getName());
        assertEquals(100, player.getPoints());
    }

    @Test void initWithoutPoints() {
        Player p = new Player("Anne");
        assertEquals("Anne", p.getName());
        assertEquals(0, p.getPoints());
    }


    @Test void resetPoints() {
        player.resetPoints();
        assertEquals(0, player.getPoints());
    }

    @Test void addPoints() {
        player.addPoints(50);
        assertEquals(150, player.getPoints());
    }

    @Test void toStringFormat() {
        assertEquals("Jack: 100", player.toString());
    }
}
