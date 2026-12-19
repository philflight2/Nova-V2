package dev.nova.setting;

import com.google.gson.*;
import java.awt.Color;

/** HSB color. Rendered in the GUI as three sliders. */
public class ColorSetting extends Setting<Integer> {
    public float h, s, b;
    public ColorSetting(String n, int rgb) {
        super(n, rgb);
        float[] hsb = Color.RGBtoHSB(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, null);
        h = hsb[0]; s = hsb[1]; b = hsb[2];
    }
    public int rgb() { return Color.HSBtoRGB(h, s, b) & 0xFFFFFF; }
    public int argb(int alpha) { return (Math.max(0, Math.min(255, alpha)) << 24) | rgb(); }
    public JsonElement save() { JsonArray a = new JsonArray(); a.add(h); a.add(s); a.add(b); return a; }
    public void load(JsonElement e) { JsonArray a = e.getAsJsonArray(); h = a.get(0).getAsFloat(); s = a.get(1).getAsFloat(); b = a.get(2).getAsFloat(); }
}
