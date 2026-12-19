package dev.nova.module;

import dev.nova.setting.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import java.util.*;

/** Shared customization for every ESP: mode, opacities, width, range, tracers, through-walls. */
public abstract class EspModule extends Module {
    public record Target(BlockPos pos, int rgb) {}

    public final ModeSetting mode = add(new ModeSetting("Mode", "Both", "Box", "Outline", "Both"));
    public final NumSetting fillOpacity = add(new NumSetting("Fill Opacity", 0.25, 0, 1, 0.05));
    public final NumSetting lineOpacity = add(new NumSetting("Outline Opacity", 1.0, 0, 1, 0.05));
    public final NumSetting lineWidth = add(new NumSetting("Line Width", 2.0, 0.5, 6, 0.5));
    public final NumSetting range = add(new NumSetting("Range", 96, 16, 256, 16));
    public final BoolSetting walls = add(new BoolSetting("Through Walls", true));
    public final BoolSetting tracers = add(new BoolSetting("Tracers", false));
    public final NumSetting tracerOpacity = add(new NumSetting("Tracer Opacity", 0.6, 0, 1, 0.05));

    private List<Target> cache = List.of();
    private int timer;

    protected EspModule(String n, String d) { super(n, d, Category.RENDER); }

    public List<Target> targets() { return cache; }

    /** Scan the loaded chunks around the player. Called every ~10 ticks. */
    protected abstract void scanChunk(ClientLevel level, LevelChunk chunk, List<Target> out);
    protected void afterScan(List<Target> all) {}

    @Override public void onTick(Minecraft mc) {
        if (mc.level == null || mc.player == null) { cache = List.of(); return; }
        if (timer-- > 0) return;
        timer = 10;
        LocalPlayer p = mc.player;
        int cr = range.i() / 16 + 1;
        int pcx = p.blockPosition().getX() >> 4, pcz = p.blockPosition().getZ() >> 4;
        List<Target> out = new ArrayList<>();
        for (int dx = -cr; dx <= cr; dx++)
            for (int dz = -cr; dz <= cr; dz++) {
                if (mc.level.getChunk(pcx + dx, pcz + dz, ChunkStatus.FULL, false) instanceof LevelChunk c)
                    scanChunk(mc.level, c, out);
            }
        double r2 = range.value * range.value;
        out.removeIf(t -> t.pos().distToCenterSqr(p.position()) > r2);
        cache = out;
        afterScan(out);
    }

    @Override protected void onDisable() { cache = List.of(); }
}
