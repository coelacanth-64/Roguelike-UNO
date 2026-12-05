package org.example;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** A between-level shop with two randomly selected placeholder offers. */
public final class StorePanel extends JPanel {
    private static final int SLOT_COUNT = 2;
    private static final int BASE_COST = 25;
    private static final int COST_VARIANCE = 10;

    private final RunSession runSession;
    private final Runnable onContinue;
    private final JLabel currencyLabel;
    private final JLabel inventoryLabel;
    private final JButton continueButton;
    private final JButton[] offerButtons = new JButton[SLOT_COUNT];
    private final JLabel[] itemLabels = new JLabel[SLOT_COUNT];
    private final JLabel[] costLabels = new JLabel[SLOT_COUNT];
    private final ShopItem[] offeredItems = new ShopItem[SLOT_COUNT];
    private final int[] offerCosts = new int[SLOT_COUNT];
    private final boolean[] purchased = new boolean[SLOT_COUNT];

    public StorePanel(RunSession runSession, Runnable onContinue) {
        this.runSession = runSession;
        this.onContinue = onContinue;

        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel title = new JLabel("Shop", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        add(title, BorderLayout.NORTH);

        JPanel offersPanel = new JPanel(new GridLayout(1, SLOT_COUNT, 24, 0));
        for (int i = 0; i < SLOT_COUNT; i++) {
            offersPanel.add(createOfferButton(i));
        }
        add(offersPanel, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(8, 8));
        JPanel accountPanel = new JPanel();
        accountPanel.setLayout(new BoxLayout(accountPanel, BoxLayout.Y_AXIS));
        currencyLabel = new JLabel();
        currencyLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        inventoryLabel = new JLabel();
        accountPanel.add(currencyLabel);
        accountPanel.add(inventoryLabel);
        footer.add(accountPanel, BorderLayout.WEST);

        continueButton = new JButton();
        continueButton.addActionListener(event -> this.onContinue.run());
        footer.add(continueButton, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);

        refreshOffers();
    }

    /** Selects two distinct items, randomizes their prices, and updates account details. */
    public void refreshOffers() {
        continueButton.setText("Continue to level " + runSession.getCurrentLevel());
        List<ShopItem> shuffledItems = new ArrayList<>(List.of(ShopItem.values()));
        Collections.shuffle(shuffledItems);

        for (int i = 0; i < SLOT_COUNT; i++) {
            offeredItems[i] = shuffledItems.get(i);
            offerCosts[i] = BASE_COST
                    + ThreadLocalRandom.current().nextInt(-COST_VARIANCE, COST_VARIANCE + 1);
            purchased[i] = false;
            itemLabels[i].setText(offeredItems[i].getDisplayName());
            costLabels[i].setText("Cost: " + offerCosts[i] + " currency");
            offerButtons[i].setEnabled(true);
        }
        updateAccountDisplay();
    }

    private JButton createOfferButton(int slotIndex) {
        JButton offerButton = new JButton();
        offerButton.setLayout(new BoxLayout(offerButton, BoxLayout.Y_AXIS));
        offerButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        offerButton.setFocusPainted(true);

        JLabel imagePlaceholder = new JLabel("Item image goes here", SwingConstants.CENTER);
        imagePlaceholder.setPreferredSize(new Dimension(260, 220));
        imagePlaceholder.setMinimumSize(new Dimension(260, 220));
        imagePlaceholder.setMaximumSize(new Dimension(260, 220));
        imagePlaceholder.setBorder(BorderFactory.createDashedBorder(Color.LIGHT_GRAY));
        imagePlaceholder.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel itemLabel = new JLabel("Item", SwingConstants.CENTER);
        itemLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        itemLabels[slotIndex] = itemLabel;

        JLabel costLabel = new JLabel("Cost: -- currency", SwingConstants.CENTER);
        costLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        costLabels[slotIndex] = costLabel;

        offerButton.add(Box.createVerticalGlue());
        offerButton.add(imagePlaceholder);
        offerButton.add(Box.createRigidArea(new Dimension(0, 8)));
        offerButton.add(itemLabel);
        offerButton.add(Box.createRigidArea(new Dimension(0, 4)));
        offerButton.add(costLabel);
        offerButton.add(Box.createVerticalGlue());
        offerButton.addActionListener(event -> purchaseOffer(slotIndex));
        offerButtons[slotIndex] = offerButton;
        return offerButton;
    }

    private void purchaseOffer(int slotIndex) {
        if (purchased[slotIndex]) {
            return;
        }

        if (!runSession.purchaseItem(offeredItems[slotIndex], offerCosts[slotIndex])) {
            JOptionPane.showMessageDialog(this,
                    "You do not have enough currency for " + offeredItems[slotIndex].getDisplayName() + ".",
                    "Not Enough Currency",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        purchased[slotIndex] = true;
        offerButtons[slotIndex].setEnabled(false);
        costLabels[slotIndex].setText("Purchased");
        updateAccountDisplay();
    }

    private void updateAccountDisplay() {
        currencyLabel.setText("Currency: " + runSession.getCurrency());
        StringBuilder inventoryText = new StringBuilder("Inventory: ");
        ShopItem[] items = ShopItem.values();
        for (int i = 0; i < items.length; i++) {
            if (i > 0) {
                inventoryText.append("   ");
            }
            inventoryText.append(items[i].getDisplayName())
                    .append(" x")
                    .append(runSession.getItemCount(items[i]));
        }
        inventoryLabel.setText(inventoryText.toString());
    }
}
