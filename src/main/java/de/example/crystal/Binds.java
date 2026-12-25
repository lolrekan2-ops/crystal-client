package de.example.crystal;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;

import java.util.EnumSet;

/** Eigene Taste pro Modul. */
public final class Binds {
    private static final EnumSet<Config.Toggle> held = EnumSet.noneOf(Config.Toggle.class);

    public static String name(int key) {
        return InputUtil.Type.KEYSYM.createFromCode(key).getLocalizedText().getString();
    }

    public static void tick(MinecraftClient client) {
        for (Config.Toggle t : Config.Toggle.values()) {
            boolean down = t.key >= 0 && InputUtil.isKeyPressed(client.getWindow(), t.key);
            if (!down) {
                held.remove(t);
            } else if (held.add(t) && client.currentScreen == null && client.player != null) {
                t.on = !t.on;
                Config.save();
                client.player.sendMessage(Text.literal(t.label + (t.on ? " an" : " aus")), true);
            }
        }
    }
}
