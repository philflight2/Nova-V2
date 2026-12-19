package dev.nova.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** All 2D drawing goes through here. If GuiGraphics was renamed again, fix only this file. */
public final class Draw {
    public static GuiGraphicsExtractor g;
    public static void rect(int x, int y, int w, int h, int argb) { g.fill(x, y, x + w, y + h, argb); }
    public static void text(String s, int x, int y, int argb) { g.text(Minecraft.getInstance().font, s, x, y, argb, false); }
    public static int width(String s) { return Minecraft.getInstance().font.width(s); }
    public static void scissorOn(int x, int y, int w, int h) { g.enableScissor(x, y, x + w, y + h); }
    public static void scissorOff() { g.disableScissor(); }
    public static int lerp(int a, int b, float t) {
        int r = 0;
        for (int s = 24; s >= 0; s -= 8) r |= ((int) (((a >> s) & 255) * (1 - t) + ((b >> s) & 255) * t)) << s;
        return r;
    }
}
