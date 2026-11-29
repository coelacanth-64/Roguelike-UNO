package org.example;

/**
 * Owns progress and currency across levels while creating a fresh GameData for
 * each level. A completed level can only be settled once before advancing.
 */
public final class RunSession {
    private final int handSize;
    private final int deckSize;
    private final int playerCount;

    private GameData currentGame;
    private int currency;
    private int completedLevels;
    private boolean currentLevelCompleted;

    public RunSession(int handSize, int deckSize, int playerCount) {
        if (handSize < 0 || deckSize < 0 || playerCount <= 0) {
            throw new IllegalArgumentException("Invalid game setup");
        }
        this.handSize = handSize;
        this.deckSize = deckSize;
        this.playerCount = playerCount;
        this.currency = 0;
        this.completedLevels = 0;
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

        int reward = result.playerWon()
                ? Math.max(10, 10 + result.opponentCardsRemaining() - result.completedTurns())
                : 0;
        currency += reward;
        completedLevels++;
        currentLevelCompleted = true;
        return reward;
    }

    /** Starts a fresh level while preserving completed-level count and currency. */
    public void startNextLevel() {
        if (!currentLevelCompleted) {
            throw new IllegalStateException("Complete the current level before starting the next one");
        }
        currentGame = createGame();
        currentLevelCompleted = false;
    }

    private GameData createGame() {
        GameData game = new GameData();
        game.initGame(handSize, deckSize, playerCount);
        return game;
    }
}
