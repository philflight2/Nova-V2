package dev.nova.module;

import dev.nova.setting.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.chunk.LevelChunk;
import java.util.*;

public class SpawnerFinder extends EspModule {
    final ColorSetting color = add(new ColorSetting("Spawner Color", 0x30FF60));
    final BoolSetting trial = add(new BoolSetting("Trial Spawners", false));
    final ColorSetting trialColor = add(new ColorSetting("Trial Color", 0x40E0FF));
    final BoolSetting chat = add(new BoolSetting("Chat Alert", true));
    final BoolSetting rainbow = add(new BoolSetting("Rainbow", false));

    private final Set<BlockPos> announced = new HashSet<>();

    public SpawnerFinder() { super("SpawnerFinder", "Highlights monster spawners."); }

    @Override protected void scanChunk(ClientLevel level, LevelChunk chunk, List<Target> out) {
        for (BlockEntity be : chunk.getBlockEntities().values()) {
            if (be instanceof SpawnerBlockEntity)
                out.add(new Target(be.getBlockPos(), rainbow.value ? rainbowRgb() : color.rgb()));
            else if (trial.value && be instanceof TrialSpawnerBlockEntity)
                out.add(new Target(be.getBlockPos(), trialColor.rgb()));
        }
    }

    private static int rainbowRgb() { return java.awt.Color.HSBtoRGB((System.currentTimeMillis() % 4000) / 4000f, 0.8f, 1f) & 0xFFFFFF; }

    @Override protected void afterScan(List<Target> all) {
        if (!chat.value) return;
        Minecraft mc = Minecraft.getInstance();
        for (Target t : all) {
            if (announced.add(t.pos().immutable()) && mc.player != null)
                mc.player.sendSystemMessage(Component.literal("§a[SpawnerFinder] §fSpawner at " +
                        t.pos().getX() + " " + t.pos().getY() + " " + t.pos().getZ()));
        }
    }

    @Override protected void onDisable() { super.onDisable(); announced.clear(); }
}
