package clownclient.util;

import java.awt.Color;

/** Port of YajdaYf/PzkfajfY rainbow helpers. Original called rainbow() up to 3x per draw (hue jitter) - callers should cache. */
public final class ColorUtil {
    private ColorUtil() {}

    public static Color rainbow() {
        float hue = (System.nanoTime() + 999999999999L) / 1.0E10f % 1.0f;
        return Color.getHSBColor(hue, 1.0f, 1.0f);
    }

    public static int rainbowRgb() { return rainbow().getRGB(); }

    public static Color fromSettings(int r, int g, int b, int a) {
        return new Color(clamp(r), clamp(g), clamp(b), clamp(a));
    }

    private static int clamp(int v) { return Math.max(0, Math.min(255, v)); }
}
