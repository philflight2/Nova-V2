package dev.nova.module;

import dev.nova.setting.*;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import java.util.List;

public class RespawnAnchorESP extends EspModule {
    final ColorSetting charged = add(new ColorSetting("Charged Color", 0xC040FF));
    final ColorSetting empty = add(new ColorSetting("Empty Color", 0x808080));
    final BoolSetting chargedOnly = add(new BoolSetting("Charged Only", false));
    final BoolSetting byCharge = add(new BoolSetting("Color By Charge", true));

    public RespawnAnchorESP() { super("AnchorESP", "Highlights respawn anchors."); }

    @Override protected void scanChunk(ClientLevel level, LevelChunk chunk, List<Target> out) {
        LevelChunkSection[] secs = chunk.getSections();
        int bx = chunk.getPos().getMinBlockX(), bz = chunk.getPos().getMinBlockZ();
        for (int i = 0; i < secs.length; i++) {
            LevelChunkSection sec = secs[i];
            if (sec == null || sec.hasOnlyAir() || !sec.maybeHas(s -> s.is(Blocks.RESPAWN_ANCHOR))) continue;
            int by = chunk.getSectionYFromSectionIndex(i) << 4;
            for (int x = 0; x < 16; x++) for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) {
                BlockState st = sec.getBlockState(x, y, z);
                if (!st.is(Blocks.RESPAWN_ANCHOR)) continue;
                int charge = st.getValue(RespawnAnchorBlock.CHARGE);
                if (chargedOnly.value && charge == 0) continue;
                out.add(new Target(new BlockPos(bx + x, by + y, bz + z), colorFor(charge)));
            }
        }
    }

    private int colorFor(int charge) {
        if (!byCharge.value) return charge > 0 ? charged.rgb() : empty.rgb();
        float t = charge / 4f;
        int a = empty.rgb(), b = charged.rgb();
        int r = (int) (((a >> 16 & 255) * (1 - t)) + ((b >> 16 & 255) * t));
        int g = (int) (((a >> 8 & 255) * (1 - t)) + ((b >> 8 & 255) * t));
        int bl = (int) (((a & 255) * (1 - t)) + ((b & 255) * t));
        return r << 16 | g << 8 | bl;
    }
}
