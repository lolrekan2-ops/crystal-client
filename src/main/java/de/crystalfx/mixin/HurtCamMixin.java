package de.crystalfx.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.crystalfx.Config;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class HurtCamMixin {
    @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
    private void cfx$hurt(PoseStack pose, float partial, CallbackInfo ci) {
        if (Config.get.noHurtCam) ci.cancel();
    }
}
