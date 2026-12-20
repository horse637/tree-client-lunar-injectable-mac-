package me.horse.setting;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.concurrent.ThreadLocalRandom;

public class RangeSetting extends Setting<double[]> {
    private final double min;
    private final double max;
    private final double step;
    private String unit = "";

    public RangeSetting(String name, double low, double high, double min, double max, double step) {
        super(name, new double[]{low, high});
        this.min = min;
        this.max = max;
        this.step = step;
    }

    public RangeSetting unit(String unit) {
        this.unit = unit;
        return this;
    }

    @Override
    public void set(double[] value) {
        double low = round(value[0]);
        double high = round(value[1]);
        super.set(new double[]{Math.min(low, high), Math.max(low, high)});
    }

    public void setLow(double low) {
        super.set(new double[]{Math.min(round(low), value[1]), value[1]});
    }

    public void setHigh(double high) {
        super.set(new double[]{value[0], Math.max(round(high), value[0])});
    }

    public double getLow() {
        return value[0];
    }

    public double getHigh() {
        return value[1];
    }

    public double random() {
        return value[1] <= value[0] ? value[0] : ThreadLocalRandom.current().nextDouble(value[0], value[1]);
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    public String format() {
        String low = NumberSetting.format(value[0], step);
        String high = NumberSetting.format(value[1], step);
        return (low.equals(high) ? low : low + " \u2013 " + high) + unit;
    }

    private double round(double v) {
        double clamped = Math.max(min, Math.min(max, v));
        return step > 0 ? Math.round(clamped / step) * step : clamped;
    }

    @Override
    public JsonElement toJson() {
        JsonArray array = new JsonArray();
        array.add(new JsonPrimitive(value[0]));
        array.add(new JsonPrimitive(value[1]));
        return array;
    }

    @Override
    public void fromJson(JsonElement json) {
        JsonArray array = json.getAsJsonArray();
        set(new double[]{array.get(0).getAsDouble(), array.get(1).getAsDouble()});
    }
}
