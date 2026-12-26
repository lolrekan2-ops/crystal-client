package de.crystalfx.mixin;

import de.crystalfx.Config;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public class WeatherMixin {
    @Inject(method = "getRainLevel", at = @At("HEAD"), cancellable = true)
    private void cfx$rain(float partial, CallbackInfoReturnable<Float> cir) {
        if (Config.get.noRain && ((Level) (Object) this).isClientSide) cir.setReturnValue(0f);
    }
}
