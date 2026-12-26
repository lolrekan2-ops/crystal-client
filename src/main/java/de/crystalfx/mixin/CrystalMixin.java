package de.crystalfx.mixin;

import de.crystalfx.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.client.model.Model;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EndCrystalEntityRenderer;
import net.minecraft.client.render.entity.state.EndCrystalEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.decoration.EndCrystalEntity;

@Mixin(EndCrystalEntityRenderer.class)
public class CrystalMixin {
    private static final String RENDER = "render(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V";

    @Inject(method = RENDER, at = @At("HEAD"))
    private void cfx$start(EndCrystalEntityRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState camera, CallbackInfo ci) {
        matrices.push();
        float s = Config.get.crystalSize;
        matrices.scale(s, s, s);
    }

    @Inject(method = RENDER, at = @At("TAIL"))
    private void cfx$end(EndCrystalEntityRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState camera, CallbackInfo ci) {
        matrices.pop();
    }

    @Redirect(method = RENDER, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/RenderLayer;IIILnet/minecraft/client/render/command/ModelCommandRenderer$CrumblingOverlayCommand;)V"))
    @SuppressWarnings("unchecked")
    private void cfx$tint(OrderedRenderCommandQueue queue, Model<?> model, Object state, MatrixStack matrices, RenderLayer layer,
                          int light, int overlay, int outline, ModelCommandRenderer.CrumblingOverlayCommand crumbling) {
        Config c = Config.get;
        int color = c.crystalRainbow ? Config.rainbow() : c.crystalColor ? Config.rgb(c.crystalR, c.crystalG, c.crystalB) : -1;
        queue.submitModel((Model<Object>) model, state, matrices, layer, light, overlay, color, (Sprite) null, outline, crumbling);
    }

    @Inject(method = "updateRenderState(Lnet/minecraft/entity/decoration/EndCrystalEntity;Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;F)V", at = @At("TAIL"))
    private void cfx$state(EndCrystalEntity entity, EndCrystalEntityRenderState state, float tick, CallbackInfo ci) {
        if (Config.get.crystalGlow) state.light = 0xF000F0;
        if (!Config.get.crystalBase) state.baseVisible = false;
    }

    @Inject(method = "getYOffset", at = @At("RETURN"), cancellable = true)
    private static void cfx$bob(float age, CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(-1.4F + (cir.getReturnValueF() + 1.4F) * Config.get.crystalBob);
    }
}
