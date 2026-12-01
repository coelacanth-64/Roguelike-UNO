package org.example;

import java.util.EnumMap;
import java.util.Map;

/*
    Used to keep track of game progress outside the single game. (Currency, completed rounds, etc.)
*/
public final class RunSession {
    private final int handSize;
    private final int deckSize;
    private final int playerCount;

    private GameData currentGame;
    private int currency;
    private int completedLevels;
    private boolean currentLevelCompleted;
    private final EnumMap<ShopItem, Integer> inventory = new EnumMap<>(ShopItem.class);

    public RunSession(int handSize, int deckSize, int playerCount) {
        if (handSize < 0 || deckSize < 0 || playerCount <= 0) {
            throw new IllegalArgumentException("Invalid game setup");
        }
        this.handSize = handSize;
        this.deckSize = deckSize;
        this.playerCount = playerCount;
        this.currency = 100;
        this.completedLevels = 0;
        for (ShopItem item : ShopItem.values()) {
            inventory.put(item, 0);
        }
        this.currentGame = createGame();
    }

    public GameData getCurrentGame() {
        return currentGame;
    }

    public int getCurrency() {
        return currency;
    }

    public int getCompletedLevels() {
        return completedLevels;
    }

    public int getCurrentLevel() {
        return completedLevels + 1;
    }

    /** Returns the number of copies of an item owned in this run. */
    public int getItemCount(ShopItem item) {
        if (item == null) {
            throw new IllegalArgumentException("item cannot be null");
        }
        return inventory.get(item);
    }

    /** Returns a defensive, read-only snapshot of the current run inventory. */
    public Map<ShopItem, Integer> getInventory() {
        return java.util.Collections.unmodifiableMap(new EnumMap<>(inventory));
    }

    /**
     * Buys one item if the run has enough currency. A successful purchase
     * deducts its cost and increments that item's owned count atomically.
     * Returns false without changing anything when the balance is insufficient.
     */
    public boolean purchaseItem(ShopItem item, int cost) {
        if (item == null) {
            throw new IllegalArgumentException("item cannot be null");
        }
        if (cost < 0) {
            throw new IllegalArgumentException("cost cannot be negative");
        }
        if (currency < cost) {
            return false;
        }

        currency -= cost;
        inventory.put(item, inventory.get(item) + 1);
        return true;
    }

    /**
     * Settles a completed level and returns the amount of currency awarded.
     * Rewards are granted only for a player victory.
     */
    public int completeLevel(GameResult result) {
        if (result == null) {
            throw new IllegalArgumentException("result cannot be null");
        }
        if (currentLevelCompleted) {
            throw new IllegalStateException("The current level has already been completed");
        }

        int reward;
        if (result.playerWon()) {
            reward = Math.max(15, 10 + (2 * result.opponentCardsRemaining()) + 20 - result.completedTurns() + (currency * 5 / 100));
            if (Main.debug) {
                System.out.println("Currency awarded: " + reward +
                        " = max(15, 10 + (2 * " + result.opponentCardsRemaining() + ") " +
                        "+ (20 - " + result.completedTurns() + ") " +
                        "+ " + currency * 5 / 100 + " (5% of " + currency + "))");
            }
        } else {
            reward = 0;
        }
        currency += reward;
        completedLevels++;
        currentLevelCompleted = true;
        return reward;
    }

    /** Starts a fresh level while preserving completed-level count, currency, and inventory. */
    public void startNextLevel() {
        if (!currentLevelCompleted) {
            throw new IllegalStateException("Complete the current level before starting the next one");
        }
        currentGame = createGame();
        currentLevelCompleted = false;
    }

    /** Resets the run, including currency, progression, and all item counts. */
    public void resetRun() {
        currency = 0;
        completedLevels = 0;
        currentLevelCompleted = false;
        for (ShopItem item : ShopItem.values()) {
            inventory.put(item, 0);
        }
        currentGame = createGame();
    }

    private GameData createGame() {
        GameData game = new GameData();
        game.initGame(handSize, deckSize, playerCount);
        return game;
    }
}
