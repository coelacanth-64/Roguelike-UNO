package org.example;

/** Identifiers for the six power-ups available in the shop. */
public enum ShopItem {
    ITEM_1("Hand Swap"),
    ITEM_2("Sticky Hand"),
    ITEM_3("Knife"),
    ITEM_4("Gun"),
    ITEM_5("Magic Trick"),
    ITEM_6("Peek");

    private final String displayName;

    ShopItem(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
