
package org.example;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;

@RunWith(Suite.class)
@Suite.SuiteClasses({
        MainTest.class,
        GameResultTest.class,
        PlayResultTest.class,
        PlayerTest.class,
        RunSessionTest.class,
        ShopItemTest.class,
        GameGUITest.class,
        StorePanelTest.class
})

public class RoguelikeUnoTestSuite {
    // Runs all test classes listed above.
}