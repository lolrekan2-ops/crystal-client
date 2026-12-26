package de.crystalfx.mixin;

import de.crystalfx.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;

@Mixin(InGameHud.class)
public class CrosshairMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void cfx$cross(DrawContext g, RenderTickCounter tick, CallbackInfo ci) {
        Config c = Config.get;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!c.crosshair || !mc.options.getPerspective().isFirstPerson()) return;
        ci.cancel();
        int x = g.getScaledWindowWidth() / 2, y = g.getScaledWindowHeight() / 2;
        int color = c.crossRainbow ? Config.rainbow() : Config.rgb(c.crossR, c.crossG, c.crossB);
        g.fill(x - c.crossGap - c.crossSize, y, x - c.crossGap, y + 1, color);
        g.fill(x + c.crossGap + 1, y, x + c.crossGap + 1 + c.crossSize, y + 1, color);
        g.fill(x, y - c.crossGap - c.crossSize, x + 1, y - c.crossGap, color);
        g.fill(x, y + c.crossGap + 1, x + 1, y + c.crossGap + 1 + c.crossSize, color);
        if (c.crossDot) g.fill(x, y, x + 1, y + 1, color);
    }
}
