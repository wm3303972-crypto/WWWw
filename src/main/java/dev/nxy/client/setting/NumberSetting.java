package dev.nxy.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class NumberSetting extends Setting<Double> {
    public final double min, max, step;

    public NumberSetting(String name, double def, double min, double max, double step) {
        super(name, def);
        this.min = min; this.max = max; this.step = step;
    }

    private double clamp(double v) { return Math.max(min, Math.min(max, v)); }
    @Override public void set(Double v) { super.set(clamp(v)); }
    public double d() { return value; }
    public float f() { return value.floatValue(); }
    public int i() { return (int) Math.round(value); }
    @Override public JsonElement save() { return new JsonPrimitive(value); }
    @Override public void load(JsonElement e) { value = clamp(e.getAsDouble()); }
}
