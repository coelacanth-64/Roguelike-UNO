package org.example;

import javax.swing.*;
import java.awt.*;

/*
    Main should primarily be used to initialize the game itself, as well as passing specific
    arguments we may need for testing (ex. debug allows to see more console outputs to know what is being executed)
*/

public class Main {
    public static boolean debug = true;
    public static int handSize = 4;
    public static int deckSize = 54;
    public static int playerCount = 2;
    public static int botPlayerIndex = 1;
    public static boolean runUIGame = true;
    public static boolean runConsoleGame = false;

    public static void main(String[] args) {

        if (runUIGame) {
            System.out.println("Running game UI.");
            SwingUtilities.invokeLater(() -> {
                RunSession runSession = new RunSession(handSize, deckSize, playerCount);
                CardLayout screenLayout = new CardLayout();
                JPanel screens = new JPanel(screenLayout);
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

                JFrame frame = new JFrame("Roguelike UNO");
                frame.setContentPane(screens);
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.pack();
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
            });
        }

        // not fully updated, (using older code) but should still work.
        if (runConsoleGame) {
            System.out.println("Running game in console.");
            GameData game = new GameData();
            Console console = new Console(game);

            console.runConsoleGame(handSize, deckSize, playerCount);
        }
    }
}
