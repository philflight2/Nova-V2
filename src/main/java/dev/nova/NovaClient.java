package dev.nova;

import dev.nova.gui.ClickGui;
import dev.nova.module.*;
import dev.nova.module.Module;
import dev.nova.render.EspRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

public class NovaClient implements ClientModInitializer {
    public static final int GUI_KEY = GLFW.GLFW_KEY_RIGHT_SHIFT;
    private boolean guiKeyDown;
    private final boolean[] keyDown = new boolean[ModuleManager.MODULES.size()];

    @Override public void onInitializeClient() {
        Config.load();
        EspRenderer.init();

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            boolean g = InputConstants.isKeyDown(mc.getWindow(), GUI_KEY);
            if (g && !guiKeyDown && Compat.screen(mc) == null && mc.level != null) Compat.setScreen(mc, new ClickGui());
            guiKeyDown = g;

            for (int i = 0; i < ModuleManager.MODULES.size(); i++) {
                Module m = ModuleManager.MODULES.get(i);
                if (m.key != 0 && Compat.screen(mc) == null) {
                    boolean d = InputConstants.isKeyDown(mc.getWindow(), m.key);
                    if (d && !keyDown[i]) m.toggle();
                    keyDown[i] = d;
                }
                if (m.enabled) m.onTick(mc);
            }
        });

        ClientPlayConnectionEvents.DISCONNECT.register((h, mc) -> {
            Freecam.INSTANCE.setEnabled(false);
            ModuleManager.get(AutoRTP.class).setEnabled(false);
            Config.save();
        });
    }
}
