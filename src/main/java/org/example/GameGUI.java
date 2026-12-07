package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class GameGUI extends JPanel implements ColorChooser {
    private static final int DRAW_DELAY_MS = 100;
    private static final int POWER_UP_IMAGE_WIDTH = 105;
    private static final int POWER_UP_IMAGE_HEIGHT = 147; // 5:7, matching 750x1050

    private final RunSession runSession;
    private final Runnable onGameCompleted;
    private GameData gameData;
    private final JPanel handPanel;
    private final JLabel statusLabel;
    private final JLabel turnStatsLabel;
    private final JLabel runStatsLabel;
    private final JLabel discardLabel;
    private final JPanel powerUpPanel;
    private final Map<ShopItem, JPanel> powerUpComponents = new EnumMap<>(ShopItem.class);
    private final Map<ShopItem, JButton> powerUpButtons = new EnumMap<>(ShopItem.class);
    private final Map<ShopItem, JLabel> powerUpUsesLabels = new EnumMap<>(ShopItem.class);
    private final Map<ShopItem, Image> powerUpImages = new EnumMap<>(ShopItem.class);

    private Image backgroundImage;
    private int turnCount;
    private int completedTurns;
    private int currentPlayer;
    private boolean levelFinished;
    private boolean knifeSelectionMode;
    private boolean peekMode;
    private boolean isDrawing;
    private int activeWildColor = 1;

    public GameGUI(RunSession runSession, Runnable onGameCompleted) {
        this.runSession = runSession;
        this.onGameCompleted = onGameCompleted;
        this.gameData = runSession.getCurrentGame();
        this.backgroundImage = loadBackgroundImage("bg.png");

        setLayout(new BorderLayout(10, 10));
        setPreferredSize(new Dimension(1280, 720));

        JPanel statusPanel = new JPanel(new GridLayout(3, 1));
        statusPanel.setOpaque(false);
        statusLabel = createStatusLabel("Player " + (currentPlayer + 1) + "'s Turn", 20);
        turnStatsLabel = createStatusLabel("", 30);
        runStatsLabel = createStatusLabel("", 20);
        statusPanel.add(statusLabel);
        statusPanel.add(turnStatsLabel);
        statusPanel.add(runStatsLabel);
        add(statusPanel, BorderLayout.NORTH);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setOpaque(false);
        JPanel discardPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 90));
        discardPanel.setOpaque(false);
        discardLabel = new JLabel("No card yet");
        discardLabel.setForeground(Color.LIGHT_GRAY);
        discardPanel.add(discardLabel);

        handPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        handPanel.setOpaque(false);
        handPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));
        root.add(discardPanel, BorderLayout.NORTH);
        root.add(handPanel, BorderLayout.SOUTH);
        add(root, BorderLayout.CENTER);

        powerUpPanel = new JPanel(new GridLayout(3, 2, 6, 6));
        powerUpPanel.setOpaque(false);
        addPowerUp(ShopItem.ITEM_1, "Hourglass");
        addPowerUp(ShopItem.ITEM_2, "Sticky Hand");
        addPowerUp(ShopItem.ITEM_3, "Knife");
        addPowerUp(ShopItem.ITEM_4, "Toy Gun");
        addPowerUp(ShopItem.ITEM_5, "Magic Trick");
        addPowerUp(ShopItem.ITEM_6, "Binoculars");
        add(powerUpPanel, BorderLayout.EAST);

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "cancelTemporaryMode");
        getActionMap().put("cancelTemporaryMode", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent event) {
                cancelTemporaryMode();
            }
        });

        refreshHand();
        updateDiscardDisplay();
        updateTurnStats();
        updateRunStats();
    }

    private JLabel createStatusLabel(String text, int size) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setForeground(Color.LIGHT_GRAY);
        label.setFont(new Font("Georgia", Font.BOLD, size));
        return label;
    }

    private void addPowerUp(ShopItem item, String name) {
        JPanel component = new JPanel();
        component.setLayout(new BoxLayout(component, BoxLayout.Y_AXIS));
        component.setOpaque(false);

        String imagePath = powerUpImagePath(item);
        URL imageURL = getClass().getClassLoader().getResource(imagePath);
        if (imageURL != null) {
            powerUpImages.put(item, new ImageIcon(imageURL).getImage());
        }

        JButton button = new JButton() {
            @Override
            protected void paintComponent(Graphics graphics) {
                Image image = powerUpImages.get(item);
                if (image == null) {
                    super.paintComponent(graphics);
                    graphics.setColor(Color.LIGHT_GRAY);
                    graphics.setFont(new Font("Georgia", Font.BOLD, 12));
                    FontMetrics metrics = graphics.getFontMetrics();
                    int x = (getWidth() - metrics.stringWidth(name)) / 2;
                    int y = (getHeight() + metrics.getAscent()) / 2;
                    graphics.drawString(name, x, y);
                    return;
                }

                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.drawImage(image, 0, 0, getWidth(), getHeight(), this);
                g2.dispose();
            }
        };
        button.setToolTipText(name);
        button.getAccessibleContext().setAccessibleName(name);
        Dimension imageSize = new Dimension(POWER_UP_IMAGE_WIDTH, POWER_UP_IMAGE_HEIGHT);
        button.setPreferredSize(imageSize);
        button.setMinimumSize(imageSize);
        button.setMaximumSize(imageSize);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setRolloverEnabled(false);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.addActionListener(event -> usePowerUp(item));

        JLabel usesLabel = new JLabel("Uses left: 0", SwingConstants.CENTER);
        usesLabel.setForeground(Color.LIGHT_GRAY);
        usesLabel.setFont(new Font("Georgia", Font.BOLD, 12));
        usesLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        component.add(Box.createVerticalGlue());
        component.add(button);
        component.add(usesLabel);
        component.add(Box.createVerticalGlue());

        powerUpComponents.put(item, component);
        powerUpButtons.put(item, button);
        powerUpUsesLabels.put(item, usesLabel);
        powerUpPanel.add(component);
    }

    private String powerUpImagePath(ShopItem item) {
        return switch (item) {
            case ITEM_1 -> "handswap.png";
            case ITEM_2 -> "stickyhand.png";
            case ITEM_3 -> "knife.png";
            case ITEM_4 -> "toygun.png";
            case ITEM_5 -> "magicwand.png";
            case ITEM_6 -> "peek.png";
        };
    }

    private void usePowerUp(ShopItem item) {
        if (isDrawing || !canUsePowerUp(item)) return;

        if (item == ShopItem.ITEM_3) {
            if (knifeSelectionMode) cancelKnifeSelection();
            else beginKnifeSelection();
            return;
        }

        boolean succeeded;
        switch (item) {
            case ITEM_1 -> {
                gameData.swapHands(currentPlayer, Main.botPlayerIndex);
                statusLabel.setText("Hand Swap: You swapped hands with your opponent.");
                succeeded = true;
            }
            case ITEM_2 -> {
                succeeded = gameData.stealRandomCard(currentPlayer, Main.botPlayerIndex);
                statusLabel.setText(succeeded
                        ? "Sticky Hand: You grabbed a card with the sticky hand!"
                        : "Sticky Hand: The bot has no cards to steal!");
            }
            case ITEM_4 -> succeeded = useGun();
            case ITEM_5 -> succeeded = useMagicTrick();
            case ITEM_6 -> succeeded = usePeek();
            default -> succeeded = false;
        }

        if (succeeded) {
            runSession.consumeItem(item);
            refreshHand();
            updateTurnStats();
            updatePowerUpUI();
        }
    }

    private boolean canUsePowerUp(ShopItem item) {
        return currentPlayer != Main.botPlayerIndex
                && !levelFinished
                && !peekMode
                && runSession.getItemCount(item) > 0;
    }

    private void beginKnifeSelection() {
        if (gameData.getPlayerHand(currentPlayer).isEmpty()) {
            statusLabel.setText("You have no cards to remove.");
            return;
        }
        knifeSelectionMode = true;
        statusLabel.setText("Knife: click a card to remove it (Esc or Knife to cancel)");
        refreshHand();
    }

    private void cancelKnifeSelection() {
        if (!knifeSelectionMode) return;
        knifeSelectionMode = false;
        statusLabel.setText(currentPlayer == Main.botPlayerIndex
                ? "Bot's Turn" : "Player " + (currentPlayer + 1) + "'s Turn");
        refreshHand();
    }

    private void cancelTemporaryMode() {
        if (peekMode) returnFromPeek();
        else if (knifeSelectionMode) cancelKnifeSelection();
    }

    private void removeSelectedKnifeCard(int cardIndex) {
        if (isDrawing || !knifeSelectionMode
                || !gameData.removeCardFromHand(currentPlayer, cardIndex)) return;

        knifeSelectionMode = false;
        runSession.consumeItem(ShopItem.ITEM_3);
        if (!gameData.isGameEnabled()) {
            boolean humanWon = currentPlayer != Main.botPlayerIndex;
            finishLevel(humanWon ? "Player " + (currentPlayer + 1) : "Bot", humanWon);
            return;
        }

        statusLabel.setText("Knife: You slashed one of your cards in half");
        refreshHand();
        updateTurnStats();
        updatePowerUpUI();
    }

    private boolean useGun() {
        int opponentIndex = getOpponentIndex();
        boolean removed = gameData.removeRandomCardFromHand(opponentIndex);
        if (!removed) {
            statusLabel.setText("Gun: Your opponent has no cards to remove!");
            return false;
        }
        if (!gameData.isGameEnabled()) {
            runSession.consumeItem(ShopItem.ITEM_4);
            finishLevel("Bot", false);
            return true;
        }
        statusLabel.setText("Gun: You shot one of your opponent's cards out of their hand!");
        return true;
    }

    private boolean useMagicTrick() {
        if (!gameData.randomizeHand(currentPlayer)) {
            statusLabel.setText("Magic Trick: The hand could not be shuffled.");
            return false;
        }
        statusLabel.setText("Magic Trick: Abracadabra! your cards have been shuffled!");
        return true;
    }

    /** Shows the opponent's cards in the hand area until the player returns. */
    private boolean usePeek() {
        List<Integer> opponentHand = gameData.getPlayerHand(getOpponentIndex());
        if (opponentHand.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your opponent has no cards!", "Peek",
                    JOptionPane.INFORMATION_MESSAGE);
            return false;
        }
        peekMode = true;
        knifeSelectionMode = false;
        statusLabel.setText("Viewing opponent's hand — use Return to your hand or Esc.");
        return true;
    }

    private int getOpponentIndex() {
        return (currentPlayer + 1) % gameData.getPlayers().size();
    }

    private void returnFromPeek() {
        if (!peekMode) return;
        peekMode = false;
        statusLabel.setText("Player " + (currentPlayer + 1) + "'s Turn");
        refreshHand();
    }

    private void updatePowerUpUI() {
        boolean humanTurn = currentPlayer != Main.botPlayerIndex && !levelFinished;
        for (ShopItem item : ShopItem.values()) {
            boolean owned = runSession.getItemCount(item) > 0;
            boolean visible = humanTurn && owned;
            powerUpComponents.get(item).setVisible(visible);
            powerUpButtons.get(item).setEnabled(visible && !peekMode);
            powerUpUsesLabels.get(item).setText("Uses left: " + runSession.getItemCount(item));
        }
        powerUpPanel.revalidate();
        powerUpPanel.repaint();
    }

    private Image loadBackgroundImage(String fileName) {
        URL imageURL = getClass().getClassLoader().getResource(fileName);
        return imageURL == null ? null : new ImageIcon(imageURL).getImage();
    }

    private void updateDiscardDisplay() {
        int topCardId = gameData.getTopDiscard();
        if (Main.debug) System.out.println(gameData.getCardData(topCardId));
        if (topCardId < 0) {
            discardLabel.setIcon(null);
            discardLabel.setText("No card yet");
            return;
        }

        CardData topCard = gameData.getCardData(topCardId);
        String imagePath = topCard.imagePath;
        int cardValue = gameData.getCardInfo(topCardId, 2);
        if (cardValue == 51 || cardValue == 52) {
            String colorName = switch (activeWildColor) {
                case 1 -> "Red";
                case 2 -> "Blue";
                case 3 -> "Green";
                case 4 -> "Yellow";
                default -> "Red";
            };
            String coloredImage = (cardValue == 51 ? "Plus4" : "wild") + colorName + ".png";
            if (getClass().getClassLoader().getResource(coloredImage) != null) imagePath = coloredImage;
        }
        discardLabel.setText("");
        discardLabel.setIcon(loadCardIcon(imagePath));
    }

    private void refreshHand() {
        handPanel.removeAll();
        updatePowerUpUI();

        if (peekMode) {
            renderPeekHand();
            handPanel.revalidate();
            handPanel.repaint();
            return;
        }
        if (currentPlayer == Main.botPlayerIndex) {
            JLabel botLabel = new JLabel("Bot is thinking...");
            botLabel.setForeground(Color.LIGHT_GRAY);
            handPanel.add(botLabel);
            handPanel.revalidate();
            handPanel.repaint();
            return;
        }

        List<Integer> currentHand = gameData.getPlayerHand(currentPlayer);
        for (int i = 0; i < currentHand.size(); i++) {
            int cardID = currentHand.get(i);
            if (cardID > 100 || cardID < 0) continue;

            CardData card = gameData.getCardData(cardID);
            double scale = Math.max(0.45, 1.0 - (currentHand.size() - 7) * 0.08);
            int cardW = (int) (110 * scale);
            int cardH = (int) (154 * scale);
            JButton cardButton = new JButton(loadCardIcon(card.imagePath, cardW, cardH));
            cardButton.setPreferredSize(new Dimension(cardW, cardH));
            cardButton.setMargin(new Insets(0, 0, 0, 0));
            cardButton.setBorder(BorderFactory.createEmptyBorder());
            cardButton.setFocusPainted(false);
            cardButton.setContentAreaFilled(false);
            cardButton.setBorderPainted(false);
            cardButton.setOpaque(false);
            cardButton.setEnabled(true);
            cardButton.setToolTipText(knifeSelectionMode
                    ? "Click to remove with Knife: " + card : card.toString());

            int cardIndex = i;
            cardButton.addActionListener(event -> {
                if (isDrawing) return;
                if (knifeSelectionMode) removeSelectedKnifeCard(cardIndex);
                else handleCardPlay(cardIndex, this);
            });
            handPanel.add(cardButton);
        }
        handPanel.revalidate();
        handPanel.repaint();
    }

    /** Renders the opponent's hand as display-only cards and a return button. */
    private void renderPeekHand() {
        List<Integer> opponentHand = gameData.getPlayerHand(getOpponentIndex());
        JLabel title = new JLabel("Opponent's hand");
        title.setForeground(Color.LIGHT_GRAY);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        handPanel.add(title);

        double scale = Math.max(0.45, 1.0 - (opponentHand.size() - 7) * 0.08);
        int cardW = (int) (110 * scale);
        int cardH = (int) (154 * scale);
        for (int cardID : opponentHand) {
            if (cardID < 0 || cardID > 100) continue;
            CardData card = gameData.getCardData(cardID);
            JLabel cardImage = new JLabel(loadCardIcon(card.imagePath, cardW, cardH));
            cardImage.setToolTipText(card.toString());
            handPanel.add(cardImage);
        }

        JButton returnButton = new JButton("Return to your hand");
        returnButton.addActionListener(event -> returnFromPeek());
        handPanel.add(returnButton);
    }

    private void advanceTurn() {
        if (isDrawing) return;
        knifeSelectionMode = false;
        peekMode = false;

        turnCount += gameData.turnDirection;
        if (gameData.skip) {
            gameData.skip = false;
            turnCount += gameData.turnDirection;
        }

        currentPlayer = gameData.turnIndex(turnCount);
        statusLabel.setText(currentPlayer == Main.botPlayerIndex
                ? "Bot's Turn" : "Player " + (currentPlayer + 1) + "'s Turn");

        int penaltyCount = gameData.nextTurnDrawCount;
        gameData.nextTurnDrawCount = 0;
        drawTurnCardsWithDelay(currentPlayer, penaltyCount, () -> {
            refreshHand();
            updateTurnStats();
            scheduleBotTurn();
        });
    }

    /** Draws queued penalty cards and then draws until the player has a playable card. */
    private void drawTurnCardsWithDelay(int playerIndex, int penaltyCount, Runnable onComplete) {
        isDrawing = true;
        statusLabel.setText("Drawing cards...");
        refreshHand();

        final int[] drawnCount = {0};
        Timer timer = new Timer(DRAW_DELAY_MS, null);
        timer.addActionListener(event -> {
            boolean penaltyComplete = drawnCount[0] >= penaltyCount;
            if (penaltyComplete && gameData.checkHandPlayable(playerIndex)) {
                finishDrawing(timer, playerIndex, onComplete);
                return;
            }

            List<Integer> drawn = gameData.drawCards(playerIndex, 1);
            if (drawn.isEmpty()) {
                finishDrawing(timer, playerIndex, onComplete);
                return;
            }

            drawnCount[0]++;
            updateTurnStats();
            refreshHand();
            if (drawnCount[0] >= penaltyCount && gameData.checkHandPlayable(playerIndex)) {
                finishDrawing(timer, playerIndex, onComplete);
            }
        });
        timer.start();
    }

    private void finishDrawing(Timer timer, int playerIndex, Runnable onComplete) {
        timer.stop();
        isDrawing = false;
        if (playerIndex == currentPlayer) {
            refreshHand();
            updateTurnStats();
            statusLabel.setText(currentPlayer == Main.botPlayerIndex
                    ? "Bot's Turn" : "Player " + (currentPlayer + 1) + "'s Turn");
        }
        onComplete.run();
    }

    private void scheduleBotTurn() {
        if (currentPlayer != Main.botPlayerIndex || !gameData.isGameEnabled()) return;
        Timer timer = new Timer(800, event -> {
            if (!gameData.isGameEnabled() || currentPlayer != Main.botPlayerIndex) return;
            Bot bot = (Bot) gameData.getPlayers().get(currentPlayer);
            int cardIndex = bot.chooseCardIndex(gameData);
            if (cardIndex == -1) {
                passTurn();
                return;
            }
            handleCardPlay(cardIndex, bot);
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void passTurn() {
        if (isDrawing) return;
        if (gameData.checkHandPlayable(currentPlayer) || !gameData.isGameEnabled()) {
            refreshHand();
            return;
        }

        drawTurnCardsWithDelay(currentPlayer, 0, () -> {
            if (gameData.checkHandPlayable(currentPlayer) || !gameData.isGameEnabled()) {
                refreshHand();
                return;
            }
            completedTurns++;
            updateTurnStats();
            advanceTurn();
        });
    }

    private void updateTurnStats() {
        StringBuilder stats = new StringBuilder("Turns: ").append(completedTurns).append("  |  Cards: ");
        List<Player> players = gameData.getPlayers();
        for (int i = 0; i < players.size(); i++) {
            if (i > 0) stats.append("   ");
            stats.append("P").append(i + 1).append(": ").append(gameData.getPlayerHand(i).size());
        }
        turnStatsLabel.setText(stats.toString());
    }

    private void updateRunStats() {
        runStatsLabel.setText("Level: " + runSession.getCurrentLevel()
                + "  |  Currency: " + runSession.getCurrency());
    }

    private void handleCardPlay(int cardIndex, ColorChooser chooser) {
        if (isDrawing || !gameData.isGameEnabled() || levelFinished || peekMode) return;

        int[] chosenWildColor = {activeWildColor};
        ColorChooser recordingChooser = (playerIndex, cardId) -> {
            int selectedColor = chooser.chooseColor(playerIndex, cardId);
            chosenWildColor[0] = selectedColor;
            return selectedColor;
        };

        PlayResult result = gameData.playCard(currentPlayer, cardIndex, recordingChooser);
        if (!result.validPlay) {
            JOptionPane.showMessageDialog(this, result.message, "Invalid Play", JOptionPane.WARNING_MESSAGE);
            refreshHand();
            return;
        }

        int playedValue = gameData.getCardInfo(result.playedCardID, 2);
        if (playedValue == 51 || playedValue == 52) activeWildColor = chosenWildColor[0];

        completedTurns++;
        updateTurnStats();
        updateDiscardDisplay();
        if (result.playerWon) {
            boolean humanWon = currentPlayer != Main.botPlayerIndex;
            finishLevel(humanWon ? "Player " + (currentPlayer + 1) : "Bot", humanWon);
            return;
        }
        advanceTurn();
    }

    private void finishLevel(String winner, boolean humanWon) {
        if (levelFinished) return;
        levelFinished = true;

        if (!humanWon) {
            JOptionPane.showMessageDialog(this,
                    "Game Over! The bot won. Your run has been reset.",
                    "Game Over", JOptionPane.INFORMATION_MESSAGE);
            if (Main.debug) System.out.println("bot won");
            resetToNewRun();
            return;
        }

        int opponentCardsRemaining = 0;
        int humanPlayerIndex = Main.botPlayerIndex == 0 ? 1 : 0;
        for (int i = 0; i < gameData.getPlayers().size(); i++) {
            if (i != humanPlayerIndex) {
                opponentCardsRemaining += gameData.getPlayerHand(i).size();
            }
        }

        GameResult result = new GameResult(true, completedTurns, opponentCardsRemaining);
        int reward = runSession.completeLevel(result);
        statusLabel.setText(winner + " wins!  Currency earned: " + reward);
        updateRunStats();
        refreshHand();
        onGameCompleted.run();
    }

    /** Resets all run and visible level state after a loss. */
    private void resetToNewRun() {
        runSession.resetRun();
        gameData = runSession.getCurrentGame();
        resetLevelDisplay();
        scheduleBotTurn();
    }

    /** Starts the level after the shop has been dismissed. */
    public void startNextLevel() {
        runSession.startNextLevel();
        gameData = runSession.getCurrentGame();
        resetLevelDisplay();
        scheduleBotTurn();
    }

    private void resetLevelDisplay() {
        turnCount = 0;
        completedTurns = 0;
        currentPlayer = 0;
        levelFinished = false;
        knifeSelectionMode = false;
        peekMode = false;
        isDrawing = false;
        activeWildColor = 1;
        statusLabel.setText(currentPlayer == Main.botPlayerIndex
                ? "Bot's Turn" : "Player " + (currentPlayer + 1) + "'s Turn");
        refreshHand();
        updateDiscardDisplay();
        updateTurnStats();
        updateRunStats();
    }

    private ImageIcon loadCardIcon(String imagePath) {
        return loadCardIcon(imagePath, 165, 231);
    }

    private ImageIcon loadCardIcon(String imagePath, int width, int height) {
        String resourcePath = (imagePath == null || imagePath.isBlank()) ? "b2fv.png" : imagePath;
        URL imageURL = getClass().getClassLoader().getResource(resourcePath);
        if (imageURL == null) {
            BufferedImage placeholder = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = placeholder.createGraphics();
            g2.setColor(new Color(32, 32, 32));
            g2.fillRect(0, 0, width, height);
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawRect(Math.max(1, width / 22), Math.max(1, height / 30),
                    width - Math.max(2, width / 11), height - Math.max(2, height / 15));
            g2.dispose();
            return new ImageIcon(placeholder);
        }
        ImageIcon icon = new ImageIcon(imageURL);
        Image scaled = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    @Override
    public int chooseColor(int playerIndex, int cardId) {
        String[] colorNames = {"Red", "Blue", "Green", "Yellow"};
        int choice = JOptionPane.showOptionDialog(this,
                "Choose the new color for the wild card.", "Choose Color",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, colorNames, colorNames[0]);
        return choice < 0 ? 1 : choice + 1;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (backgroundImage != null) {
            graphics.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }
}
