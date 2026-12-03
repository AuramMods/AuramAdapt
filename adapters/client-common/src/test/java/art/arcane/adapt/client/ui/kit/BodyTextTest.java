package art.arcane.adapt.client.ui.kit;

import art.arcane.adapt.api.client.AdaptClientApi;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BodyTextTest {
    @Test
    void optionalScaleAppliesToMeasurementAndPainting() {
        KitDraw draw = new KitDraw();
        String text = "abcdefgh";
        double previous = AdaptClientApi.bookBodyTextScale();
        try {
            AdaptClientApi.bookBodyTextScale(0.8);
            Label guide = new Label("guide", text).setWrap(true).bodyText();
            Label other = new Label("other", text).setWrap(true);
            TextBox description = new TextBox("description", text).bodyText();
            assertEquals(8, guide.preferredHeight(40, draw));
            assertEquals(18, other.preferredHeight(40, draw));
            assertEquals(8, description.textHeight(40, draw));
            assertEquals(8, BodyText.draw(draw, text, 10, 20, 40, -1, false, 0.8));
            assertEquals(List.of("pushPose", "translate 10.0,20.0", "scale 0.8,0.8", "wrapped 0,0 50 " + text, "popPose"),
                    draw.calls());
            assertThrows(IllegalArgumentException.class, () -> AdaptClientApi.bookBodyTextScale(Double.NaN));
        } finally {
            AdaptClientApi.bookBodyTextScale(previous);
        }
    }
}
