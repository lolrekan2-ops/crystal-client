package de.crystalfx.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.crystalfx.Config;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class HandMixin {
    @Inject(method = "renderArmWithItem",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", ordinal = 0, shift = At.Shift.AFTER))
    private void cfx$lower(AbstractClientPlayer player, float partial, float pitch, InteractionHand hand, float swing,
                           ItemStack stack, float equip, PoseStack pose, MultiBufferSource buffers, int light, CallbackInfo ci) {
        float down = stack.is(Items.SHIELD) ? Config.get.shieldLower
                : hand == InteractionHand.OFF_HAND ? Config.get.offhandLower : 0f;
        pose.translate(0f, -down, 0f);
    }
}
