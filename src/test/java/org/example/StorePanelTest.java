
package org.example;

import org.junit.Before;
import org.junit.Test;

import javax.swing.*;
import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class StorePanelTest {

    private RunSession runSession;
    private StorePanel storePanel;

    @Before
    public void setUp() {
        Main.debug = false;
        Main.botPlayerIndex = 1;

        runSession = new RunSession(3, 52, 2);
        storePanel = new StorePanel(runSession, () -> {});
    }

    private Object getPrivateField(String fieldName) throws Exception {
        Field field = StorePanel.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(storePanel);
    }

    private JButton[] getOfferButtons() throws Exception {
        return (JButton[]) getPrivateField("offerButtons");
    }

    private JLabel[] getItemLabels() throws Exception {
        return (JLabel[]) getPrivateField("itemLabels");
    }

    private JLabel[] getCostLabels() throws Exception {
        return (JLabel[]) getPrivateField("costLabels");
    }

    private ShopItem[] getOfferedItems() throws Exception {
        return (ShopItem[]) getPrivateField("offeredItems");
    }

    private int[] getOfferCosts() throws Exception {
        return (int[]) getPrivateField("offerCosts");
    }

    private boolean[] getPurchased() throws Exception {
        return (boolean[]) getPrivateField("purchased");
    }

    @Test
    public void testStorePanelUsesBorderLayout() {
        assertTrue(storePanel.getLayout() instanceof java.awt.BorderLayout);
    }

    @Test
    public void testStorePanelHasTwoOffers() throws Exception {
        assertEquals(2, getOfferButtons().length);
        assertEquals(2, getItemLabels().length);
        assertEquals(2, getCostLabels().length);
    }

    @Test
    public void testOffersAreNotNull() throws Exception {
        for (ShopItem item : getOfferedItems()) {
            assertNotNull(item);
        }
    }

    @Test
    public void testOffersAreDistinct() throws Exception {
        ShopItem[] items = getOfferedItems();

        Set<ShopItem> uniqueItems = new HashSet<>();
        uniqueItems.add(items[0]);
        uniqueItems.add(items[1]);

        assertEquals(2, uniqueItems.size());
    }

    @Test
    public void testOfferCostsAreWithinExpectedRange() throws Exception {
        for (int cost : getOfferCosts()) {
            assertTrue(cost >= 15);
            assertTrue(cost <= 35);
        }
    }

    @Test
    public void testItemLabelsMatchOfferedItems() throws Exception {
        ShopItem[] items = getOfferedItems();
        JLabel[] labels = getItemLabels();

        for (int i = 0; i < items.length; i++) {
            assertEquals(items[i].getDisplayName(), labels[i].getText());
        }
    }

    @Test
    public void testCostLabelsDisplayCorrectCosts() throws Exception {
        int[] costs = getOfferCosts();
        JLabel[] labels = getCostLabels();

        for (int i = 0; i < costs.length; i++) {
            assertEquals(
                    "Cost: " + costs[i] + " currency",
                    labels[i].getText()
            );
        }
    }

    @Test
    public void testOfferButtonsAreInitiallyEnabled() throws Exception {
        for (JButton button : getOfferButtons()) {
            assertTrue(button.isEnabled());
        }
    }

    @Test
    public void testOffersAreInitiallyNotPurchased() throws Exception {
        for (boolean purchased : getPurchased()) {
            assertFalse(purchased);
        }
    }

    @Test
    public void testCurrencyLabelDisplaysStartingCurrency() throws Exception {
        JLabel currencyLabel = (JLabel) getPrivateField("currencyLabel");

        assertEquals("Currency: 30", currencyLabel.getText());
    }

    @Test
    public void testInventoryLabelDisplaysAllItems() throws Exception {
        JLabel inventoryLabel = (JLabel) getPrivateField("inventoryLabel");

        assertTrue(inventoryLabel.getText().contains("Hand Swap x0"));
        assertTrue(inventoryLabel.getText().contains("Sticky Hand x0"));
        assertTrue(inventoryLabel.getText().contains("Knife x0"));
        assertTrue(inventoryLabel.getText().contains("Gun x0"));
        assertTrue(inventoryLabel.getText().contains("Magic Trick x0"));
        assertTrue(inventoryLabel.getText().contains("Peek x0"));
    }

    @Test
    public void testContinueButtonDisplaysCurrentLevel() throws Exception {
        JButton continueButton = (JButton) getPrivateField("continueButton");

        assertEquals(
                "Continue to level " + runSession.getCurrentLevel(),
                continueButton.getText()
        );
    }

    @Test
    public void testContinueButtonRunsCallback() {
        AtomicBoolean callbackExecuted = new AtomicBoolean(false);

        StorePanel panel = new StorePanel(
                runSession,
                () -> callbackExecuted.set(true)
        );

        JButton continueButton;

        try {
            Field field = StorePanel.class.getDeclaredField("continueButton");
            field.setAccessible(true);
            continueButton = (JButton) field.get(panel);
        } catch (Exception exception) {
            fail("Could not access continue button: " + exception.getMessage());
            return;
        }

        continueButton.doClick();

        assertTrue(callbackExecuted.get());
    }

    @Test
    public void testSuccessfulPurchaseUpdatesCurrencyAndInventory() throws Exception {
        // Give the player enough currency for either randomized offer.
        runSession.completeLevel(new GameResult(true, 0, 0));

        ShopItem[] items = getOfferedItems();
        int[] costs = getOfferCosts();
        JButton[] buttons = getOfferButtons();

        int originalCurrency = runSession.getCurrency();
        ShopItem purchasedItem = items[0];
        int originalItemCount = runSession.getItemCount(purchasedItem);

        buttons[0].doClick();

        assertEquals(originalCurrency - costs[0], runSession.getCurrency());
        assertEquals(originalItemCount + 1,
                runSession.getItemCount(purchasedItem));
        assertTrue(getPurchased()[0]);
        assertFalse(buttons[0].isEnabled());
        assertEquals("Purchased", getCostLabels()[0].getText());
    }

    @Test
    public void testPurchaseUpdatesCurrencyLabel() throws Exception {
        runSession.completeLevel(new GameResult(true, 0, 0));

        int expectedCurrency = runSession.getCurrency() - getOfferCosts()[0];
        getOfferButtons()[0].doClick();

        JLabel currencyLabel = (JLabel) getPrivateField("currencyLabel");

        assertEquals("Currency: " + expectedCurrency, currencyLabel.getText());
    }

    @Test
    public void testRefreshingOffersEnablesButtonsAgain() throws Exception {
        runSession.completeLevel(new GameResult(true, 0, 0));

        getOfferButtons()[0].doClick();

        storePanel.refreshOffers();

        for (JButton button : getOfferButtons()) {
            assertTrue(button.isEnabled());
        }

        for (boolean purchased : getPurchased()) {
            assertFalse(purchased);
        }
    }

    @Test
    public void testRefreshingOffersUpdatesContinueButton() throws Exception {
        JButton continueButton = (JButton) getPrivateField("continueButton");

        storePanel.refreshOffers();

        assertEquals(
                "Continue to level " + runSession.getCurrentLevel(),
                continueButton.getText()
        );
    }
}