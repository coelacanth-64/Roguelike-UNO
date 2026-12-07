
package org.example;

import org.junit.Before;
import org.junit.Test;

import javax.swing.*;
import java.awt.*;

import static org.junit.Assert.*;

public class GameGUITest {

    private RunSession runSession;
    private GameGUI gameGUI;

    @Before
    public void setUp() {
        Main.debug = false;
        Main.botPlayerIndex = 1;

        runSession = new RunSession(4, 54, 2);

        gameGUI = new GameGUI(runSession, () -> {
            // Callback for when the player completes a level.
        });
    }

    @Test
    public void testGameGUIIsCreated() {
        assertNotNull(gameGUI);
    }

    @Test
    public void testGameGUIUsesBorderLayout() {
        assertTrue(gameGUI.getLayout() instanceof BorderLayout);
    }

    @Test
    public void testPreferredSize() {
        Dimension size = gameGUI.getPreferredSize();

        assertEquals(1280, size.width);
        assertEquals(720, size.height);
    }

    @Test
    public void testGameGUIHasThreeMainSections() {
        BorderLayout layout = (BorderLayout) gameGUI.getLayout();

        assertNotNull(layout.getLayoutComponent(BorderLayout.NORTH));
        assertNotNull(layout.getLayoutComponent(BorderLayout.CENTER));
        assertNotNull(layout.getLayoutComponent(BorderLayout.EAST));
    }

    @Test
    public void testStatusLabelIsInitialized() {
        JLabel statusLabel = findLabel(gameGUI, "Player 1's Turn");

        assertNotNull(statusLabel);
    }

    @Test
    public void testTurnStatsAreDisplayed() {
        JLabel statsLabel = findLabel(gameGUI, "Turns:");

        assertNotNull(statsLabel);
        assertTrue(statsLabel.getText().contains("P1:"));
        assertTrue(statsLabel.getText().contains("P2:"));
    }

    @Test
    public void testRunStatsAreDisplayed() {
        JLabel statsLabel = findLabel(gameGUI, "Level:");

        assertNotNull(statsLabel);
        assertTrue(statsLabel.getText().contains("Currency:"));
    }

    @Test
    public void testPowerUpPanelContainsSixPowerUps() {
        JPanel powerUpPanel = (JPanel)
                ((BorderLayout) gameGUI.getLayout())
                        .getLayoutComponent(BorderLayout.EAST);

        assertNotNull(powerUpPanel);
        assertEquals(6, powerUpPanel.getComponentCount());
    }
    
    @Test
    public void testPowerUpButtonsHaveNames() {
    JPanel powerUpPanel = (JPanel)
            ((BorderLayout) gameGUI.getLayout())
                    .getLayoutComponent(BorderLayout.EAST);

    String[] expectedNames = {
            "Hourglass",
            "Sticky Hand",
            "Knife",
            "Toy Gun",
            "Magic Trick",
            "Binoculars"
    };

    assertNotNull(powerUpPanel);
    assertEquals(6, powerUpPanel.getComponentCount());

    for (int i = 0; i < expectedNames.length; i++) {
        JPanel powerUpComponent =
                (JPanel) powerUpPanel.getComponent(i);

        JButton button = findButton(powerUpComponent);

        assertNotNull(button);
        assertEquals(expectedNames[i], button.getToolTipText());
        assertEquals(
                expectedNames[i],
                button.getAccessibleContext().getAccessibleName()
        );

        assertNotNull(button.getIcon());
    }
    }


    @Test
    public void testHandPanelIsCreated() {
        JPanel root = (JPanel)
                ((BorderLayout) gameGUI.getLayout())
                        .getLayoutComponent(BorderLayout.CENTER);

        assertNotNull(root);

        JPanel handPanel = (JPanel)
                ((BorderLayout) root.getLayout())
                        .getLayoutComponent(BorderLayout.SOUTH);

        assertNotNull(handPanel);
    }

    @Test
    public void testHandContainsCardsInitially() {
        JPanel handPanel = getHandPanel();

        assertTrue(handPanel.getComponentCount() > 0);
    }

    @Test
    public void testStartNextLevel() {
    GameResult result = new GameResult(true, 5, 3);

    runSession.completeLevel(result);

    gameGUI.startNextLevel();

    JLabel runStatsLabel = findLabel(gameGUI, "Level:");

    assertNotNull(runStatsLabel);

    assertTrue(runStatsLabel.getText().contains(
            String.valueOf(runSession.getCurrentLevel())));
}

    @Test
    public void testEscapeKeyActionIsRegistered() {
        Object actionKey = gameGUI.getInputMap(
                JComponent.WHEN_IN_FOCUSED_WINDOW)
                .get(KeyStroke.getKeyStroke("ESCAPE"));

        assertEquals("cancelTemporaryMode", actionKey);
        assertNotNull(gameGUI.getActionMap().get(actionKey));
    }

    // Helper method to find a JLabel by its text prefix.
    private JLabel findLabel(Container container, String text) {
        for (Component component : container.getComponents()) {
            if (component instanceof JLabel) {
                JLabel label = (JLabel) component;

                if (label.getText() != null
                        && label.getText().startsWith(text)) {
                    return label;
                }
            }

            if (component instanceof Container) {
                JLabel result = findLabel(
                        (Container) component, text);

                if (result != null) {
                    return result;
                }
            }
        }

        return null;
    }

    // Helper method to find a JButton inside a component.
    private JButton findButton(Container container) {
        for (Component component : container.getComponents()) {
            if (component instanceof JButton) {
                return (JButton) component;
            }

            if (component instanceof Container) {
                JButton result = findButton(
                        (Container) component);

                if (result != null) {
                    return result;
                }
            }
        }

        return null;
    }

    // Helper method to get the hand panel.
    private JPanel getHandPanel() {
        JPanel root = (JPanel)
                ((BorderLayout) gameGUI.getLayout())
                        .getLayoutComponent(BorderLayout.CENTER);

        return (JPanel)
                ((BorderLayout) root.getLayout())
                        .getLayoutComponent(BorderLayout.SOUTH);
    }
}