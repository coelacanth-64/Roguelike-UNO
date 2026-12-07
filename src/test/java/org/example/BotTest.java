
package org.example;

import org.junit.Test;
import static org.junit.Assert.*;

public class BotTest {

    // Creates a game with one bot and an initial discard pile.
    private GameData createGame() {
        GameData game = new GameData();
        game.initGame(0, 54, 1, 0, 1);
        return game;
    }

    // Finds a card with a specific color and value.
    private int findCard(GameData game, int color, int value) {
        for (int i = 0; i < 54; i++) {
            if (game.getCardInfo(i, 3) == color &&
                game.getCardInfo(i, 2) == value) {
                return i;
            }
        }
        return -1;
    }

    // Finds any colored card with a numeric value.
    private int findColoredCard(GameData game) {
        for (int i = 0; i < 54; i++) {
            int color = game.getCardInfo(i, 3);
            int value = game.getCardInfo(i, 2);

            if (color >= 1 && color <= 4 &&
                value >= 0 && value <= 9) {
                return i;
            }
        }
        return -1;
    }

    // Finds a card of a specific color with a different value.
    private int findDifferentValueCard(GameData game, int color, int value) {
        for (int i = 0; i < 54; i++) {
            if (game.getCardInfo(i, 3) == color &&
                game.getCardInfo(i, 2) != value &&
                game.getCardInfo(i, 2) < 50) {
                return i;
            }
        }
        return -1;
    }

    // Places a card in the discard pile to establish the playable color/value.
    private void setDiscard(GameData game, Bot bot, int cardID) {
        bot.hand.add(cardID);
        game.playCard(0, 0, null);
    }

    // ------------------------------------------------
    // chooseColor() TESTS
    // ------------------------------------------------

    @Test
    public void testChooseColorDefaultsToRedWhenHandIsEmpty() {
        Bot bot = new Bot();

        int result = bot.chooseColor(0, 51);

        assertEquals(1, result);
    }

    @Test
    public void testChooseColorChoosesMostCommonColor() {
        Bot bot = new Bot();

        GameData game = createGame();

        int red = findColoredCard(game);
        int blue = findCard(game, 2, game.getCardInfo(red, 2));

        assertTrue(red >= 0);
        assertTrue(blue >= 0);

        bot.hand.add(red);
        bot.hand.add(red);
        bot.hand.add(blue);

        int result = bot.chooseColor(0, 51);

        assertEquals(1, result);
    }

    @Test
    public void testChooseColorChoosesFirstColorInTie() {
        Bot bot = new Bot();
        GameData game = createGame();

        int red = findColoredCard(game);
        int blue = findCard(game, 2, game.getCardInfo(red, 2));

        assertTrue(red >= 0);
        assertTrue(blue >= 0);

        bot.hand.add(red);
        bot.hand.add(blue);

        int result = bot.chooseColor(0, 51);

        assertEquals(1, result);
    }

    @Test
    public void testChooseColorIgnoresWildCards() {
        Bot bot = new Bot();
        GameData game = createGame();

        int blue = findColoredCard(game);
        int wild = findCard(game, 5, 51);

        assertTrue(blue >= 0);
        assertTrue(wild >= 0);

        bot.hand.add(blue);
        bot.hand.add(blue);
        bot.hand.add(wild);

        int result = bot.chooseColor(0, 52);

        assertEquals(1, result);
    }

    // ------------------------------------------------
    // chooseCardIndex() TESTS
    // ------------------------------------------------

    @Test
    public void testChooseCardIndexReturnsMinusOneWhenNoCardsArePlayable() {
        GameData game = createGame();
        Bot bot = (Bot) game.getPlayers().get(0);

        int discard = findColoredCard(game);
        assertTrue(discard >= 0);

        setDiscard(game, bot, discard);

        int discardColor = game.getCardInfo(discard, 3);
        int discardValue = game.getCardInfo(discard, 2);

        int unplayable = -1;

        for (int i = 0; i < 54; i++) {
            int color = game.getCardInfo(i, 3);
            int value = game.getCardInfo(i, 2);

            if (color != discardColor &&
                value != discardValue &&
                value != 51 &&
                value != 52) {
                unplayable = i;
                break;
            }
        }

        assertTrue(unplayable >= 0);

        bot.hand.add(unplayable);

        int result = bot.chooseCardIndex(game);

        assertEquals(-1, result);
    }

    @Test
    public void testChooseCardIndexPrefersNormalCardOverWild() {
        GameData game = createGame();
        Bot bot = (Bot) game.getPlayers().get(0);

        int discard = findColoredCard(game);
        assertTrue(discard >= 0);

        setDiscard(game, bot, discard);

        int color = game.getCardInfo(discard, 3);
        int value = game.getCardInfo(discard, 2);

        int normalCard = findDifferentValueCard(game, color, value);
        int wildCard = findCard(game, 5, 52);

        assertTrue(normalCard >= 0);
        assertTrue(wildCard >= 0);

        bot.hand.add(normalCard);
        bot.hand.add(wildCard);

        int result = bot.chooseCardIndex(game);

        assertEquals(0, result);
    }

    @Test
    public void testChooseCardIndexPrioritizesActionCards() {
        GameData game = createGame();
        Bot bot = (Bot) game.getPlayers().get(0);

        int discard = findColoredCard(game);
        assertTrue(discard >= 0);

        setDiscard(game, bot, discard);

        int color = game.getCardInfo(discard, 3);

        int normalCard = -1;
        int actionCard = -1;

        for (int i = 0; i < 54; i++) {
            int cardColor = game.getCardInfo(i, 3);
            int cardValue = game.getCardInfo(i, 2);

            if (cardColor == color) {
                if (cardValue >= 0 && cardValue <= 9) {
                    normalCard = i;
                }

                if (cardValue >= 10 && cardValue <= 13) {
                    actionCard = i;
                }
            }
        }

        assertTrue(normalCard >= 0);
        assertTrue(actionCard >= 0);

        bot.hand.add(normalCard);
        bot.hand.add(actionCard);

        int result = bot.chooseCardIndex(game);

        assertEquals(1, result);
    }

    @Test
    public void testChooseCardIndexPrefersMostCommonColor() {
        GameData game = createGame();
        Bot bot = (Bot) game.getPlayers().get(0);

        int discard = findColoredCard(game);
        assertTrue(discard >= 0);

        setDiscard(game, bot, discard);

        int discardColor = game.getCardInfo(discard, 3);
        int discardValue = game.getCardInfo(discard, 2);

        int otherColor = discardColor == 1 ? 2 : 1;

        int matchingOtherColor = findCard(
            game, otherColor, discardValue
        );

        int extraOtherColor = findDifferentValueCard(
            game, otherColor, discardValue
        );

        assertTrue(matchingOtherColor >= 0);
        assertTrue(extraOtherColor >= 0);

        // Both candidates are playable because they match the discard value.
        bot.hand.add(discard);
        bot.hand.add(matchingOtherColor);

        // Increase the number of cards of the other color.
        bot.hand.add(extraOtherColor);

        int result = bot.chooseCardIndex(game);

        // The matching card of the more common color should be selected.
        assertEquals(1, result);
    }
}