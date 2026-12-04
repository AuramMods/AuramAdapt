package art.arcane.adapt.forge.client;

final class DiscoveryPulse {
    private static final long STEP_NANOS = 300_000_000L;

    private DiscoveryPulse() {
    }

    static int level(long ageNanos) {
        return ageNanos < 0 || ageNanos >= 3 * STEP_NANOS ? 0 : 3 - (int) (ageNanos / STEP_NANOS);
    }
}
