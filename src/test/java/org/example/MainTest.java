
package org.example;

import org.junit.Test;

import static org.junit.Assert.*;

public class MainTest {

    @Test
    public void testDebugIsEnabled() {
        assertTrue(Main.debug);
    }

    @Test
    public void testHandSize() {
        assertEquals(3, Main.handSize);
    }

    @Test
    public void testDeckSize() {
        assertEquals(52, Main.deckSize);
    }

    @Test
    public void testPlayerCount() {
        assertEquals(2, Main.playerCount);
    }

    @Test
    public void testBotPlayerIndex() {
        assertEquals(1, Main.botPlayerIndex);
    }

    @Test
    public void testUIGameIsEnabled() {
        assertTrue(Main.runUIGame);
    }

    @Test
    public void testConsoleGameIsDisabled() {
        assertFalse(Main.runConsoleGame);
    }

    @Test
    public void testBotPlayerIndexIsValid() {
        assertTrue(Main.botPlayerIndex >= 0);
        assertTrue(Main.botPlayerIndex < Main.playerCount);
    }

    @Test
    public void testHandSizeIsPositive() {
        assertTrue(Main.handSize > 0);
    }

    @Test
    public void testDeckSizeIsPositive() {
        assertTrue(Main.deckSize > 0);
    }

    @Test
    public void testPlayerCountIsValid() {
        assertTrue(Main.playerCount >= 2);
    }

    @Test
    public void testAtLeastOneGameModeIsEnabled() {
        assertTrue(Main.runUIGame || Main.runConsoleGame);
    }
}