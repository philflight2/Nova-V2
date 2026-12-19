package dev.nova.module;

import dev.nova.setting.*;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.chunk.LevelChunk;
import java.util.List;

public class StorageESP extends EspModule {
    final BoolSetting chests = add(new BoolSetting("Chests", true));
    final ColorSetting chestColor = add(new ColorSetting("Chest Color", 0xFFA500));
    final BoolSetting trapped = add(new BoolSetting("Trapped Chests", true));
    final ColorSetting trappedColor = add(new ColorSetting("Trapped Color", 0xFF3030));
    final BoolSetting ender = add(new BoolSetting("Ender Chests", true));
    final ColorSetting enderColor = add(new ColorSetting("Ender Color", 0xB040FF));
    final BoolSetting shulkers = add(new BoolSetting("Shulkers", true));
    final ColorSetting shulkerColor = add(new ColorSetting("Shulker Color", 0xFF55FF));
    final BoolSetting droppers = add(new BoolSetting("Droppers", true));
    final ColorSetting dropperColor = add(new ColorSetting("Dropper Color", 0x55AAFF));
    final BoolSetting dispensers = add(new BoolSetting("Dispensers", false));
    final ColorSetting dispenserColor = add(new ColorSetting("Dispenser Color", 0x55FFAA));
    final BoolSetting hoppers = add(new BoolSetting("Hoppers", false));
    final ColorSetting hopperColor = add(new ColorSetting("Hopper Color", 0xAAAAAA));
    final BoolSetting barrels = add(new BoolSetting("Barrels", true));
    final ColorSetting barrelColor = add(new ColorSetting("Barrel Color", 0xC08040));

    public StorageESP() { super("StorageESP", "Highlights chests, shulkers, droppers & more."); }

    @Override protected void scanChunk(ClientLevel level, LevelChunk chunk, List<Target> out) {
        for (BlockEntity be : chunk.getBlockEntities().values()) {
            Integer c = colorFor(be);
            if (c != null) out.add(new Target(be.getBlockPos(), c));
        }
    }

    private Integer colorFor(BlockEntity be) {
        if (be instanceof TrappedChestBlockEntity) return trapped.value ? trappedColor.rgb() : null;
        if (be instanceof ChestBlockEntity)        return chests.value ? chestColor.rgb() : null;
        if (be instanceof EnderChestBlockEntity)   return ender.value ? enderColor.rgb() : null;
        if (be instanceof ShulkerBoxBlockEntity)   return shulkers.value ? shulkerColor.rgb() : null;
        if (be instanceof DropperBlockEntity)      return droppers.value ? dropperColor.rgb() : null; // before Dispenser (subclass)
        if (be instanceof DispenserBlockEntity)    return dispensers.value ? dispenserColor.rgb() : null;
        if (be instanceof HopperBlockEntity)       return hoppers.value ? hopperColor.rgb() : null;
        if (be instanceof BarrelBlockEntity)       return barrels.value ? barrelColor.rgb() : null;
        return null;
    }
}
