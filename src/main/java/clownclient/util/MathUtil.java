package clownclient.util;

/** Port of VzJASDNv (+ general helpers). */
public final class MathUtil {
    private MathUtil() {}

    public static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public static float getAngleDifference(float a, float b) {
        float diff = (a - b) % 360.0f;
        if (diff > 180.0f) diff -= 360.0f;
        if (diff < -180.0f) diff += 360.0f;
        return diff;
    }

    public static double getMiddle(double a, double b) { return (a + b) / 2.0; }
    public static double getMiddleDouble(double a, double b) { return (a + b) / 2.0; }

    public static int randomInt(int min, int max) {
        if (max <= min) return min;
        return min + (int) (Math.random() * (max - min + 1));
    }

    public static double randomDouble(double min, double max) {
        return min + Math.random() * (max - min);
    }
}
