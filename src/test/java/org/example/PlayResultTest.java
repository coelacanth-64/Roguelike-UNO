
package org.example;

import org.junit.Test;

import static org.junit.Assert.*;

public class PlayResultTest {

    @Test
    public void testValidPlayReturnsTrue() {
        PlayResult result = PlayResult.validPlay(5, false);

        assertTrue(result.validPlay);
    }

    @Test
    public void testValidPlayReturnsPlayedMessage() {
        PlayResult result = PlayResult.validPlay(5, false);

        assertEquals("Played", result.message);
    }

    @Test
    public void testValidPlayReturnsCardID() {
        PlayResult result = PlayResult.validPlay(25, false);

        assertEquals(Integer.valueOf(25), result.playedCardID);
    }

    @Test
    public void testValidPlayReturnsPlayerWonFalse() {
        PlayResult result = PlayResult.validPlay(5, false);

        assertFalse(result.playerWon);
    }

    @Test
    public void testValidPlayReturnsPlayerWonTrue() {
        PlayResult result = PlayResult.validPlay(5, true);

        assertTrue(result.playerWon);
    }

    @Test
    public void testInvalidPlayReturnsFalse() {
        PlayResult result = PlayResult.invalid("Invalid card");

        assertFalse(result.validPlay);
    }

    @Test
    public void testInvalidPlayReturnsMessage() {
        PlayResult result = PlayResult.invalid("Card cannot be played");

        assertEquals("Card cannot be played", result.message);
    }

    @Test
    public void testInvalidPlayReturnsNullCardID() {
        PlayResult result = PlayResult.invalid("Invalid card");

        assertNull(result.playedCardID);
    }

    @Test
    public void testInvalidPlayReturnsPlayerWonFalse() {
        PlayResult result = PlayResult.invalid("Invalid card");

        assertFalse(result.playerWon);
    }

    @Test
    public void testInvalidPlayWithDifferentMessages() {
        PlayResult firstResult = PlayResult.invalid("Invalid card");
        PlayResult secondResult = PlayResult.invalid("Not your turn");

        assertEquals("Invalid card", firstResult.message);
        assertEquals("Not your turn", secondResult.message);
    }
}