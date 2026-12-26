package de.crystalfx.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import de.crystalfx.Config;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public class FogMixin {
    @Shadow private static float fogRed;
    @Shadow private static float fogGreen;
    @Shadow private static float fogBlue;

    @Inject(method = "setupColor", at = @At("TAIL"))
    private static void cfx$fog(Camera camera, float partial, ClientLevel level, int distance, float darken, CallbackInfo ci) {
        Config c = Config.get;
        // unter Wasser und Lava bleibt alles wie im Original
        if (!c.fogColor || camera.getFluidInCamera() != FogType.NONE) return;
        fogRed = c.fogR / 255f;
        fogGreen = c.fogG / 255f;
        fogBlue = c.fogB / 255f;
        RenderSystem.clearColor(fogRed, fogGreen, fogBlue, 0f);
    }
}
