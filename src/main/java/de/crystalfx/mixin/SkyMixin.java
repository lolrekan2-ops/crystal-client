package de.crystalfx.mixin;

import de.crystalfx.Config;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLevel.class)
public class SkyMixin {
    @Inject(method = "getSkyColor", at = @At("HEAD"), cancellable = true)
    private void cfx$sky(Vec3 pos, float partial, CallbackInfoReturnable<Vec3> cir) {
        Config c = Config.get;
        if (c.skyColor) cir.setReturnValue(new Vec3(c.skyR / 255.0, c.skyG / 255.0, c.skyB / 255.0));
    }
}
