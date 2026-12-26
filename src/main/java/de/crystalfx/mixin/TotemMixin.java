package de.crystalfx.mixin;

import de.crystalfx.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;

@Mixin(InGameOverlayRenderer.class)
public class TotemMixin {
    @Inject(method = "renderFloatingItem", at = @At("HEAD"))
    private void cfx$start(MatrixStack matrices, float tick, OrderedRenderCommandQueue queue, CallbackInfo ci) {
        matrices.push();
        float s = Config.get.totemSize;
        matrices.scale(s, s, 1f);
    }

    @Inject(method = "renderFloatingItem", at = @At("RETURN"))
    private void cfx$end(MatrixStack matrices, float tick, OrderedRenderCommandQueue queue, CallbackInfo ci) {
        matrices.pop();
    }
}
