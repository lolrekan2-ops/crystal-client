package de.crystalfx.mixin;

import de.crystalfx.Hud;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseMixin {
    @Inject(method = "onPress", at = @At("HEAD"))
    private void cfx$click(long window, int button, int action, int mods, CallbackInfo ci) {
        if (action == 1) Hud.click(button);
    }
}
