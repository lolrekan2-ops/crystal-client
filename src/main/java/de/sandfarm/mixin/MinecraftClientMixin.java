package de.sandfarm.mixin;

import de.sandfarm.SandFarm;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Ohne gedrueckte Maustaste wuerde Vanilla den Abbau jeden Tick abbrechen. */
@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @Inject(method = "handleBlockBreaking", at = @At("HEAD"), cancellable = true)
    private void sandfarm$keepBreaking(boolean breaking, CallbackInfo ci) {
        if (SandFarm.isMining()) ci.cancel();
    }
}
