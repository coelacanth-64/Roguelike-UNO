package org.example;

/**
 * Immutable summary of a completed level, containing the metrics used by the run
 * to settle its currency reward.
 */
public final class GameResult {
    private final boolean playerWon;
    private final int completedTurns;
    private final int opponentCardsRemaining;

    public GameResult(boolean playerWon, int completedTurns, int opponentCardsRemaining) {
        if (completedTurns < 0) {
            throw new IllegalArgumentException("completedTurns cannot be negative");
        }
        if (opponentCardsRemaining < 0) {
            throw new IllegalArgumentException("opponentCardsRemaining cannot be negative");
        }
        this.playerWon = playerWon;
        this.completedTurns = completedTurns;
        this.opponentCardsRemaining = opponentCardsRemaining;
    }

    public boolean playerWon() {
        return playerWon;
    }

    public int completedTurns() {
        return completedTurns;
    }

    public int opponentCardsRemaining() {
        return opponentCardsRemaining;
    }
}
