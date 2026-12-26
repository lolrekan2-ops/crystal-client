package de.crystalfx.mixin;

import de.crystalfx.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;

/** Zeichnet unwichtige Dinge in der Ferne nicht. Spieler und Crystals bleiben immer sichtbar. */
@Mixin(EntityRenderManager.class)
public class CullMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void cfx$cull(Entity entity, Frustum frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        Config c = Config.get;
        int limit;
        if (entity instanceof ItemEntity) limit = c.itemDistance;
        else if (entity instanceof ArmorStandEntity) limit = c.standDistance;
        else if (entity instanceof ItemFrameEntity) limit = c.frameDistance;
        else if (entity instanceof ExperienceOrbEntity && c.hideXpOrbs) limit = 0;
        else return;
        if (limit == 0 || limit < 64 && entity.squaredDistanceTo(x, y, z) > (double) limit * limit) {
            cir.setReturnValue(false);
        }
    }
}
