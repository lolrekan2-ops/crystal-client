package de.crystalfx.mixin;

import de.crystalfx.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.fog.FogRenderer;
import net.minecraft.client.world.ClientWorld;
import org.joml.Vector4f;

@Mixin(FogRenderer.class)
public class FogMixin {
    @Inject(method = "getFogColor", at = @At("RETURN"), cancellable = true)
    private void cfx$fog(Camera camera, float tick, ClientWorld world, int distance, float darkness, CallbackInfoReturnable<Vector4f> cir) {
        Config c = Config.get;
        // unter Wasser und Lava bleibt alles wie im Original
        CameraSubmersionType type = camera.getSubmersionType();
        if (!c.fogColor || (type != CameraSubmersionType.NONE && type != CameraSubmersionType.ATMOSPHERIC)) return;
        cir.setReturnValue(new Vector4f(c.fogR / 255f, c.fogG / 255f, c.fogB / 255f, cir.getReturnValue().w));
    }
}
