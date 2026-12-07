package org.example;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

/** Main menu shown before starting a run. */
public final class MainMenu extends JPanel {
    private static final Color MENU_TEXT = Color.LIGHT_GRAY;
    private static final Font MENU_FONT = new Font("Georgia", Font.BOLD, 20);

    private final Image backgroundImage;

    public MainMenu(Runnable onPlay) {
        backgroundImage = loadBackgroundImage("bg3.png");
        setLayout(new GridBagLayout());
        setOpaque(false);

        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setOpaque(false);

        JLabel title = new JLabel("Roguelike UNO", SwingConstants.CENTER);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setForeground(MENU_TEXT);
        title.setFont(new Font("Georgia", Font.BOLD, 42));
        menu.add(title);
        menu.add(Box.createVerticalStrut(36));

        JButton playButton = createMenuButton("Play");
        playButton.addActionListener(event -> onPlay.run());
        menu.add(playButton);
        menu.add(Box.createVerticalStrut(14));

        JButton howToPlayButton = createMenuButton("How to Play");
        howToPlayButton.addActionListener(event -> showHowToPlay());
        menu.add(howToPlayButton);
        menu.add(Box.createVerticalStrut(14));

        JButton quitButton = createMenuButton("Quit");
        quitButton.addActionListener(event -> System.exit(0));
        menu.add(quitButton);

        add(menu);
    }

    private JButton createMenuButton(String text) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        setPreferredSize(new Dimension(1280, 720));
        button.setMaximumSize(new Dimension(240, 52));
        button.setFont(MENU_FONT);
        button.setForeground(MENU_TEXT);
        button.setBackground(new Color(25, 25, 25, 190));
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MENU_TEXT),
                BorderFactory.createEmptyBorder(10, 24, 10, 24)));
        return button;
    }

    private void showHowToPlay() {
        String instructions = "In the center of the cloth is the discard pile.\n"
                + "Played cards are put in the discard pile when played.\n"
                + "Played cards must match either the color or value of the card on the top of the pile\n"
                + "Some cards have special effects. These cards are:\n\n"
                + "Wild Magic: Can be played at any time. Choose a new color.\n"
                + "+4: Can be played at any time. Choose a new color and make your opponent draw four cards\n"
                + "Skip: Skip your opponents turn. Play another card instead\n"
                + "Reverse: Reverse the turn order. If there are only 2 players, this acts as a Skip\n"
                + "+2: Make your opponent draw two cards\n\n"
                + "There are also items. Use your items strategically, and be the first to 0 cards to win the level\n"
                + "Every level starts with more cards in your hand. You earn money at the end of each level to buy items from the shop.";
        JOptionPane.showMessageDialog(this, instructions, "How to Play",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private Image loadBackgroundImage(String fileName) {
        URL imageURL = getClass().getClassLoader().getResource(fileName);
        return imageURL == null ? null : new ImageIcon(imageURL).getImage();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (backgroundImage != null) {
            graphics.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        } else {
            graphics.setColor(new Color(24, 35, 29));
            graphics.fillRect(0, 0, getWidth(), getHeight());
        }
    }
}
