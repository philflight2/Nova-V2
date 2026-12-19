package dev.nova;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import java.lang.reflect.*;

/** Screen access moved between Minecraft versions; look it up by name so a rename can't break compilation. */
public final class Compat {
    private static Object[] holders(Minecraft mc) {
        Object gui = null;
        try { Field f = Minecraft.class.getDeclaredField("gui"); f.setAccessible(true); gui = f.get(mc); } catch (Throwable ignored) {}
        return new Object[]{mc, gui};
    }

    public static Screen screen(Minecraft mc) {
        for (Object h : holders(mc)) {
            if (h == null) continue;
            for (Class<?> c = h.getClass(); c != null; c = c.getSuperclass()) {
                try { Field f = c.getDeclaredField("screen"); f.setAccessible(true); return (Screen) f.get(h); } catch (Throwable ignored) {}
                for (String n : new String[]{"screen", "getScreen"})
                    try { Method m = c.getDeclaredMethod(n); m.setAccessible(true); return (Screen) m.invoke(h); } catch (Throwable ignored) {}
            }
        }
        return null;
    }

    public static void setScreen(Minecraft mc, Screen s) {
        for (Object h : holders(mc)) {
            if (h == null) continue;
            for (Class<?> c = h.getClass(); c != null; c = c.getSuperclass())
                for (Method m : c.getDeclaredMethods())
                    if (m.getName().equals("setScreen") && m.getParameterCount() == 1 && m.getParameterTypes()[0].isAssignableFrom(s.getClass()))
                        try { m.setAccessible(true); m.invoke(h, s); return; } catch (Throwable ignored) {}
        }
        throw new IllegalStateException("Nova: could not find setScreen");
    }
}
