
package org.example;

import org.junit.Test;

import static org.junit.Assert.*;

public class GameResultTest {

    @Test
    public void testConstructorWithPlayerWin() {
        GameResult result = new GameResult(true, 10, 3);

        assertTrue(result.playerWon());
    }

    @Test
    public void testConstructorWithPlayerLoss() {
        GameResult result = new GameResult(false, 10, 3);

        assertFalse(result.playerWon());
    }

    @Test
    public void testCompletedTurns() {
        GameResult result = new GameResult(true, 15, 4);

        assertEquals(15, result.completedTurns());
    }

    @Test
    public void testOpponentCardsRemaining() {
        GameResult result = new GameResult(true, 10, 6);

        assertEquals(6, result.opponentCardsRemaining());
    }

    @Test
    public void testZeroCompletedTurns() {
        GameResult result = new GameResult(true, 0, 3);

        assertEquals(0, result.completedTurns());
    }

    @Test
    public void testZeroOpponentCardsRemaining() {
        GameResult result = new GameResult(true, 10, 0);

        assertEquals(0, result.opponentCardsRemaining());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNegativeCompletedTurns() {
        new GameResult(true, -1, 3);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNegativeOpponentCardsRemaining() {
        new GameResult(true, 10, -1);
    }

    @Test
    public void testBothValuesCannotBeNegative() {
        try {
            new GameResult(true, -1, -1);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException exception) {
            assertEquals(
                    "completedTurns cannot be negative",
                    exception.getMessage());
        }
    }
}
