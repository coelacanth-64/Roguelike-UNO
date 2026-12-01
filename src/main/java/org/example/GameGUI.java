package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.List;

public class GameGUI extends JPanel implements ColorChooser {
    private final RunSession runSession;
    private final Runnable onGameCompleted;
    private GameData gameData;
    private final JPanel handPanel;
    private final JLabel statusLabel;
    private final JLabel turnStatsLabel;
    private final JLabel runStatsLabel;
    private final JLabel discardLabel;
    private Image backgroundImage;

    private int turnCount = 0;
    private int completedTurns = 0;
    private int currentPlayer = 0;
    private boolean levelFinished = false;

    public GameGUI(RunSession runSession, Runnable onGameCompleted) {
        this.runSession = runSession;
        this.onGameCompleted = onGameCompleted;
        this.gameData = runSession.getCurrentGame();
        this.backgroundImage = loadBackgroundImage("bg.png");

        setLayout(new BorderLayout(10, 10));
        setPreferredSize(new Dimension(1280, 720));

        JPanel statusPanel = new JPanel(new GridLayout(3, 1));
        statusPanel.setOpaque(false);
        statusLabel = new JLabel("Player " + (currentPlayer + 1) + "'s Turn", SwingConstants.CENTER);
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        turnStatsLabel = new JLabel("", SwingConstants.CENTER);
        turnStatsLabel.setForeground(Color.WHITE);
        runStatsLabel = new JLabel("", SwingConstants.CENTER);
        runStatsLabel.setForeground(Color.WHITE);
        statusPanel.add(statusLabel);
        statusPanel.add(turnStatsLabel);
        statusPanel.add(runStatsLabel);
        add(statusPanel, BorderLayout.NORTH);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setOpaque(false);

        JPanel discardPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 150));
        discardPanel.setOpaque(false);
        discardLabel = new JLabel("No card yet");
        discardLabel.setForeground(Color.WHITE);
        discardPanel.add(discardLabel);

        handPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        handPanel.setOpaque(false);
        handPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));

        root.add(discardPanel, BorderLayout.NORTH);
        root.add(handPanel, BorderLayout.SOUTH);
        add(root, BorderLayout.CENTER);

        refreshHand();
        updateDiscardDisplay();
        updateTurnStats();
        updateRunStats();
    }

    private Image loadBackgroundImage(String fileName) {
        try {
            URL imageURL = getClass().getClassLoader().getResource(fileName);
            return imageURL == null ? null : new ImageIcon(imageURL).getImage();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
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
        discardLabel.setText("");
        discardLabel.setIcon(loadCardIcon(topCard.imagePath));
    }

    private void refreshHand() {
        handPanel.removeAll();

        if (currentPlayer == Main.botPlayerIndex) {
            JLabel botLabel = new JLabel("Bot is thinking...");
            botLabel.setForeground(Color.WHITE);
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
            int cardH = (int) (150 * scale);
            JButton cardButton = new JButton(loadCardIcon(card.imagePath, cardW, cardH));
            cardButton.setPreferredSize(new Dimension(cardW, cardH));
            cardButton.setMargin(new Insets(0, 0, 0, 0));
            cardButton.setBorder(BorderFactory.createEmptyBorder());
            cardButton.setFocusPainted(false);
            cardButton.setContentAreaFilled(false);
            cardButton.setBorderPainted(false);
            cardButton.setOpaque(false);
            cardButton.setToolTipText(card.toString());
            int cardIndex = i;
            cardButton.addActionListener(e -> handleCardPlay(cardIndex, this));
            handPanel.add(cardButton);
        }

        if (!gameData.checkHandPlayable(currentPlayer) && gameData.isGameEnabled()) {
            JButton passButton = new JButton("Pass turn (no playable cards; no cards to draw)");
            passButton.addActionListener(e -> passTurn());
            handPanel.add(passButton);
        }

        handPanel.revalidate();
        handPanel.repaint();
    }

    private void advanceTurn() {
        turnCount += gameData.turnDirection;
        if (gameData.skip) {
            gameData.skip = false;
            turnCount += gameData.turnDirection;
        }

        currentPlayer = gameData.turnIndex(turnCount);
        statusLabel.setText(currentPlayer == Main.botPlayerIndex
                ? "Bot's Turn"
                : "Player " + (currentPlayer + 1) + "'s Turn");

        if (gameData.nextTurnDrawCount > 0) {
            gameData.drawCards(currentPlayer, gameData.nextTurnDrawCount);
            gameData.nextTurnDrawCount = 0;
        }

        ensurePlayableHand();
        refreshHand();
        updateTurnStats();
        scheduleBotTurn();
    }

    private void scheduleBotTurn() {
        if (currentPlayer != Main.botPlayerIndex || !gameData.isGameEnabled()) return;

        Timer timer = new Timer(800, e -> {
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

    private void ensurePlayableHand() {
        while (!gameData.checkHandPlayable(currentPlayer)) {
            List<Integer> drawnCards = gameData.drawCards(currentPlayer, 1);
            if (drawnCards.isEmpty()) break;
        }
    }

    private void passTurn() {
        ensurePlayableHand();
        if (gameData.checkHandPlayable(currentPlayer) || !gameData.isGameEnabled()) {
            refreshHand();
            return;
        }
        completedTurns++;
        updateTurnStats();
        advanceTurn();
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
        if (!gameData.isGameEnabled() || levelFinished) return;

        PlayResult result = gameData.playCard(currentPlayer, cardIndex, chooser);
        if (!result.validPlay) {
            JOptionPane.showMessageDialog(this, result.message, "Invalid Play", JOptionPane.WARNING_MESSAGE);
            refreshHand();
            return;
        }

        completedTurns++;
        updateTurnStats();
        updateDiscardDisplay();

        if (result.playerWon) {
            boolean humanWon = currentPlayer != Main.botPlayerIndex;
            String winner = humanWon ? "Player " + (currentPlayer + 1) : "Bot";
            finishLevel(winner, humanWon);
            return;
        }

        advanceTurn();
    }

    private void finishLevel(String winner, boolean humanWon) {
        if (levelFinished) return;
        levelFinished = true;

        if (!humanWon) {
            JOptionPane.showMessageDialog(
                    this,
                    "Game Over! The bot won. Your run has been reset.",
                    "Game Over",
                    JOptionPane.INFORMATION_MESSAGE);
            if (Main.debug) { System.out.println("bot won"); }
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
        statusLabel.setText(currentPlayer == Main.botPlayerIndex
                ? "Bot's Turn"
                : "Player " + (currentPlayer + 1) + "'s Turn");
        refreshHand();
        updateDiscardDisplay();
        updateTurnStats();
        updateRunStats();
    }

    private ImageIcon loadCardIcon(String imagePath) {
        return loadCardIcon(imagePath, 110, 150);
    }

    private ImageIcon loadCardIcon(String imagePath, int width, int height) {
        String resourcePath = (imagePath == null || imagePath.isBlank()) ? "b2fv.png" : imagePath;
        URL imageURL = getClass().getClassLoader().getResource(resourcePath);
        if (imageURL == null) {
            BufferedImage placeholder = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = placeholder.createGraphics();
            g2.setColor(new Color(32, 32, 32));
            g2.fillRect(0, 0, width, height);
            g2.setColor(Color.WHITE);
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
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }
}
