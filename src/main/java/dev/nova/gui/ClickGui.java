package dev.nova.gui;

import dev.nova.Config;
import dev.nova.module.Module;
import dev.nova.module.ModuleManager;
import dev.nova.setting.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import java.util.*;
import java.util.function.DoubleConsumer;

public class ClickGui extends Screen {
    // ---- theme -------------------------------------------------------
    static final int BG = 0xE6101018, HEADER = 0xFF1A1A2E, ROW = 0xFF161622, ROW_HOVER = 0xFF1F1F30,
            ACCENT = 0xFF8B5CF6, ACCENT2 = 0xFF38BDF8, TEXT = 0xFFE5E7EB, DIM = 0xFF8B8FA3, TRACK = 0xFF2A2A40;
    static final int W = 130, HEAD_H = 20, MOD_H = 16, SET_H = 14;

    private static final Map<Module.Category, int[]> POS = new EnumMap<>(Module.Category.class);
    private Module.Category dragging; private int dragOx, dragOy;
    private TextSetting editing;
    private DoubleConsumer slider; private int sliderX, sliderW;

    public ClickGui() {
        super(Component.literal("Nova"));
        int x = 20;
        for (Module.Category c : Module.Category.values()) POS.computeIfAbsent(c, k -> new int[]{0, 20}); 
        for (Module.Category c : Module.Category.values()) { int[] p = POS.get(c); if (p[0] == 0) p[0] = x; x += W + 12; }
    }

    // Row hit-testing is shared between render and click by walking the same layout.
    private interface RowVisitor { boolean row(int x, int y, int h, Object what, Module owner); }

    private void walk(RowVisitor v) {
        for (Module.Category c : Module.Category.values()) {
            int[] p = POS.get(c);
            int y = p[1] + HEAD_H;
            for (Module m : ModuleManager.in(c)) {
                if (v.row(p[0], y, MOD_H, m, m)) return;
                y += MOD_H;
                if (m.expanded) for (Setting<?> s : m.settings) {
                    if (s instanceof ColorSetting cs) {
                        for (int i = 0; i < 3; i++) { if (v.row(p[0], y, SET_H, new Object[]{cs, i}, m)) return; y += SET_H; }
                    } else { if (v.row(p[0], y, SET_H, s, m)) return; y += SET_H; }
                }
            }
        }
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        Draw.g = g;
        g.fill(0, 0, width, height, 0x66000000);
        for (Module.Category c : Module.Category.values()) {
            int[] p = POS.get(c);
            int h = HEAD_H;
            for (Module m : ModuleManager.in(c)) { h += MOD_H; if (m.expanded) for (Setting<?> s : m.settings) h += (s instanceof ColorSetting ? 3 : 1) * SET_H; }
            Draw.rect(p[0] - 1, p[1] - 1, W + 2, h + 2, 0xFF000000 | ACCENT & 0xFFFFFF);
            Draw.rect(p[0], p[1], W, h, BG);
            Draw.rect(p[0], p[1], W, HEAD_H, HEADER);
            Draw.rect(p[0], p[1] + HEAD_H - 2, W, 2, ACCENT);
            Draw.text(c.name().charAt(0) + c.name().substring(1).toLowerCase(), p[0] + 6, p[1] + 6, TEXT);
        }
        walk((x, y, h, what, owner) -> {
            boolean hover = mx >= x && mx < x + W && my >= y && my < y + h;
            Draw.rect(x, y, W, h, hover ? ROW_HOVER : ROW);
            if (what instanceof Module m) {
                if (m.enabled) { Draw.rect(x, y, 2, h, ACCENT); Draw.rect(x + 2, y, W - 2, h, 0x228B5CF6); }
                Draw.text(m.name, x + 7, y + 4, m.enabled ? TEXT : DIM);
                Draw.text(m.expanded ? "-" : "+", x + W - 10, y + 4, DIM);
            } else if (what instanceof Object[] a) {
                ColorSetting cs = (ColorSetting) a[0]; int i = (int) a[1];
                String[] n = {"Hue", "Sat", "Bright"}; float[] v = {cs.h, cs.s, cs.b};
                bar(x, y, h, n[i], v[i], 0xFF000000 | cs.rgb(), "");
                if (i == 0) Draw.rect(x + W - 10, y + 2, 7, 7, 0xFF000000 | cs.rgb());
            } else if (what instanceof BoolSetting b) {
                Draw.text(b.name, x + 7, y + 3, TEXT);
                Draw.rect(x + W - 18, y + 3, 10, 8, b.value ? ACCENT : TRACK);
            } else if (what instanceof TextSetting ts) {
                boolean ed = ts == editing;
                Draw.rect(x + 4, y + 2, W - 8, h - 4, ed ? 0xFF2A2A48 : TRACK);
                String shown = ts.value + (ed && (System.currentTimeMillis() / 500) % 2 == 0 ? "_" : "");
                while (shown.length() > 1 && Draw.width(shown) > W - 16) shown = shown.substring(1);
                Draw.text(ts.value.isEmpty() && !ed ? ts.name : shown, x + 7, y + 3, ts.value.isEmpty() && !ed ? DIM : TEXT);
            } else if (what instanceof ModeSetting ms) {
                Draw.text(ms.name, x + 7, y + 3, TEXT);
                Draw.text(ms.value, x + W - 7 - Draw.width(ms.value), y + 3, ACCENT2);
            } else if (what instanceof NumSetting ns) {
                bar(x, y, h, ns.name, (float) ((ns.value - ns.min) / (ns.max - ns.min)), ACCENT,
                        ns.step >= 1 ? String.valueOf(ns.i()) : String.format("%.2f", ns.value));
            }
            return false;
        });
        super.extractRenderState(g, mx, my, delta);
    }

