package art.arcane.adapt.forge.client;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DiscoveryPulseTest {
    @ParameterizedTest
    @CsvSource({"-1,0", "0,3", "299999999,3", "300000000,2", "599999999,2", "600000000,1", "899999999,1", "900000000,0"})
    void fadesFromThreeToZero(long ageNanos, int lightLevel) {
        assertEquals(lightLevel, DiscoveryPulse.level(ageNanos));
    }
}
