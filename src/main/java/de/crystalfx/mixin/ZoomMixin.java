package de.crystalfx.mixin;

import de.crystalfx.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import de.crystalfx.CrystalFx;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;

@Mixin(GameRenderer.class)
public class ZoomMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void cfx$zoom(Camera camera, float tick, boolean changingFov, CallbackInfoReturnable<Float> cir) {
        if (changingFov && CrystalFx.zoom != null && CrystalFx.zoom.isPressed()) {
            cir.setReturnValue(cir.getReturnValueF() / Config.get.zoom);
        }
    }
}