    private void bar(int x, int y, int h, String name, float frac, int color, String val) {
        Draw.rect(x + 4, y + h - 4, W - 8, 2, TRACK);
        Draw.rect(x + 4, y + h - 4, (int) ((W - 8) * Math.max(0, Math.min(1, frac))), 2, color);
        Draw.text(name, x + 7, y + 1, TEXT);
        if (!val.isEmpty()) Draw.text(val, x + W - 7 - Draw.width(val), y + 1, DIM);
    }

    @Override public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
        double mx = e.x(), my = e.y(); int btn = e.button();
        for (Module.Category c : Module.Category.values()) {
            int[] p = POS.get(c);
            if (btn == 0 && mx >= p[0] && mx < p[0] + W && my >= p[1] && my < p[1] + HEAD_H) {
                dragging = c; dragOx = (int) mx - p[0]; dragOy = (int) my - p[1]; return true;
            }
        }
        boolean[] handled = {false};
        editing = null; // clicking anywhere unfocuses; re-focused below if a text row is hit
        walk((x, y, h, what, owner) -> {
            if (!(mx >= x && mx < x + W && my >= y && my < y + h)) return false;
            handled[0] = true;
            if (what instanceof Module m) { if (btn == 0) m.toggle(); else if (btn == 1) m.expanded = !m.expanded; }
            else if (what instanceof BoolSetting b) b.value = !b.value;
            else if (what instanceof ModeSetting ms) ms.next();
            else if (what instanceof TextSetting ts) editing = ts;
            else if (what instanceof NumSetting ns) startSlider(x, f -> ns.set(ns.min + f * (ns.max - ns.min)), mx);
            else if (what instanceof Object[] a) {
                ColorSetting cs = (ColorSetting) a[0]; int i = (int) a[1];
                startSlider(x, f -> { if (i == 0) cs.h = (float) f; else if (i == 1) cs.s = (float) f; else cs.b = (float) f; }, mx);
            }
            return true;
        });
        return handled[0] || super.mouseClicked(e, dbl);
    }

    private void startSlider(int x, DoubleConsumer c, double mx) {
        slider = c; sliderX = x + 4; sliderW = W - 8; apply(mx);
    }
    private void apply(double mx) { slider.accept(Math.max(0, Math.min(1, (mx - sliderX) / sliderW))); }

    @Override public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        if (slider != null) { apply(e.x()); return true; }
        if (dragging != null) { int[] p = POS.get(dragging); p[0] = (int) e.x() - dragOx; p[1] = (int) e.y() - dragOy; return true; }
        return super.mouseDragged(e, dx, dy);
    }

    @Override public boolean mouseReleased(MouseButtonEvent e) { slider = null; dragging = null; return super.mouseReleased(e); }

    @Override public boolean charTyped(CharacterEvent e) {
        if (editing != null) {
            String ch = new String(Character.toChars(e.codepoint()));
            if (!Character.isISOControl(e.codepoint()) && editing.value.length() < editing.maxLen) editing.value += ch;
            return true;
        }
        return super.charTyped(e);
    }

    @Override public boolean keyPressed(KeyEvent e) {
        if (editing != null) {
            int k = e.key();
            if (k == org.lwjgl.glfw.GLFW.GLFW_KEY_BACKSPACE && !editing.value.isEmpty())
                editing.value = editing.value.substring(0, editing.value.length() - 1);
            else if (k == org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER || k == org.lwjgl.glfw.GLFW.GLFW_KEY_KP_ENTER || k == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE)
                editing = null;
            return true; // swallow keys (incl. Right Shift) while typing
        }
        if (e.key() == org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT_SHIFT) { onClose(); return true; }
        return super.keyPressed(e);
    }

    @Override public void onClose() { Config.save(); super.onClose(); }
    @Override public boolean isPauseScreen() { return false; }
}
