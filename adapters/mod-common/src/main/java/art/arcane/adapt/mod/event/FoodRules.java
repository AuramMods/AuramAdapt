package art.arcane.adapt.mod.event;

/** How a food level change event turns back into the nutrition vanilla adds. */
public final class FoodRules {
    private FoodRules() {
    }

    /**
     * The nutrition to add after handlers saw the clamped food level. When no handler changed that level, vanilla's
     * nutrition is kept, so a meal near full hunger still grants its whole saturation.
     */
    public static int nutrition(int current, int nutrition, int offered, int chosen) {
        return chosen == offered ? nutrition : chosen - current;
    }
}
