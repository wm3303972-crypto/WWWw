package dev.nxy.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.nxy.client.manager.ConfigManager;

public class ColorSetting extends Setting<Integer> {
    public float h, s, b;

    public ColorSetting(String name, int rgb) {
        super(name, rgb & 0xFFFFFF);
        sync();
    }

    private void sync() {
        float[] hsb = rgbToHsb(value);
        h = hsb[0]; s = hsb[1]; b = hsb[2];
    }

    @Override public void set(Integer v) {
        value = v & 0xFFFFFF;
        sync();
        ConfigManager.dirty();
    }

    public void setHsb(float h, float s, float b) {
        this.h = h; this.s = s; this.b = b;
        value = hsbToRgb(h, s, b);
        ConfigManager.dirty();
    }

    public int rgb() { return value; }
    public int argb() { return 0xFF000000 | value; }

    @Override public JsonElement save() { return new JsonPrimitive(value); }
    @Override public void load(JsonElement e) { value = e.getAsInt() & 0xFFFFFF; sync(); }

    public static int hsbToRgb(float h, float s, float v) {
        float hh = (h - (float) Math.floor(h)) * 6f;
        int i = (int) hh;
        float f = hh - i, p = v * (1 - s), q = v * (1 - s * f), t = v * (1 - s * (1 - f));
        float[][] t6 = {{v, t, p}, {q, v, p}, {p, v, t}, {p, q, v}, {t, p, v}, {v, p, q}};
        float[] c = t6[i % 6];
        return ((int) (c[0] * 255 + .5f) << 16) | ((int) (c[1] * 255 + .5f) << 8) | (int) (c[2] * 255 + .5f);
    }

    public static float[] rgbToHsb(int rgb) {
        float r = ((rgb >> 16) & 255) / 255f, g = ((rgb >> 8) & 255) / 255f, b = (rgb & 255) / 255f;
        float max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b)), d = max - min;
        float h = 0;
        if (d > 0) {
            if (max == r) h = ((g - b) / d) % 6f;
            else if (max == g) h = (b - r) / d + 2f;
            else h = (r - g) / d + 4f;
            h /= 6f;
            if (h < 0) h += 1f;
        }
        return new float[]{h, max == 0 ? 0 : d / max, max};
    }
}
