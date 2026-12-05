package org.example;

/** Identifiers for the eight placeholder items currently available to the shop. */
public enum ShopItem {
    ITEM_1("Item 1"),
    ITEM_2("Item 2"),
    ITEM_3("Item 3"),
    ITEM_4("Item 4"),
    ITEM_5("Item 5"),
    ITEM_6("Item 6"),
    ITEM_7("Item 7"),
    ITEM_8("Item 8");

    private final String displayName;

    ShopItem(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
