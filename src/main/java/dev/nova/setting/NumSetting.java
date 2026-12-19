package dev.nova.setting;

import com.google.gson.*;

public class NumSetting extends Setting<Double> {
    public final double min, max, step;
    public NumSetting(String n, double d, double min, double max, double step) { super(n, d); this.min = min; this.max = max; this.step = step; }
    public void set(double v) {
        v = Math.max(min, Math.min(max, v));
        value = Math.round(v / step) * step;
    }
    public float f() { return value.floatValue(); }
    public int i() { return (int) Math.round(value); }
    public JsonElement save() { return new JsonPrimitive(value); }
    public void load(JsonElement e) { set(e.getAsDouble()); }
}
