package de.crystalfx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.particle.ParticlesMode;

public class Performance {
    /** Stellt Minecraft-Optionen und Mod-Optionen auf viele FPS. */
    public static void boost() {
        GameOptions o = MinecraftClient.getInstance().options;
        o.getViewDistance().setValue(8);
        o.getSimulationDistance().setValue(5);
        o.getEntityShadows().setValue(false);
        o.getParticles().setValue(ParticlesMode.DECREASED);
        o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        o.getBiomeBlendRadius().setValue(0);
        o.getEnableVsync().setValue(false);
        o.getMaxFps().setValue(260);
        o.write();
        Config c = Config.get;
        c.particles = 60;
        c.itemDistance = 24;
        c.standDistance = 32;
        c.frameDistance = 24;
        c.noBlockParticles = true;
        c.hideXpOrbs = true;
        Config.save();
    }
}
