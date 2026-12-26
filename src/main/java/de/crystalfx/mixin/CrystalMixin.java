package de.crystalfx.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.crystalfx.Config;
import de.crystalfx.Tint;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EndCrystalRenderer;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EndCrystalRenderer.class)
public class CrystalMixin {
    private static final String RENDER = "render(Lnet/minecraft/world/entity/boss/enderdragon/EndCrystal;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V";

    @Inject(method = RENDER, at = @At("HEAD"))
    private void cfx$start(EndCrystal e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light, CallbackInfo ci) {
        pose.pushPose();
        float s = Config.get.crystalSize;
        pose.scale(s, s, s);
    }

    @Inject(method = RENDER, at = @At("TAIL"))
    private void cfx$end(EndCrystal e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light, CallbackInfo ci) {
        pose.popPose();
    }

    @ModifyVariable(method = RENDER, at = @At("HEAD"), argsOnly = true)
    private MultiBufferSource cfx$color(MultiBufferSource buffers) {
        Config c = Config.get;
        if (!c.crystalColor) return buffers;
        return type -> new Tint(buffers.getBuffer(type), c.crystalR, c.crystalG, c.crystalB);
    }

    @ModifyVariable(method = RENDER, at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int cfx$glow(int light) {
        return Config.get.crystalGlow ? 0xF000F0 : light;
    }

    @ModifyConstant(method = RENDER, constant = @Constant(floatValue = 3.0F))
    private float cfx$spin(float speed) {
        return speed * Config.get.crystalSpin;
    }

    @Redirect(method = RENDER, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/boss/enderdragon/EndCrystal;showsBottom()Z"))
    private boolean cfx$base(EndCrystal crystal) {
        return Config.get.crystalBase && crystal.showsBottom();
    }

    @Inject(method = "getY", at = @At("RETURN"), cancellable = true)
    private static void cfx$bob(EndCrystal e, float partial, CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(-1.4F + (cir.getReturnValueF() + 1.4F) * Config.get.crystalBob);
    }
}
