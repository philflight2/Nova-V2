package dev.nova.module;

import dev.nova.setting.Setting;
import net.minecraft.client.Minecraft;
import java.util.*;

public abstract class Module {
    public enum Category { RENDER, MOVEMENT, MISC }

    public final String name, description;
    public final Category category;
    public boolean enabled, expanded;
    public int key = 0; // GLFW key, 0 = none
    public final List<Setting<?>> settings = new ArrayList<>();

    protected Module(String name, String description, Category category) {
        this.name = name; this.description = description; this.category = category;
    }
    protected <S extends Setting<?>> S add(S s) { settings.add(s); return s; }

    public void toggle() { setEnabled(!enabled); }
    public void setEnabled(boolean e) {
        if (e == enabled) return;
        enabled = e;
        if (e) onEnable(); else onDisable();
    }
    protected void onEnable() {}
    protected void onDisable() {}
    public void onTick(Minecraft mc) {}
}
