package org.example;

/**
 * Handles UNO card-play rules and card effects.
 *
 * GameData remains responsible for storing game state. CardPlay decides whether
 * a requested card can be played and which state changes that card should cause.
 */
public class CardPlay {
    private static final int SPECIAL_CARD_THRESHOLD = 10;
    private static final int ACTION_THRESHOLD = 50;
    private static final int VALUE_DRAW_TWO = 10;
    private static final int VALUE_SKIP = 12;
    private static final int VALUE_REVERSE = 13;
    private static final int VALUE_WILD_DRAW_FOUR = 51;
    private static final int VALUE_WILD = 52;
    private static final int INITIAL_DISCARD_CARD_ID = 54;

    /**
     * Performs a complete card play.
     */
    public PlayResult play(GameData game, int playerIndex, int cardIndex, ColorChooser chooser) {
        if (Main.debug) System.out.println("playCard");

        if (playerIndex < 0 || playerIndex >= game.getPlayers().size()) {
            return PlayResult.invalid("Invalid player");
        }

        Player player = game.getPlayers().get(playerIndex);
        if (cardIndex < 0 || cardIndex >= player.hand.size()) {
            return PlayResult.invalid("Index out of range");
        }

        int playedCardID = player.hand.get(cardIndex);
        if (!testPlayable(game, playedCardID)) {
            return PlayResult.invalid("Card not playable");
        }

        int cardValue = game.getCardInfo(playedCardID, 2);

        if (cardValue >= SPECIAL_CARD_THRESHOLD && cardValue < ACTION_THRESHOLD) {
            switch (cardValue) {
                case VALUE_DRAW_TWO:
                    if (Main.debug) System.out.println("+2");
                    game.nextTurnDrawCount = 2;
                    break;
                case VALUE_SKIP:
                    if (Main.debug) System.out.println("Skip");
                    game.skip = true;
                    break;
                case VALUE_REVERSE:
                    if (Main.debug) System.out.println("Reverse");
                    game.reverse = !game.reverse;
                    game.turnDirection *= -1;
                    break;
                default:
                    System.out.println("Error indexing card");
                    break;
            }
        } else if (isWildOrPlusFour(game, playedCardID)) {
            if (cardValue == VALUE_WILD_DRAW_FOUR) {
                if (Main.debug) System.out.println("+4");
                game.nextTurnDrawCount = 4;
            } else if (cardValue == VALUE_WILD) {
                if (Main.debug) System.out.println("Wild");
            }

            int chosenColor = chooser == null ? 1 : chooser.chooseColor(playerIndex, playedCardID);
            game.setActiveColor((chosenColor >= 1 && chosenColor <= 4) ? chosenColor : 1);
            if (Main.debug) System.out.println("colorid = " + game.getActiveColor());
        }

        game.removeCardFromHand(playerIndex, cardIndex);
        game.addToDiscardPile(playedCardID);

        if (!isWildOrPlusFour(game, playedCardID)) {
            game.setActiveColor(game.getCardInfo(playedCardID, 3));
        }

        game.setActiveValue(cardValue);

        boolean playerWon = player.hand.isEmpty();
        if (playerWon) {
            game.setGameEnabled(false);
        }

        return PlayResult.validPlay(playedCardID, playerWon);
    }

    /** Checks whether a single card can be played against the current discard. */
    public boolean testPlayable(GameData game, int cardID) {
        if (cardID < 0) return false;
        if (isWildOrPlusFour(game, cardID)) return true;

        int topCardID = game.getTopDiscard();
        if (topCardID < 0) return true;
        if (topCardID == INITIAL_DISCARD_CARD_ID) return true;

        CardData play = game.getCardData(cardID);

        if (isWildOrPlusFour(game, topCardID)) {
            return play.colorID == game.getActiveColor();
        }

        CardData topDiscard = game.getCardData(topCardID);
        int playValue = game.getCardInfo(cardID, 2);
        int topDiscardValue = game.getCardInfo(topCardID, 2);
        return play.colorID == topDiscard.colorID || playValue == topDiscardValue;
    }

    /** Checks whether at least one card in a player's hand is playable. */
    public boolean checkHandPlayable(GameData game, int playerIndex) {
        if (game.getPlayers().isEmpty() || playerIndex < 0 || playerIndex >= game.getPlayers().size()) {
            return false;
        }

        Player player = game.getPlayers().get(playerIndex);
        for (int cardID : player.hand) {
            if (testPlayable(game, cardID)) return true;
        }
        return false;
    }

    public boolean isWildOrPlusFour(GameData game, int cardID) {
        int cardValue = game.getCardInfo(cardID, 2);
        return cardValue == VALUE_WILD_DRAW_FOUR || cardValue == VALUE_WILD;
    }
}
