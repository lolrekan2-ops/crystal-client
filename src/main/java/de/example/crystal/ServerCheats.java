package de.example.crystal;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.HashSet;
import java.util.Set;

/** Wird nur auf dem Server-Thread der eigenen Singleplayer-Welt aufgerufen. */
public final class ServerCheats {
    private static final Set<Config.Toggle> active = new HashSet<>();

    public static void apply(ServerPlayerEntity player) {
        if (player == null) return;

        effect(player, Config.Toggle.SPEED, StatusEffects.SPEED, 2);
        effect(player, Config.Toggle.JUMP, StatusEffects.JUMP_BOOST, 2);
        effect(player, Config.Toggle.NIGHT_VISION, StatusEffects.NIGHT_VISION, 0);
        effect(player, Config.Toggle.FIRE, StatusEffects.FIRE_RESISTANCE, 0);
        effect(player, Config.Toggle.WATER, StatusEffects.WATER_BREATHING, 0);

        boolean survival = !player.isCreative() && !player.isSpectator();
        if (Config.Toggle.FLY.on) {
            active.add(Config.Toggle.FLY);
            if (!player.getAbilities().allowFlying) {
                player.getAbilities().allowFlying = true;
                player.sendAbilitiesUpdate();
            }
        } else if (active.remove(Config.Toggle.FLY) && survival) {
            player.getAbilities().allowFlying = false;
            player.getAbilities().flying = false;
            player.sendAbilitiesUpdate();
        }

        if (Config.Toggle.NO_FALL.on || Config.Toggle.FLY.on) {
            player.fallDistance = 0;
        }
    }

    private static void effect(ServerPlayerEntity player, Config.Toggle toggle,
                               RegistryEntry<StatusEffect> type, int level) {
        if (toggle.on) {
            active.add(toggle);
            StatusEffectInstance current = player.getStatusEffect(type);
            if (current == null || current.getDuration() < 220) {
                player.addStatusEffect(new StatusEffectInstance(type, 400, level, false, false));
            }
        } else if (active.remove(toggle)) {
            player.removeStatusEffect(type);
        }
    }
}
