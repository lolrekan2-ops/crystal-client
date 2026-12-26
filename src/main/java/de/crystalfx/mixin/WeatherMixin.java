package de.crystalfx.mixin;

import de.crystalfx.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.world.World;

@Mixin(World.class)
public class WeatherMixin {
    @Inject(method = "getRainGradient", at = @At("HEAD"), cancellable = true)
    private void cfx$rain(float tick, CallbackInfoReturnable<Float> cir) {
        if (Config.get.noRain && ((World) (Object) this).isClient()) cir.setReturnValue(0f);
    }
}
