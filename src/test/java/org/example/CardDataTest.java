
package org.example;

import org.junit.Test;
import static org.junit.Assert.*;

public class CardDataTest {

    @Test
    public void testCardDataLoadsSuccessfully() {
        CardData card = new CardData(0);

        assertNotNull(card.name);
        assertNotNull(card.id);
        assertNotNull(card.value);
        assertNotNull(card.color);
        assertNotNull(card.description);
        assertNotNull(card.imagePath);
    }

    @Test
    public void testCardIDIsLoadedCorrectly() {
        CardData card = new CardData(0);

        assertEquals("0", card.id);
    }

    @Test
    public void testCardColorIsLoadedCorrectly() {
        CardData card = new CardData(0);

        assertTrue(card.colorID >= 1 && card.colorID <= 5);
        assertNotNull(card.color);
    }

    @Test
    public void testRedColor() {
        CardData card = new CardData(0);

        if (card.colorID == 1) {
            assertEquals("Red", card.color);
        }
    }

    @Test
    public void testBlueColor() {
        CardData card = new CardData(0);

        if (card.colorID == 2) {
            assertEquals("Blue", card.color);
        }
    }

    @Test
    public void testGreenColor() {
        CardData card = new CardData(0);

        if (card.colorID == 3) {
            assertEquals("Green", card.color);
        }
    }

    @Test
    public void testYellowColor() {
        CardData card = new CardData(0);

        if (card.colorID == 4) {
            assertEquals("Yellow", card.color);
        }
    }

    @Test
    public void testWildColor() {
        CardData card = new CardData(0);

        if (card.colorID == 5) {
            assertEquals("Wild", card.color);
        }
    }

    @Test
    public void testToString() {
        CardData card = new CardData(0);

        String result = card.toString();

        assertNotNull(result);
        assertTrue(result.contains(card.name));
        assertTrue(result.contains(card.id));
        assertTrue(result.contains(card.color));
        assertTrue(result.contains(card.value));
    }

    @Test
    public void testDifferentCardsLoadDifferentIDs() {
        CardData card1 = new CardData(0);
        CardData card2 = new CardData(1);

        assertNotEquals(card1.id, card2.id);
    }
}
