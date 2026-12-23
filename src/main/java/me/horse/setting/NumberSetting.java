package me.horse.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class NumberSetting extends Setting<Double> {
    private final double min;
    private final double max;
    private final double step;
    private String unit = "";

    public NumberSetting(String name, double value, double min, double max, double step) {
        super(name, value);
        this.min = min;
        this.max = max;
        this.step = step;
    }

    @Override
    public void set(Double value) {
        double clamped = Math.max(min, Math.min(max, value));
        super.set(step > 0 ? Math.round(clamped / step) * step : clamped);
    }

    public NumberSetting unit(String unit) {
        this.unit = unit;
        return this;
    }

    public String format() {
        return format(get(), step) + unit;
    }

    public static String format(double value, double step) {
        int decimals = step > 0 ? Math.max(0, BigDecimal.valueOf(step).stripTrailingZeros().scale()) : 2;
        return BigDecimal.valueOf(value).setScale(decimals, RoundingMode.HALF_UP).toPlainString();
    }

    public double getDouble() {
        return get();
    }

    public float getFloat() {
        return get().floatValue();
    }

    public int getInt() {
        return get().intValue();
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    public double getStep() {
        return step;
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(get());
    }

    @Override
    public void fromJson(JsonElement json) {
        set(json.getAsDouble());
    }
}
