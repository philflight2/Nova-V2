package dev.nova.mixin;

import dev.nova.module.Freecam;
import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow protected abstract void setPosition(Vec3 pos);

    // If this fails to apply on your version, open Camera in the decompiled sources
    // (./gradlew genSources) and point this at the method that places the camera each frame.
    @Inject(method = "setup", at = @At("TAIL"))
    private void nova$freecam(CallbackInfo ci) {
        if (Freecam.INSTANCE != null && Freecam.INSTANCE.enabled) setPosition(Freecam.INSTANCE.pos);
    }
}
