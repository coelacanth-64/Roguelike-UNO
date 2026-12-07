package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** A between-level shop with randomly selected offers. */
public final class StorePanel extends JPanel {
    private static final int SLOT_COUNT = 2;
    private static final int BASE_COST = 25;
    private static final int COST_VARIANCE = 10;
    private static final int OFFER_IMAGE_WIDTH = 300;
    private static final int OFFER_IMAGE_HEIGHT = 360;
    private static final Font SHOP_FONT = new Font("Georgia", Font.PLAIN, 16);
    private static final Color SHOP_TEXT_COLOR = Color.LIGHT_GRAY;

    private final RunSession runSession;
    private final Runnable onContinue;
    private final JLabel currencyLabel;
    private final JLabel inventoryLabel;
    private final JButton continueButton;
    private final JButton[] offerButtons = new JButton[SLOT_COUNT];
    private final ShopItem[] offeredItems = new ShopItem[SLOT_COUNT];
    private final int[] offerCosts = new int[SLOT_COUNT];
    private final boolean[] purchased = new boolean[SLOT_COUNT];
    private final Image backgroundImage;

    public StorePanel(RunSession runSession, Runnable onContinue) {
        this.runSession = runSession;
        this.onContinue = onContinue;
        this.backgroundImage = loadBackgroundImage("bg2.png");

        setLayout(new BorderLayout(12, 12));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel title = new JLabel("Shop", SwingConstants.CENTER);
        styleLabel(title, 28, Font.BOLD);
        add(title, BorderLayout.NORTH);

        JPanel offersPanel = new JPanel(new GridLayout(1, SLOT_COUNT, 24, 0));
        offersPanel.setOpaque(false);
        for (int i = 0; i < SLOT_COUNT; i++) {
            offersPanel.add(createOfferButton(i));
        }
        add(offersPanel, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(8, 8));
        footer.setOpaque(false);
        JPanel accountPanel = new JPanel();
        accountPanel.setOpaque(false);
        accountPanel.setLayout(new BoxLayout(accountPanel, BoxLayout.Y_AXIS));
        currencyLabel = new JLabel();
        styleLabel(currencyLabel, 18, Font.BOLD);
        inventoryLabel = new JLabel();
        styleLabel(inventoryLabel, 14, Font.PLAIN);
        accountPanel.add(currencyLabel);
        accountPanel.add(inventoryLabel);
        footer.add(accountPanel, BorderLayout.WEST);

        continueButton = new JButton();
        continueButton.setFont(SHOP_FONT.deriveFont(Font.BOLD));
        continueButton.setForeground(SHOP_TEXT_COLOR);
        continueButton.setContentAreaFilled(false);
        continueButton.setOpaque(false);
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
            offerButtons[i].setEnabled(true);
            offerButtons[i].repaint();
        }

        updateAccountDisplay();
    }

    private JButton createOfferButton(int slotIndex) {
        JButton offerButton = new JButton() {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                ShopItem item = offeredItems[slotIndex];
                Image image = item == null ? null : loadItemImage(item);
                if (image != null) {
                    g2.drawImage(image, 0, 0, getWidth(), getHeight(), this);
                } else {
                    g2.setColor(new Color(32, 32, 32, 220));
                    g2.fillRect(0, 0, getWidth(), getHeight());
                }

                int bandHeight = Math.max(88, getHeight() / 4);
                g2.setColor(new Color(0, 0, 0, 170));
                g2.fillRect(0, getHeight() - bandHeight, getWidth(), bandHeight);
                g2.setFont(new Font("Georgia", Font.BOLD, 19));
                g2.setColor(SHOP_TEXT_COLOR);

                String itemName = item == null ? "Item" : item.getDisplayName();
                FontMetrics metrics = g2.getFontMetrics();
                int nameX = Math.max(8, (getWidth() - metrics.stringWidth(itemName)) / 2);
                int baseline = getHeight() - bandHeight + 30;
                g2.drawString(itemName, nameX, baseline);

                g2.setFont(new Font("Georgia", Font.PLAIN, 15));
                String priceText = purchased[slotIndex]
                        ? "Purchased"
                        : "Cost: " + offerCosts[slotIndex] + " currency";
                metrics = g2.getFontMetrics();
                int priceX = Math.max(8, (getWidth() - metrics.stringWidth(priceText)) / 2);
                g2.drawString(priceText, priceX, baseline + 27);
                g2.dispose();
            }
        };

        offerButton.setPreferredSize(new Dimension(OFFER_IMAGE_WIDTH, OFFER_IMAGE_HEIGHT));
        offerButton.setMinimumSize(new Dimension(OFFER_IMAGE_WIDTH, OFFER_IMAGE_HEIGHT));
        offerButton.setContentAreaFilled(false);
        offerButton.setBorderPainted(false);
        offerButton.setFocusPainted(false);
        offerButton.setOpaque(false);
        offerButton.setToolTipText("Purchase this item");
        offerButton.addActionListener(event -> purchaseOffer(slotIndex));
        offerButtons[slotIndex] = offerButton;
        return offerButton;
    }

    private Image loadItemImage(ShopItem item) {
        URL imageURL = getClass().getClassLoader().getResource(itemImagePath(item));
        if (imageURL == null) {
            return null;
        }
        return new ImageIcon(imageURL).getImage();
    }

    private String itemImagePath(ShopItem item) {
        return switch (item) {
            case ITEM_1 -> "handswap.png";
            case ITEM_2 -> "stickyhand.png";
            case ITEM_3 -> "knife.png";
            case ITEM_4 -> "toygun.png";
            case ITEM_5 -> "magicwand.png";
            case ITEM_6 -> "peek.png";
        };
    }

    private Image loadBackgroundImage(String fileName) {
        URL imageURL = getClass().getClassLoader().getResource(fileName);
        return imageURL == null ? null : new ImageIcon(imageURL).getImage();
    }

    private void purchaseOffer(int slotIndex) {
        if (purchased[slotIndex]) {
            return;
        }

        if (!runSession.purchaseItem(offeredItems[slotIndex], offerCosts[slotIndex])) {
            JOptionPane.showMessageDialog(this,
                    "You do not have enough currency for "
                            + offeredItems[slotIndex].getDisplayName() + ".",
                    "Not Enough Currency",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        purchased[slotIndex] = true;
        offerButtons[slotIndex].setEnabled(false);
        offerButtons[slotIndex].repaint();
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

    private void styleLabel(JLabel label, int size, int style) {
        label.setForeground(SHOP_TEXT_COLOR);
        label.setFont(new Font("Georgia", style, size));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (backgroundImage != null) {
            graphics.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }
}
