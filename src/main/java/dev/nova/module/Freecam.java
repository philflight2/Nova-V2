package dev.nova.module;

import dev.nova.setting.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public class Freecam extends Module {
    public static Freecam INSTANCE;
    public final NumSetting speed = add(new NumSetting("Speed", 1.0, 0.1, 5, 0.1));
    public final NumSetting vSpeed = add(new NumSetting("Vertical Speed", 0.8, 0.1, 5, 0.1));
    public final BoolSetting sprintBoost = add(new BoolSetting("Sprint Boost", true));

    public Vec3 pos = Vec3.ZERO;

    public Freecam() {
        super("Freecam", "Detach the camera and fly around.", Category.MOVEMENT);
        INSTANCE = this;
        key = org.lwjgl.glfw.GLFW.GLFW_KEY_F6;
    }

    @Override protected void onEnable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) { enabled = false; return; }
        pos = mc.player.getEyePosition();
    }

    @Override public void onTick(Minecraft mc) {
        if (mc.player == null || dev.nova.Compat.screen(mc) != null) return;
        var o = mc.options;
        double f = (o.keyUp.isDown() ? 1 : 0) - (o.keyDown.isDown() ? 1 : 0);
        double s = (o.keyLeft.isDown() ? 1 : 0) - (o.keyRight.isDown() ? 1 : 0);
        double v = (o.keyJump.isDown() ? 1 : 0) - (o.keyShift.isDown() ? 1 : 0);
        double yaw = Math.toRadians(mc.player.getYRot());
        double dx = -Math.sin(yaw) * f + Math.cos(yaw) * s;
        double dz = Math.cos(yaw) * f + Math.sin(yaw) * s;
        double sp = speed.value * (sprintBoost.value && o.keySprint.isDown() ? 2.5 : 1.0);
        pos = pos.add(dx * sp, v * vSpeed.value * (sp / speed.value), dz * sp);
    }
}
