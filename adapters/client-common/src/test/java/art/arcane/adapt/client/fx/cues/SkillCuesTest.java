package art.arcane.adapt.client.fx.cues;

import art.arcane.adapt.api.fx.FxPresets;
import art.arcane.adapt.client.fx.CueRuntime;
import art.arcane.adapt.platform.value.Id;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SkillCuesTest {
    @Test
    void progressionAndSurfaceCuesHaveNoRendererEvenAfterReload() {
        SkillCues.registerAll();
        CueRuntime.reload();
        for (Id cue : FxPresets.PROGRESS_CUES) {
            assertSilent(cue);
        }
        for (String path : List.of("look/wave", "look/aura_beam", "look/glyphs", "look/flames", "field/edge",
                "discovery/drawn_line", "chronos/field_lattice", "chronos/stasis_shell")) {
            assertSilent(Id.adapt(path));
        }
        assertTrue(CueRuntime.known(Id.adapt("discovery/discovery_find")));
        assertTrue(CueRuntime.known(Id.adapt("discovery/inked_heart")));
    }

    private static void assertSilent(Id cue) {
        assertTrue(CueRuntime.coded(cue), cue.toString());
        assertFalse(CueRuntime.known(cue), cue.toString());
    }
}
