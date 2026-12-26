package de.crystalfx.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.crystalfx.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class FireMixin {
    @Inject(method = "renderFire", at = @At("HEAD"), cancellable = true)
    private static void cfx$start(Minecraft mc, PoseStack pose, CallbackInfo ci) {
        if (Config.get.fireHidden) {
            ci.cancel();
            return;
        }
        pose.pushPose();
        pose.translate(0f, -Config.get.fireLower, 0f);
    }

    @Inject(method = "renderFire", at = @At("TAIL"))
    private static void cfx$end(Minecraft mc, PoseStack pose, CallbackInfo ci) {
        pose.popPose();
    }
}
