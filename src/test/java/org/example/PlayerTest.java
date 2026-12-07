
package org.example;

import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;

import static org.junit.Assert.*;

public class PlayerTest {

    private Player player;
    private ArrayList<Integer> deck;

    @Before
    public void setUp() {
        player = new Player();
        deck = new ArrayList<>();

        for (int i = 0; i < 20; i++) {
            deck.add(i);
        }

        Main.debug = false;
    }

    @Test
    public void testDrawCardAddsCardsToHand() {
        player.drawCard(5, deck);

        assertEquals(5, player.hand.size());
    }

    @Test
    public void testDrawCardRemovesCardsFromDeck() {
        player.drawCard(5, deck);

        assertEquals(15, deck.size());
    }

    @Test
    public void testDrawCardDoesNotDrawMoreThanDeckContains() {
        player.drawCard(25, deck);

        assertEquals(20, player.hand.size());
        assertTrue(deck.isEmpty());
    }

    @Test
    public void testDrawCardWithEmptyDeck() {
        deck.clear();

        player.drawCard(5, deck);

        assertTrue(player.hand.isEmpty());
    }

    @Test
    public void testDrawCardWithZeroAmount() {
        player.drawCard(0, deck);

        assertTrue(player.hand.isEmpty());
        assertEquals(20, deck.size());
    }

    @Test
    public void testDrawCardWithNegativeAmount() {
        player.drawCard(-5, deck);

        assertTrue(player.hand.isEmpty());
        assertEquals(20, deck.size());
    }

    @Test
    public void testHandInitCreatesCorrectHandSize() {
        ArrayList<Integer> result = player.handInit(5, deck);

        assertEquals(5, result.size());
        assertEquals(5, player.hand.size());
    }

    @Test
    public void testHandInitRemovesCardsFromDeck() {
        player.handInit(5, deck);

        assertEquals(15, deck.size());
    }

    @Test
    public void testHandInitClearsPreviousHand() {
        player.hand.add(100);
        player.hand.add(101);

        player.handInit(4, deck);

        assertEquals(4, player.hand.size());
        assertFalse(player.hand.contains(100));
        assertFalse(player.hand.contains(101));
    }

    @Test
    public void testHandInitReturnsSeparateArrayList() {
        ArrayList<Integer> result = player.handInit(5, deck);

        result.clear();

        assertEquals(5, player.hand.size());
    }

    @Test
    public void testHandInitWithEmptyDeck() {
        deck.clear();

        ArrayList<Integer> result = player.handInit(5, deck);

        assertTrue(result.isEmpty());
        assertTrue(player.hand.isEmpty());
    }

    @Test
    public void testHandInitWithZeroHandSize() {
        ArrayList<Integer> result = player.handInit(0, deck);

        assertTrue(result.isEmpty());
        assertEquals(20, deck.size());
    }

    @Test
    public void testHandInitWithNegativeHandSize() {
        ArrayList<Integer> result = player.handInit(-5, deck);

        assertTrue(result.isEmpty());
        assertEquals(20, deck.size());
    }

    @Test
    public void testDrawnCardsAreRemovedFromDeck() {
        player.drawCard(10, deck);

        for (Integer card : player.hand) {
            assertFalse(deck.contains(card));
        }
    }

    @Test
    public void testHandInitCardsAreRemovedFromDeck() {
        player.handInit(10, deck);

        for (Integer card : player.hand) {
            assertFalse(deck.contains(card));
        }
    }

    @Test
    public void testDisplayHandToConsole() {
        player.hand.add(1);

        ByteArrayOutputStream output =
                new ByteArrayOutputStream();

        PrintStream originalOutput = System.out;

        try {
            System.setOut(new PrintStream(output));

            GameData game = new GameData();
            player.displayHandToConsole(game);

            assertFalse(output.toString().isEmpty());
        } finally {
            System.setOut(originalOutput);
        }
    }
}