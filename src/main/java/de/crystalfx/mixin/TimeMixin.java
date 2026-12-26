package de.crystalfx.mixin;

import de.crystalfx.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.client.multiplayer.ClientLevel$ClientLevelData")
public class TimeMixin {
    @Inject(method = "getDayTime", at = @At("HEAD"), cancellable = true)
    private void cfx$time(CallbackInfoReturnable<Long> cir) {
        if (Config.get.timeLock) cir.setReturnValue((long) Config.get.time);
    }
}
