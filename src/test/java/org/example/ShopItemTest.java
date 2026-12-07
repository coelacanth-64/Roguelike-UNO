
package org.example;

import org.junit.Test;

import static org.junit.Assert.*;

public class ShopItemTest {

    @Test
    public void testEnumContainsSixItems() {
        assertEquals(6, ShopItem.values().length);
    }

    @Test
    public void testHandSwapDisplayName() {
        assertEquals("Hand Swap", ShopItem.ITEM_1.getDisplayName());
    }

    @Test
    public void testStickyHandDisplayName() {
        assertEquals("Sticky Hand", ShopItem.ITEM_2.getDisplayName());
    }

    @Test
    public void testKnifeDisplayName() {
        assertEquals("Knife", ShopItem.ITEM_3.getDisplayName());
    }

    @Test
    public void testGunDisplayName() {
        assertEquals("Gun", ShopItem.ITEM_4.getDisplayName());
    }

    @Test
    public void testMagicTrickDisplayName() {
        assertEquals("Magic Trick", ShopItem.ITEM_5.getDisplayName());
    }

    @Test
    public void testPeekDisplayName() {
        assertEquals("Peek", ShopItem.ITEM_6.getDisplayName());
    }

    @Test
    public void testEnumValuesAreInCorrectOrder() {
        ShopItem[] items = ShopItem.values();

        assertEquals(ShopItem.ITEM_1, items[0]);
        assertEquals(ShopItem.ITEM_2, items[1]);
        assertEquals(ShopItem.ITEM_3, items[2]);
        assertEquals(ShopItem.ITEM_4, items[3]);
        assertEquals(ShopItem.ITEM_5, items[4]);
        assertEquals(ShopItem.ITEM_6, items[5]);
    }

    @Test
    public void testValueOfHandSwap() {
        assertEquals(ShopItem.ITEM_1, ShopItem.valueOf("ITEM_1"));
    }

    @Test
    public void testValueOfPeek() {
        assertEquals(ShopItem.ITEM_6, ShopItem.valueOf("ITEM_6"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOfInvalidItem() {
        ShopItem.valueOf("INVALID_ITEM");
    }

    @Test
    public void testDisplayNamesAreNotNull() {
        for (ShopItem item : ShopItem.values()) {
            assertNotNull(item.getDisplayName());
        }
    }

    @Test
    public void testDisplayNamesAreNotEmpty() {
        for (ShopItem item : ShopItem.values()) {
            assertFalse(item.getDisplayName().isEmpty());
        }
    }
}