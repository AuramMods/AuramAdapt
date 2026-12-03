package art.arcane.adapt.mod.event;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FoodRulesTest {
    @Test
    void anUnchangedLevelKeepsTheWholeMealNearFullHunger() {
        assertEquals(8, FoodRules.nutrition(19, 8, 20, 20));
        assertEquals(8, FoodRules.nutrition(20, 8, 20, 20));
    }

    @Test
    void anUnchangedLevelKeepsNormalNutrition() {
        assertEquals(8, FoodRules.nutrition(10, 8, 18, 18));
    }

    @Test
    void aHandlerChangeStillDecides() {
        assertEquals(2, FoodRules.nutrition(17, 8, 20, 19));
        assertEquals(0, FoodRules.nutrition(19, 8, 20, 19));
        assertEquals(-3, FoodRules.nutrition(10, 8, 18, 7));
    }
}
