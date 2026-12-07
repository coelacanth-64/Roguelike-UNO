
package org.example;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class GameDataTest {

    private GameData game;

    @Before
    public void setUp() {
        Main.debug = false;

        game = new GameData();

        // Two players: player 0 is human, player 1 is bot.
        game.initGame(0, 54, 2, 1, 1);

        // Clear starting hands so tests can control their contents.
        game.getPlayers().get(0).hand.clear();
        game.getPlayers().get(1).hand.clear();
    }

    // Finds any regular card of the requested color.
    private int findCardOfColor(int color) {
        for (int cardID = 0; cardID < 54; cardID++) {
            if (game.getCardInfo(cardID, 3) == color
                    && game.getCardInfo(cardID, 2) < 50) {
                return cardID;
            }
        }

        return -1;
    }

    // Finds a card with the requested value.
    private int findCardWithValue(int value) {
        for (int cardID = 0; cardID < 54; cardID++) {
            if (game.getCardInfo(cardID, 2) == value) {
                return cardID;
            }
        }

        return -1;
    }

    // Finds two regular cards with different colors and values.
    private int[] findNonMatchingCards() {
        for (int first = 0; first < 54; first++) {
            int firstValue = game.getCardInfo(first, 2);
            int firstColor = game.getCardInfo(first, 3);

            if (firstValue >= 50) {
                continue;
            }

            for (int second = 0; second < 54; second++) {
                int secondValue = game.getCardInfo(second, 2);
                int secondColor = game.getCardInfo(second, 3);

                if (secondValue < 50
                        && firstColor != secondColor
                        && firstValue != secondValue) {
                    return new int[]{first, second};
                }
            }
        }

        return null;
    }

    // ---------------------------------------------------------
    // Initialization tests
    // ---------------------------------------------------------

    @Test
    public void testDeckInitialization() {
        game.deckInit(54);

        assertEquals(54, game.getDeckSize());
    }

    @Test
    public void testDeckContainsAllCardIDs() {
        game.deckInit(54);

        List<Integer> deck = game.getDeck();

        for (int i = 0; i < 54; i++) {
            assertTrue(deck.contains(i));
        }
    }

    @Test
    public void testDiscardInitialization() {
        game.discardInit();

        assertEquals(54, game.getTopDiscard());
    }

    @Test
    public void testGameInitialization() {
        game.initGame(4, 54, 2, 1, 1);

        assertEquals(2, game.getPlayers().size());
        assertTrue(game.isGameEnabled());
    }

    @Test
    public void testInitialHandSizes() {
        game.initGame(4, 54, 2, 1, 1);

        // Human receives handSize + currentLevel.
        assertEquals(5, game.getPlayerHand(0).size());

        // Bot receives handSize.
        assertEquals(4, game.getPlayerHand(1).size());
    }

    @Test
    public void testDeckSizeAfterDealing() {
        game.initGame(4, 54, 2, 1, 1);

        assertEquals(45, game.getDeckSize());
    }

    @Test
    public void testGameEnabledAfterInitialization() {
        assertTrue(game.isGameEnabled());
    }

    // ---------------------------------------------------------
    // Card information tests
    // ---------------------------------------------------------

    @Test
    public void testGetCardData() {
        CardData card = game.getCardData(0);

        assertNotNull(card);
    }

    @Test
    public void testGetCardInfoReturnsCardID() {
        int cardID = 5;

        assertEquals(
                cardID,
                game.getCardInfo(cardID, 1));
    }

    @Test
    public void testGetCardInfoReturnsValue() {
        int cardID = 5;

        int value = game.getCardInfo(cardID, 2);

        assertTrue(value >= 0);
    }

    @Test
    public void testGetCardInfoReturnsColor() {
        int cardID = 5;

        int color = game.getCardInfo(cardID, 3);

        assertTrue(color >= 1 && color <= 5);
    }

    @Test
    public void testGetCardInfoInvalidIndex() {
        assertEquals(0, game.getCardInfo(5, 0));
        assertEquals(0, game.getCardInfo(5, 4));
    }

    // ---------------------------------------------------------
    // Playability tests
    // ---------------------------------------------------------

    @Test
    public void testWildCardIsPlayable() {
        int wild = findCardWithValue(52);

        assertTrue(wild >= 0);
        assertTrue(game.testPlayable(wild));
    }

    @Test
    public void testWildDrawFourIsPlayable() {
        int wildDrawFour = findCardWithValue(51);

        assertTrue(wildDrawFour >= 0);
        assertTrue(game.testPlayable(wildDrawFour));
    }

    @Test
    public void testNegativeCardIDIsNotPlayable() {
        assertFalse(game.testPlayable(-1));
    }

    @Test
    public void testAnyCardPlayableOnInitialDiscard() {
        int card = findCardOfColor(1);

        assertTrue(card >= 0);
        assertTrue(game.testPlayable(card));
    }

    @Test
    public void testMatchingColorIsPlayable() {
        int firstCard = findCardOfColor(1);
        int secondCard = findCardOfColor(1);

        assertTrue(firstCard >= 0);
        assertTrue(secondCard >= 0);

        game.getPlayers().get(0).hand.add(firstCard);

        game.playCard(0, 0, null);

        assertEquals(firstCard, game.getTopDiscard());

        assertTrue(game.testPlayable(secondCard));
    }

    @Test
    public void testMatchingValueIsPlayable() {
        int[] cards = findNonMatchingCards();

        assertNotNull(cards);

        // Find another card with the first card's value
        // but a different color.
        int matchingValueCard = -1;

        int firstValue = game.getCardInfo(cards[0], 2);
        int firstColor = game.getCardInfo(cards[0], 3);

        for (int i = 0; i < 54; i++) {
            if (game.getCardInfo(i, 2) == firstValue
                    && game.getCardInfo(i, 3) != firstColor
                    && game.getCardInfo(i, 2) < 50) {
                matchingValueCard = i;
                break;
            }
        }

        assertTrue(matchingValueCard >= 0);

        game.getPlayers().get(0).hand.add(cards[0]);
        game.playCard(0, 0, null);

        assertTrue(game.testPlayable(matchingValueCard));
    }

    @Test
    public void testNonMatchingCardIsNotPlayable() {
        int[] cards = findNonMatchingCards();

        assertNotNull(cards);

        game.getPlayers().get(0).hand.add(cards[0]);
        game.playCard(0, 0, null);

        assertFalse(game.testPlayable(cards[1]));
    }

    @Test
    public void testWildCardUsesChosenColor() {
        int wild = findCardWithValue(52);
        int redCard = findCardOfColor(1);
        int blueCard = findCardOfColor(2);

        assertTrue(wild >= 0);
        assertTrue(redCard >= 0);
        assertTrue(blueCard >= 0);

        game.getPlayers().get(0).hand.add(wild);

        game.playCard(0, 0, (playerIndex, cardID) -> 2);

        assertTrue(game.testPlayable(blueCard));
        assertFalse(game.testPlayable(redCard));
    }

    // ---------------------------------------------------------
    // Playing cards and action tests
    // ---------------------------------------------------------

    @Test
    public void testPlayCardRemovesCardFromHand() {
        int card = findCardOfColor(1);

        game.getPlayers().get(0).hand.add(card);

        game.playCard(0, 0, null);

        assertTrue(game.getPlayerHand(0).isEmpty());
    }

    @Test
    public void testPlayCardUpdatesDiscardPile() {
        int card = findCardOfColor(1);

        game.getPlayers().get(0).hand.add(card);

        game.playCard(0, 0, null);

        assertEquals(card, game.getTopDiscard());
    }

    @Test
    public void testPlayCardInvalidPlayer() {
        PlayResult result = game.playCard(5, 0, null);

        assertFalse(result.validPlay);
    }

    @Test
    public void testPlayCardInvalidIndex() {
        game.getPlayers().get(0).hand.add(1);

        PlayResult result = game.playCard(0, 5, null);

        assertFalse(result.validPlay);
    }

    @Test
    public void testPlayingLastCardEndsGame() {
        int card = findCardOfColor(1);

        game.getPlayers().get(0).hand.add(card);

        game.playCard(0, 0, null);

        assertFalse(game.isGameEnabled());
    }

    @Test
    public void testDrawTwoSetsPenaltyCount() {
        int drawTwo = findCardWithValue(10);

        assertTrue(drawTwo >= 0);

        game.getPlayers().get(0).hand.add(drawTwo);

        game.playCard(0, 0, null);

        assertEquals(2, game.nextTurnDrawCount);
    }

    @Test
    public void testSkipCardSetsSkipFlag() {
        int skipCard = findCardWithValue(12);

        assertTrue(skipCard >= 0);

        game.getPlayers().get(0).hand.add(skipCard);

        game.playCard(0, 0, null);

        assertTrue(game.skip);
    }

    @Test
    public void testReverseCardChangesDirection() {
        int reverseCard = findCardWithValue(13);

        assertTrue(reverseCard >= 0);

        game.getPlayers().get(0).hand.add(reverseCard);

        game.playCard(0, 0, null);

        assertEquals(-1, game.turnDirection);
        assertTrue(game.reverse);
    }

    @Test
    public void testWildDrawFourSetsPenaltyCount() {
        int wildDrawFour = findCardWithValue(51);

        assertTrue(wildDrawFour >= 0);

        game.getPlayers().get(0).hand.add(wildDrawFour);

        game.playCard(0, 0, (playerIndex, cardID) -> 1);

        assertEquals(4, game.nextTurnDrawCount);
    }

    // ---------------------------------------------------------
    // Drawing tests
    // ---------------------------------------------------------

    @Test
    public void testDrawOneCard() {
        List<Integer> drawn = game.drawCards(0, 1);

        assertEquals(1, drawn.size());
        assertEquals(1, game.getPlayerHand(0).size());
    }

    @Test
    public void testDrawMultipleCards() {
        List<Integer> drawn = game.drawCards(0, 3);

        assertEquals(3, drawn.size());
        assertEquals(3, game.getPlayerHand(0).size());
    }

    @Test
    public void testDrawingReducesDeckSize() {
        int originalSize = game.getDeckSize();

        game.drawCards(0, 2);

        assertEquals(originalSize - 2, game.getDeckSize());
    }

    @Test
    public void testDrawInvalidPlayer() {
        List<Integer> drawn = game.drawCards(5, 1);

        assertTrue(drawn.isEmpty());
    }

    @Test
    public void testDrawZeroCards() {
        List<Integer> drawn = game.drawCards(0, 0);

        assertTrue(drawn.isEmpty());
    }

    @Test
    public void testDrawNegativeCards() {
        List<Integer> drawn = game.drawCards(0, -1);

        assertTrue(drawn.isEmpty());
    }

    // ---------------------------------------------------------
    // Turn management tests
    // ---------------------------------------------------------

    @Test
    public void testTurnIndexZero() {
        assertEquals(0, game.turnIndex(0));
    }

    @Test
    public void testTurnIndexOne() {
        assertEquals(1, game.turnIndex(1));
    }

    @Test
    public void testTurnIndexWrapsAround() {
        assertEquals(0, game.turnIndex(2));
        assertEquals(1, game.turnIndex(3));
    }

    @Test
    public void testTurnIndexNegativeNumber() {
        assertEquals(1, game.turnIndex(-1));
    }

    @Test
    public void testTurnIndexWithNoPlayers() {
        GameData emptyGame = new GameData();

        assertEquals(-1, emptyGame.turnIndex(0));
    }

    @Test
    public void testCheckHandPlayable() {
        int card = findCardOfColor(1);

        game.getPlayers().get(0).hand.add(card);

        assertTrue(game.checkHandPlayable(0));
    }

    @Test
    public void testCheckHandPlayableInvalidPlayer() {
        assertFalse(game.checkHandPlayable(5));
    }

    // ---------------------------------------------------------
    // Hand Swap tests
    // ---------------------------------------------------------

    @Test
    public void testSwapHands() {
        game.getPlayers().get(0).hand.add(1);
        game.getPlayers().get(0).hand.add(2);

        game.getPlayers().get(1).hand.add(3);

        game.swapHands(0, 1);

        assertEquals(1, game.getPlayerHand(0).size());
        assertEquals(2, game.getPlayerHand(1).size());

        assertEquals(
                Integer.valueOf(3),
                game.getPlayerHand(0).get(0));

        assertEquals(
                Integer.valueOf(1),
                game.getPlayerHand(1).get(0));
    }

    // ---------------------------------------------------------
    // Sticky Hand tests
    // ---------------------------------------------------------

    @Test
    public void testStealRandomCard() {
        game.getPlayers().get(1).hand.add(5);

        boolean result = game.stealRandomCard(0, 1);

        assertTrue(result);
        assertEquals(1, game.getPlayerHand(0).size());
        assertTrue(game.getPlayerHand(1).isEmpty());
    }

    @Test
    public void testStealRandomCardInvalidThief() {
        game.getPlayers().get(1).hand.add(5);

        assertFalse(game.stealRandomCard(-1, 1));
    }

    @Test
    public void testStealRandomCardInvalidTarget() {
        assertFalse(game.stealRandomCard(0, 5));
    }

    @Test
    public void testCannotStealFromSelf() {
        game.getPlayers().get(0).hand.add(5);

        assertFalse(game.stealRandomCard(0, 0));
    }

    @Test
    public void testCannotStealFromEmptyHand() {
        assertFalse(game.stealRandomCard(0, 1));
    }

    // ---------------------------------------------------------
    // Knife tests
    // ---------------------------------------------------------

    @Test
    public void testKnifeRemovesSelectedCard() {
        game.getPlayers().get(0).hand.add(1);
        game.getPlayers().get(0).hand.add(2);

        boolean result = game.removeCardFromHand(0, 0);

        assertTrue(result);
        assertEquals(1, game.getPlayerHand(0).size());
        assertEquals(
                Integer.valueOf(2),
                game.getPlayerHand(0).get(0));
    }

    @Test
    public void testKnifeInvalidPlayer() {
        assertFalse(game.removeCardFromHand(-1, 0));
        assertFalse(game.removeCardFromHand(5, 0));
    }

    @Test
    public void testKnifeInvalidCardIndex() {
        game.getPlayers().get(0).hand.add(1);

        assertFalse(game.removeCardFromHand(0, 5));
    }

    @Test
    public void testKnifeCannotRemoveFromEmptyHand() {
        assertFalse(game.removeCardFromHand(0, 0));
    }

    @Test
    public void testKnifeWinningWithLastCard() {
        game.getPlayers().get(0).hand.add(1);

        boolean result = game.removeCardFromHand(0, 0);

        assertTrue(result);
        assertTrue(game.getPlayerHand(0).isEmpty());
        assertFalse(game.isGameEnabled());
    }

    // ---------------------------------------------------------
    // Gun tests
    // ---------------------------------------------------------

    @Test
    public void testGunRemovesRandomCard() {
        game.getPlayers().get(1).hand.add(1);
        game.getPlayers().get(1).hand.add(2);
        game.getPlayers().get(1).hand.add(3);

        boolean result = game.removeRandomCardFromHand(1);

        assertTrue(result);
        assertEquals(2, game.getPlayerHand(1).size());
    }

    @Test
    public void testGunInvalidPlayer() {
        assertFalse(game.removeRandomCardFromHand(-1));
        assertFalse(game.removeRandomCardFromHand(5));
    }

    @Test
    public void testGunCannotRemoveFromEmptyHand() {
        assertFalse(game.removeRandomCardFromHand(1));
    }

    @Test
    public void testGunWinningWhenBotLosesLastCard() {
        game.getPlayers().get(1).hand.add(1);

        boolean result = game.removeRandomCardFromHand(1);

        assertTrue(result);
        assertTrue(game.getPlayerHand(1).isEmpty());
        assertFalse(game.isGameEnabled());
    }

    // ---------------------------------------------------------
    // Magic Trick tests
    // ---------------------------------------------------------

    @Test
    public void testRandomizeHand() {
        game.getPlayers().get(0).hand.add(1);
        game.getPlayers().get(0).hand.add(2);
        game.getPlayers().get(0).hand.add(3);

        boolean result = game.randomizeHand(0);

        assertTrue(result);
        assertEquals(3, game.getPlayerHand(0).size());
    }

    @Test
    public void testRandomizeHandInvalidPlayer() {
        assertFalse(game.randomizeHand(-1));
        assertFalse(game.randomizeHand(5));
    }

    @Test
    public void testRandomizeEmptyHand() {
        assertFalse(game.randomizeHand(0));
    }

    @Test
    public void testRandomizeHandKeepsSameSize() {
        game.getPlayers().get(0).hand.add(1);
        game.getPlayers().get(0).hand.add(2);
        game.getPlayers().get(0).hand.add(3);
        game.getPlayers().get(0).hand.add(4);

        game.randomizeHand(0);

        assertEquals(4, game.getPlayerHand(0).size());
    }
}