package org.example;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.ThreadLocalRandom;

/** A simple between-level shop screen with two placeholder offers. */
public final class StorePanel extends JPanel {
    private static final int SLOT_COUNT = 2;
    private static final int BASE_COST = 30;
    private static final int COST_VARIANCE = 20;

    private final RunSession runSession;
    private final Runnable onContinue;
    private final JLabel currencyLabel;
    private final JLabel[] costLabels = new JLabel[SLOT_COUNT];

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
            offersPanel.add(createOfferSlot(i));
        }
        add(offersPanel, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        currencyLabel = new JLabel();
        currencyLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        footer.add(currencyLabel, BorderLayout.WEST);

        JButton continueButton = new JButton("Continue to Next Round");
        continueButton.addActionListener(event -> this.onContinue.run());
        footer.add(continueButton, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);

        refreshOffers();
    }

    /** Randomizes the placeholder costs and refreshes the displayed currency. */
    public void refreshOffers() {
        for (JLabel costLabel : costLabels) {
            if (costLabel != null) {
                int cost = BASE_COST + ThreadLocalRandom.current().nextInt(-COST_VARIANCE, COST_VARIANCE + 1);
                costLabel.setText("Cost: " + cost + " currency");
            }
        }
        currencyLabel.setText("Currency: " + runSession.getCurrency());
    }

    private JPanel createOfferSlot(int slotIndex) {
        JPanel slot = new JPanel();
        slot.setLayout(new BoxLayout(slot, BoxLayout.Y_AXIS));
        slot.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        JLabel imagePlaceholder = new JLabel("Item image goes here", SwingConstants.CENTER);
        imagePlaceholder.setPreferredSize(new Dimension(260, 220));
        imagePlaceholder.setMinimumSize(new Dimension(260, 220));
        imagePlaceholder.setMaximumSize(new Dimension(260, 220));
        imagePlaceholder.setBorder(BorderFactory.createDashedBorder(Color.LIGHT_GRAY));
        imagePlaceholder.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel costLabel = new JLabel("Cost: -- currency", SwingConstants.CENTER);
        costLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        costLabels[slotIndex] = costLabel;

        slot.add(Box.createVerticalGlue());
        slot.add(imagePlaceholder);
        slot.add(Box.createRigidArea(new Dimension(0, 12)));
        slot.add(costLabel);
        slot.add(Box.createVerticalGlue());
        return slot;
    }
}
