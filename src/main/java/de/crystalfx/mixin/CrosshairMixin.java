package de.crystalfx.mixin;

import de.crystalfx.Config;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class CrosshairMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void cfx$cross(GuiGraphics g, DeltaTracker delta, CallbackInfo ci) {
        Config c = Config.get;
        Minecraft mc = Minecraft.getInstance();
        if (!c.crosshair || !mc.options.getCameraType().isFirstPerson()) return;
        ci.cancel();
        int x = g.guiWidth() / 2, y = g.guiHeight() / 2;
        int color = 0xFF000000 | (c.crossR << 16) | (c.crossG << 8) | c.crossB;
        g.fill(x - c.crossGap - c.crossSize, y, x - c.crossGap, y + 1, color);
        g.fill(x + c.crossGap + 1, y, x + c.crossGap + 1 + c.crossSize, y + 1, color);
        g.fill(x, y - c.crossGap - c.crossSize, x + 1, y - c.crossGap, color);
        g.fill(x, y + c.crossGap + 1, x + 1, y + c.crossGap + 1 + c.crossSize, color);
        if (c.crossDot) g.fill(x, y, x + 1, y + 1, color);
    }
}
