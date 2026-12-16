package clownclient.setting;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Port of KakfYFAJ(name, default, step, min, max). Fixes vs original:
 *  - setValue now clamps to min AND max (original clamped only min).
 *  - step is guarded against 0 callers via max(step,epsilon) checks in GUI. */
public class NumberSetting {
    private final String name;
    private double value;
    private final double step;
    private final double min;
    private final double max;

    public NumberSetting(String name, double def, double step, double min, double max) {
        this.name = name;
        this.value = def;
        this.step = step;
        this.min = min;
        this.max = max;
    }

    public String getName() { return name; }
    public double getMin() { return min; }
    public double getMax() { return max; }
    public double getStep() { return step; }

    public double getValue() {
        return new BigDecimal(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    public void setValue(double v) {
        this.value = Math.max(min, Math.min(max, v));
    }

    public void increase() {
        if (getValue() < max) this.value += step;
        if (this.value > max) this.value = max;
    }

    public void decrease() {
        if (getValue() > min) this.value -= step;
        if (this.value < min) this.value = min;
    }
}
