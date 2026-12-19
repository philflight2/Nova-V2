package dev.nova.module;

import dev.nova.setting.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import java.util.*;

/**
 * Repeats a command (default "rtp"), waits for the world around you to load, and checks the ESP modules.
 * If one of them sees something NEW it stops. Toggle it on again to continue the search.
 */
public class AutoRTP extends Module {
    private enum State { SEND, WAIT_TP, SETTLE, COOLDOWN }

    final TextSetting command = add(new TextSetting("Command", "rtp", 40));
    final BoolSetting useStorage = add(new BoolSetting("Watch StorageESP", true));
    final BoolSetting useAnchor = add(new BoolSetting("Watch AnchorESP", true));
    final BoolSetting useSpawner = add(new BoolSetting("Watch SpawnerFinder", false));
    final NumSetting minTargets = add(new NumSetting("Min Targets", 1, 1, 10, 1));
    final NumSetting settle = add(new NumSetting("Load Wait (s)", 3.0, 1, 10, 0.5));
    final NumSetting cooldown = add(new NumSetting("RTP Cooldown (s)", 2.0, 0, 30, 0.5));
    final NumSetting timeout = add(new NumSetting("TP Timeout (s)", 15.0, 3, 60, 1));
    final BoolSetting stopOnDamage = add(new BoolSetting("Stop On Damage", true));
    final BoolSetting autoEnableEsp = add(new BoolSetting("Auto-Enable ESPs", true));

    private State state = State.SEND;
    private int ticks, attempts;
    private Vec3 startPos = Vec3.ZERO;
    private Level startLevel;
    private float lastHealth;
    private final Set<BlockPos> ignored = new HashSet<>();

    public AutoRTP() { super("AutoRTP", "Spams /rtp until an ESP finds something.", Category.MISC); }

    private String cmd() {
        String c = command.value.trim();
        while (c.startsWith("/")) c = c.substring(1);
        return c.isEmpty() ? "rtp" : c;
    }

    private List<EspModule> watched() {
        List<EspModule> l = new ArrayList<>();
        if (useStorage.value) l.add(ModuleManager.get(StorageESP.class));
        if (useAnchor.value) l.add(ModuleManager.get(RespawnAnchorESP.class));
        if (useSpawner.value) l.add(ModuleManager.get(SpawnerFinder.class));
        return l;
    }

    @Override protected void onEnable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) { enabled = false; return; }
        ignored.clear();
        for (EspModule m : watched()) {
            if (autoEnableEsp.value && !m.enabled) m.setEnabled(true);
            for (EspModule.Target t : m.targets()) ignored.add(t.pos().immutable()); // don't instantly stop on what you already see
        }
        attempts = 0; state = State.SEND; ticks = 0;
        lastHealth = mc.player.getHealth();
        say(mc, "§bStarted. Searching...");
    }

    @Override protected void onDisable() { ignored.clear(); }

    @Override public void onTick(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) return;

        if (stopOnDamage.value && p.getHealth() < lastHealth - 0.01f) { stop(mc, "§cTook damage, stopped."); return; }
        lastHealth = p.getHealth();

        switch (state) {
            case SEND -> {
                p.connection.sendCommand(cmd());
                attempts++;
                startPos = p.position(); startLevel = mc.level; ticks = 0;
                state = State.WAIT_TP;
            }
            case WAIT_TP -> {
                ticks++;
                if (p.position().distanceTo(startPos) > 32 || mc.level != startLevel) { state = State.SETTLE; ticks = 0; }
                else if (ticks > timeout.value * 20) { state = State.COOLDOWN; ticks = 0; }
            }
            case SETTLE -> {
                if (++ticks >= settle.value * 20) {
                    if (!check(mc)) { state = State.COOLDOWN; ticks = 0; }
                }
            }
            case COOLDOWN -> { if (++ticks >= cooldown.value * 20) state = State.SEND; }
        }
    }

    /** @return true if something new was found (module stops itself). */
    private boolean check(Minecraft mc) {
        int count = 0; EspModule.Target first = null; String from = "";
        for (EspModule m : watched()) {
            for (EspModule.Target t : m.targets()) {
                if (ignored.contains(t.pos())) continue;
                if (first == null) { first = t; from = m.name; }
                count++;
            }
        }
        if (count < minTargets.i() || first == null) return false;
        BlockPos b = first.pos();
        stop(mc, "§aFound " + count + " via " + from + " at " + b.getX() + " " + b.getY() + " " + b.getZ()
                + " §7(after " + attempts + " RTPs). Toggle AutoRTP to continue.");
        return true;
    }

    private void stop(Minecraft mc, String msg) { say(mc, msg); setEnabled(false); }

    private void say(Minecraft mc, String msg) {
        if (mc.player != null) mc.player.sendSystemMessage(Component.literal("§d[AutoRTP] §f" + msg));
    }
}
