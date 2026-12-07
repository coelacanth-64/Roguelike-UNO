package org.example;

import javax.swing.*;
import java.awt.*;

/*
    Main initializes the menu and the game screens.
*/
public class Main {
    public static boolean debug = false;
    public static int handSize = 3;
    public static int deckSize = 52;
    public static int playerCount = 2;
    public static int botPlayerIndex = 1;
    public static boolean runUIGame = true;
    //public static boolean runConsoleGame = false;

    public static void main(String[] args) {
        if (!runUIGame) {
            return;
        }

        SwingUtilities.invokeLater(() -> {
            CardLayout screenLayout = new CardLayout();
            JPanel screens = new JPanel(screenLayout);
            MainMenu mainMenu = new MainMenu(() -> showGameScreens(screens, screenLayout));
            screens.add(mainMenu, "menu");

            JFrame frame = new JFrame("Roguelike UNO");
            frame.setContentPane(screens);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            screenLayout.show(screens, "menu");
        });
    }

    private static void showGameScreens(JPanel screens, CardLayout screenLayout) {
        RunSession runSession = new RunSession(handSize, deckSize, playerCount);
        GameGUI[] gameGui = new GameGUI[1];

        StorePanel storePanel = new StorePanel(runSession, () -> {
            gameGui[0].startNextLevel();
            screenLayout.show(screens, "game");
        });
        gameGui[0] = new GameGUI(runSession, () -> {
            storePanel.refreshOffers();
            screenLayout.show(screens, "store");
        });

        screens.add(gameGui[0], "game");
        screens.add(storePanel, "store");
        screenLayout.show(screens, "game");
    }
}
