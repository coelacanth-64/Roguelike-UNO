package org.example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/*
    Used to keep track of game progress outside the single game. (Currency, completed rounds, etc.)
*/
public final class RunSession {
    private final int handSize;
    private final int deckSize;
    private final int playerCount;
    private static final int STARTING_CURRENCY = 30;
    private static final int STARTING_ITEM_COUNT = 0;
    private static final boolean startWithItemRandom = true;

    private GameData currentGame;
    private int currency;
    private int completedLevels;
    private boolean currentLevelCompleted;
    private final EnumMap<ShopItem, Integer> inventory = new EnumMap<>(ShopItem.class);
    private final List<ShopItem> itemAcquisitionOrder = new ArrayList<>();

    public RunSession(int handSize, int deckSize, int playerCount) {
        if (handSize < 0 || deckSize < 0 || playerCount <= 0) {
            throw new IllegalArgumentException("Invalid game setup");
        }

        this.handSize = handSize;
        this.deckSize = deckSize;
        this.playerCount = playerCount;
        this.currency = STARTING_CURRENCY;
        this.completedLevels = 0;

        initializeInventory();
        this.currentGame = createGame();
    }

    private void initializeInventory() {
        inventory.clear();
        itemAcquisitionOrder.clear();

        for (ShopItem item : ShopItem.values()) {
            if (Main.debug) {
                inventory.put(item, 20);
            } else if (startWithItemRandom
                    && ThreadLocalRandom.current().nextInt(5) + 1 == 5) {
                inventory.put(item, 1);
                itemAcquisitionOrder.add(item);
            } else {
                inventory.put(item, STARTING_ITEM_COUNT);
            }
        }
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

    // Returns the number of copies of a specific item.
    public int getItemCount(ShopItem item) {
        if (item == null) {
            throw new IllegalArgumentException("item cannot be null");
        }
        return inventory.get(item);
    }

    /** Returns currently owned items in the order they were first purchased. */
    public List<ShopItem> getOwnedItemsInAcquisitionOrder() {
        return Collections.unmodifiableList(new ArrayList<>(itemAcquisitionOrder));
    }

    /** Consumes one owned copy, returning false when none are available. */
    public boolean consumeItem(ShopItem item) {
        if (item == null) {
            throw new IllegalArgumentException("item cannot be null");
        }

        int count = inventory.get(item);
        if (count <= 0) {
            return false;
        }

        int remaining = count - 1;
        inventory.put(item, remaining);
        if (remaining == 0) {
            itemAcquisitionOrder.remove(item);
        }
        return true;
    }

    // Returns the current run inventory.
    public Map<ShopItem, Integer> getInventory() {
        return Collections.unmodifiableMap(new EnumMap<>(inventory));
    }

    // Purchase items; returns false if balance is insufficient.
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
        int count = inventory.get(item);
        inventory.put(item, count + 1);
        if (count == 0) {
            itemAcquisitionOrder.add(item);
        }
        return true;
    }

    /*
        Ends a completed game and gives currency based on a percentage of current
        currency, opponent cards, and turn count.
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
            reward = Math.max(
                    15,
                    10 + (2 * result.opponentCardsRemaining())
                            + 20 - result.completedTurns()
                            + (currency * 5 / 100)
            );

            if (Main.debug) {
                System.out.println("Currency awarded: " + reward
                        + " = Highest between 15 or (10 + (2 * "
                        + result.opponentCardsRemaining() + ") "
                        + "+ (20 - " + result.completedTurns() + ") "
                        + "+ " + currency * 5 / 100
                        + " (5% of " + currency + ")).");
            }
        } else {
            reward = 0;
        }

        if (Main.debug) {
            System.out.println(getInventory());
            System.out.println("total currency: " + currency);
        }

        currency += reward;
        completedLevels++;
        currentLevelCompleted = true;
        return reward;
    }

    // Starts a new level with the same currency and inventory.
    public void startNextLevel() {
        if (!currentLevelCompleted) {
            throw new IllegalStateException(
                    "Complete the current level before starting the next one");
        }

        currentGame = createGame();
        currentLevelCompleted = false;
    }

    // Resets the run, including currency, progression, and starting item rolls.
    public void resetRun() {
        currency = STARTING_CURRENCY;
        completedLevels = 0;
        currentLevelCompleted = false;

        initializeInventory();
        currentGame = createGame();

        if (Main.debug) {
            System.out.println(getInventory());
            System.out.println(currency);
        }
    }

    private GameData createGame() {
        GameData game = new GameData();
        game.initGame(handSize, deckSize, playerCount, Main.botPlayerIndex, getCurrentLevel());
        return game;
    }
}