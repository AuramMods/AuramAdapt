package art.arcane.adapt.client.ui.kit;

import art.arcane.adapt.client.ui.UiDraw;
import org.jetbrains.annotations.ApiStatus;

/** Applies one scale to both the book text's wrapped layout and its drawing. */
@ApiStatus.Internal
public final class BodyText {
    private BodyText() {
    }

    public static int height(UiDraw draw, String text, int width, double scale) {
        if (scale == 1.0) return draw.wrappedHeight(text, width);
        return scaledHeight(draw.wrappedHeight(text, wrapWidth(width, scale)), scale);
    }

    public static int draw(UiDraw draw, String text, int x, int y, int width, int color, boolean shadow, double scale) {
        if (scale == 1.0) return draw.wrappedText(text, x, y, width, color, shadow);
        draw.pushPose();
        try {
            draw.translate(x, y);
            draw.scale((float) scale, (float) scale);
            return scaledHeight(draw.wrappedText(text, 0, 0, wrapWidth(width, scale), color, shadow), scale);
        } finally {
            draw.popPose();
        }
    }

    private static int wrapWidth(int width, double scale) {
        return Math.max(1, (int) (width / scale));
    }

    private static int scaledHeight(int height, double scale) {
        return (int) Math.ceil(height * scale);
    }
}
