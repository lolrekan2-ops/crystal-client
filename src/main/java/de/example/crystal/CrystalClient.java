package de.example.crystal;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class CrystalClient implements ClientModInitializer {
    public static boolean autoTotem = true;
    public static boolean hud = true;

    @Override
    public void onInitializeClient() {
        KeyBinding menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.crystalclient.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.create(Identifier.of("crystalclient", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                client.setScreen(new MenuScreen());
            }
            if (autoTotem) {
                refillTotem(client);
            }
        });

        HudElementRegistry.addLast(Identifier.of("crystalclient", "hud"), (context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (!hud || client.player == null) return;

            String[] lines = {
                    "Crystal Client",
                    "AutoTotem: " + (autoTotem ? "AN" : "AUS"),
                    "Totems: " + countTotems(client),
                    "FPS: " + client.getCurrentFps(),
                    "XYZ: " + client.player.getBlockPos().toShortString()
            };
            for (int i = 0; i < lines.length; i++) {
                context.drawTextWithShadow(client.textRenderer, lines[i], 4, 4 + i * 10, 0xFFFFFFFF);
            }
        });
    }

    private static void refillTotem(MinecraftClient client) {
        var player = client.player;
        if (player == null || client.interactionManager == null || player.isSpectator()) return;
        // Nicht eingreifen, solange eine Kiste o. Ä. offen ist oder ein Item am Cursor hängt
        if (player.currentScreenHandler != player.playerScreenHandler) return;
        if (!player.currentScreenHandler.getCursorStack().isEmpty()) return;
        if (player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;

        PlayerInventory inventory = player.getInventory();
        for (int i = 0; i < 36; i++) {
            if (!inventory.getStack(i).isOf(Items.TOTEM_OF_UNDYING)) continue;
            // Hotbar (0-8) liegt im ScreenHandler auf den Slots 36-44
            int slot = i < 9 ? i + 36 : i;
            // Button 40 = mit der Zweithand tauschen
            client.interactionManager.clickSlot(
                    player.playerScreenHandler.syncId, slot, 40, SlotActionType.SWAP, player);
            return;
        }
    }

    private static int countTotems(MinecraftClient client) {
        PlayerInventory inventory = client.player.getInventory();
        int count = 0;
        for (int i = 0; i < inventory.size(); i++) {
            if (inventory.getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
                count += inventory.getStack(i).getCount();
            }
        }
        return count;
    }
}
