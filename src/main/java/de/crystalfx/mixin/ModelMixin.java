package de.crystalfx.mixin;

import de.crystalfx.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.client.render.entity.model.EndCrystalEntityModel;

@Mixin(EndCrystalEntityModel.class)
public class ModelMixin {
    @ModifyConstant(method = "setAngles(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;)V",
            constant = @Constant(floatValue = 3.0F))
    private float cfx$spin(float speed) {
        return speed * Config.get.crystalSpin;
    }
}
