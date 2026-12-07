
package org.example;

import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class RunSessionTest {

    private RunSession runSession;

    @Before
    public void setUp() {
        Main.debug = false;
        Main.botPlayerIndex = 1;

        runSession = new RunSession(3, 52, 2);
    }

    @Test
    public void testStartingCurrency() {
        assertEquals(30, runSession.getCurrency());
    }

    @Test
    public void testStartingCompletedLevels() {
        assertEquals(0, runSession.getCompletedLevels());
    }

    @Test
    public void testStartingCurrentLevel() {
        assertEquals(1, runSession.getCurrentLevel());
    }

    @Test
    public void testCurrentGameIsCreated() {
        assertNotNull(runSession.getCurrentGame());
    }

    @Test
    public void testStartingInventoryIsEmpty() {
        for (ShopItem item : ShopItem.values()) {
            assertEquals(0, runSession.getItemCount(item));
        }
    }

    @Test
    public void testGetItemCountWithNull() {
        try {
            runSession.getItemCount(null);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException exception) {
            assertEquals("item cannot be null", exception.getMessage());
        }
    }

    @Test
    public void testGetInventory() {
        Map<ShopItem, Integer> inventory = runSession.getInventory();

        assertNotNull(inventory);

        for (ShopItem item : ShopItem.values()) {
            assertEquals(Integer.valueOf(0), inventory.get(item));
        }
    }

    @Test
    public void testGetInventoryCannotBeModified() {
        Map<ShopItem, Integer> inventory = runSession.getInventory();

        try {
            inventory.put(ShopItem.ITEM_1, 5);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException exception) {
            // Expected behavior.
        }
    }

    @Test
    public void testPurchaseItem() {
        boolean purchased = runSession.purchaseItem(ShopItem.ITEM_1, 10);

        assertTrue(purchased);
        assertEquals(20, runSession.getCurrency());
        assertEquals(1, runSession.getItemCount(ShopItem.ITEM_1));
    }

    @Test
    public void testPurchaseMultipleCopies() {
        runSession.purchaseItem(ShopItem.ITEM_1, 5);
        runSession.purchaseItem(ShopItem.ITEM_1, 5);

        assertEquals(2, runSession.getItemCount(ShopItem.ITEM_1));
        assertEquals(20, runSession.getCurrency());
    }

    @Test
    public void testPurchaseItemWithInsufficientCurrency() {
        boolean purchased = runSession.purchaseItem(ShopItem.ITEM_1, 50);

        assertFalse(purchased);
        assertEquals(30, runSession.getCurrency());
        assertEquals(0, runSession.getItemCount(ShopItem.ITEM_1));
    }

    @Test
    public void testPurchaseItemWithZeroCost() {
        boolean purchased = runSession.purchaseItem(ShopItem.ITEM_1, 0);

        assertTrue(purchased);
        assertEquals(30, runSession.getCurrency());
        assertEquals(1, runSession.getItemCount(ShopItem.ITEM_1));
    }

    @Test
    public void testPurchaseItemWithNegativeCost() {
        try {
            runSession.purchaseItem(ShopItem.ITEM_1, -5);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException exception) {
            assertEquals("cost cannot be negative", exception.getMessage());
        }
    }

    @Test
    public void testPurchaseItemWithNull() {
        try {
            runSession.purchaseItem(null, 5);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException exception) {
            assertEquals("item cannot be null", exception.getMessage());
        }
    }

    @Test
    public void testConsumeItem() {
        runSession.purchaseItem(ShopItem.ITEM_1, 5);

        boolean consumed = runSession.consumeItem(ShopItem.ITEM_1);

        assertTrue(consumed);
        assertEquals(0, runSession.getItemCount(ShopItem.ITEM_1));
    }

    @Test
    public void testCannotConsumeUnownedItem() {
        boolean consumed = runSession.consumeItem(ShopItem.ITEM_1);

        assertFalse(consumed);
        assertEquals(0, runSession.getItemCount(ShopItem.ITEM_1));
    }

    @Test
    public void testConsumeItemWithNull() {
        try {
            runSession.consumeItem(null);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException exception) {
            assertEquals("item cannot be null", exception.getMessage());
        }
    }

    @Test
    public void testAcquisitionOrderAfterPurchase() {
        runSession.purchaseItem(ShopItem.ITEM_2, 5);
        runSession.purchaseItem(ShopItem.ITEM_1, 5);
        runSession.purchaseItem(ShopItem.ITEM_3, 5);

        List<ShopItem> items =
                runSession.getOwnedItemsInAcquisitionOrder();

        assertEquals(3, items.size());
        assertEquals(ShopItem.ITEM_2, items.get(0));
        assertEquals(ShopItem.ITEM_1, items.get(1));
        assertEquals(ShopItem.ITEM_3, items.get(2));
    }

    @Test
    public void testAcquisitionOrderDoesNotDuplicateItem() {
        runSession.purchaseItem(ShopItem.ITEM_1, 5);
        runSession.purchaseItem(ShopItem.ITEM_1, 5);

        List<ShopItem> items =
                runSession.getOwnedItemsInAcquisitionOrder();

        assertEquals(1, items.size());
        assertEquals(ShopItem.ITEM_1, items.get(0));
    }

    @Test
    public void testAcquisitionOrderRemovesConsumedItem() {
        runSession.purchaseItem(ShopItem.ITEM_1, 5);

        runSession.consumeItem(ShopItem.ITEM_1);

        assertFalse(
                runSession.getOwnedItemsInAcquisitionOrder()
                        .contains(ShopItem.ITEM_1));
    }

    @Test
    public void testAcquisitionOrderCannotBeModified() {
        List<ShopItem> items =
                runSession.getOwnedItemsInAcquisitionOrder();

        try {
            items.add(ShopItem.ITEM_1);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException exception) {
            // Expected behavior.
        }
    }

    @Test
    public void testCompleteLevelAwardsCurrency() {
        GameResult result = new GameResult(true, 5, 3);

        int reward = runSession.completeLevel(result);

        assertEquals(32, reward);
        assertEquals(62, runSession.getCurrency());
    }

    @Test
    public void testCompleteLevelIncreasesCompletedLevels() {
        GameResult result = new GameResult(true, 5, 3);

        runSession.completeLevel(result);

        assertEquals(1, runSession.getCompletedLevels());
    }

    @Test
    public void testCompleteLevelIncreasesCurrentLevel() {
        GameResult result = new GameResult(true, 5, 3);

        runSession.completeLevel(result);

        assertEquals(2, runSession.getCurrentLevel());
    }

    @Test
    public void testCompleteLevelWithLossAwardsNoCurrency() {
        GameResult result = new GameResult(false, 5, 3);

        int reward = runSession.completeLevel(result);

        assertEquals(0, reward);
        assertEquals(30, runSession.getCurrency());
    }

    @Test
    public void testCompleteLevelWithNullResult() {
        try {
            runSession.completeLevel(null);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException exception) {
            assertEquals("result cannot be null", exception.getMessage());
        }
    }

    @Test
    public void testCannotCompleteLevelTwice() {
        GameResult result = new GameResult(true, 5, 3);

        runSession.completeLevel(result);

        try {
            runSession.completeLevel(result);
            fail("Expected IllegalStateException");
        } catch (IllegalStateException exception) {
            assertEquals(
                    "The current level has already been completed",
                    exception.getMessage());
        }
    }

    @Test
    public void testCannotStartNextLevelBeforeCompletion() {
        try {
            runSession.startNextLevel();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException exception) {
            assertEquals(
                    "Complete the current level before starting the next one",
                    exception.getMessage());
        }
    }

    @Test
    public void testStartNextLevel() {
        runSession.completeLevel(new GameResult(true, 5, 3));

        GameData previousGame = runSession.getCurrentGame();

        runSession.startNextLevel();

        assertNotSame(previousGame, runSession.getCurrentGame());
        assertEquals(2, runSession.getCurrentLevel());
        assertEquals(1, runSession.getCompletedLevels());
    }

    @Test
    public void testStartNextLevelPreservesCurrency() {
        runSession.purchaseItem(ShopItem.ITEM_1, 5);

        runSession.completeLevel(new GameResult(true, 5, 3));

        int currencyBeforeNextLevel = runSession.getCurrency();

        runSession.startNextLevel();

        assertEquals(currencyBeforeNextLevel, runSession.getCurrency());
    }

    @Test
    public void testStartNextLevelPreservesInventory() {
        runSession.purchaseItem(ShopItem.ITEM_1, 5);

        runSession.completeLevel(new GameResult(true, 5, 3));
        runSession.startNextLevel();

        assertEquals(1, runSession.getItemCount(ShopItem.ITEM_1));
    }

    @Test
    public void testResetRun() {
        runSession.purchaseItem(ShopItem.ITEM_1, 5);
        runSession.completeLevel(new GameResult(true, 5, 3));

        runSession.resetRun();

        assertEquals(30, runSession.getCurrency());
        assertEquals(0, runSession.getCompletedLevels());
        assertEquals(1, runSession.getCurrentLevel());
    }

    @Test
    public void testResetRunClearsInventory() {
        runSession.purchaseItem(ShopItem.ITEM_1, 5);
        runSession.purchaseItem(ShopItem.ITEM_2, 5);

        runSession.resetRun();

        for (ShopItem item : ShopItem.values()) {
            assertEquals(0, runSession.getItemCount(item));
        }
    }

    @Test
    public void testResetRunClearsAcquisitionOrder() {
        runSession.purchaseItem(ShopItem.ITEM_1, 5);
        runSession.purchaseItem(ShopItem.ITEM_2, 5);

        runSession.resetRun();

        assertTrue(
                runSession.getOwnedItemsInAcquisitionOrder().isEmpty());
    }

    @Test
    public void testResetRunCreatesNewGame() {
        GameData previousGame = runSession.getCurrentGame();

        runSession.resetRun();

        assertNotSame(previousGame, runSession.getCurrentGame());
    }

    @Test
    public void testInvalidHandSize() {
        try {
            new RunSession(-1, 52, 2);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException exception) {
            assertEquals("Invalid game setup", exception.getMessage());
        }
    }

    @Test
    public void testInvalidDeckSize() {
        try {
            new RunSession(3, -1, 2);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException exception) {
            assertEquals("Invalid game setup", exception.getMessage());
        }
    }

    @Test
    public void testInvalidPlayerCount() {
        try {
            new RunSession(3, 52, 0);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException exception) {
            assertEquals("Invalid game setup", exception.getMessage());
        }
    }
}