package de.crystalfx;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class CrystalFx implements ClientModInitializer {
    public static KeyBinding zoom;

    @Override
    public void onInitializeClient() {
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("crystalfx", "main"));
        zoom = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.crystalfx.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, category));
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.crystalfx.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                category));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.wasPressed()) client.setScreen(new MenuScreen());
        });
        HudElementRegistry.addLast(Identifier.of("crystalfx", "hud"), (context, tick) -> Hud.render(context));
    }
}
