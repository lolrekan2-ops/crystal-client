package de.example.crystal;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.GameOptions;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public final class Hud {
    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null || client.options.hudHidden || client.getDebugHud().shouldShowDebugHud()) return;

        int y = 4;
        y = line(context, client, "Crystal Client", y, Config.accent());

        if (Config.Toggle.INFO.on) {
            PlayerListEntry entry = client.getNetworkHandler() == null ? null
                    : client.getNetworkHandler().getPlayerListEntry(player.getUuid());
            int ping = entry == null ? 0 : entry.getLatency();
            y = line(context, client, "FPS " + client.getCurrentFps() + "  Ping " + ping + " ms", y, 0xFFFFFFFF);
        }
        if (Config.Toggle.COORDS.on) {
            y = line(context, client, "XYZ " + player.getBlockPos().toShortString(), y, 0xFFFFFFFF);
        }
        int cheats = 0;
        for (Config.Toggle t : Config.Toggle.values()) {
            if (t.category.cheat && t.on) cheats++;
        }
        if (cheats > 0) {
            String state = Cheats.allowed(client) ? " aktiv" : " gesperrt";
            y = line(context, client, "Cheats: " + cheats + state, y, Config.accent());
        }
        if (Config.Toggle.ITEMS.on) {
            y += 2;
            y = item(context, client, player, Items.TOTEM_OF_UNDYING, y);
            y = item(context, client, player, Items.END_CRYSTAL, y);
            y = item(context, client, player, Items.OBSIDIAN, y);
        }
        if (Config.Toggle.ARMOR.on) armor(context, client, player, y + 2);
        if (Config.Toggle.KEYS.on) keys(context, client);
        if (Config.Toggle.CROSSHAIR.on) {
            int cx = context.getScaledWindowWidth() / 2;
            int cy = context.getScaledWindowHeight() / 2;
            context.fill(cx - 5, cy, cx + 4, cy + 1, Config.accent());
            context.fill(cx - 1, cy - 4, cx, cy + 5, Config.accent());
        }
    }

    private static int line(DrawContext context, MinecraftClient client, String text, int y, int color) {
        if (Config.Toggle.BACKGROUND.on) {
            context.fill(2, y - 1, 8 + client.textRenderer.getWidth(text), y + 9, 0x90000000);
        }
        context.drawTextWithShadow(client.textRenderer, text, 5, y, color);
        return y + 10;
    }

    private static int item(DrawContext context, MinecraftClient client, ClientPlayerEntity player, Item item, int y) {
        PlayerInventory inventory = player.getInventory();
        int count = 0;
        for (int i = 0; i < inventory.size(); i++) {
            if (inventory.getStack(i).isOf(item)) count += inventory.getStack(i).getCount();
        }
        context.drawItem(new ItemStack(item), 4, y);
        context.drawTextWithShadow(client.textRenderer, "x" + count, 23, y + 4, 0xFFFFFFFF);
        return y + 17;
    }

    private static void armor(DrawContext context, MinecraftClient client, ClientPlayerEntity player, int y) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (EquipmentSlot slot : slots) {
            ItemStack stack = player.getEquippedStack(slot);
            if (stack.isEmpty()) continue;
            context.drawItem(stack, 4, y);
            if (stack.isDamageable()) {
                int percent = 100 * (stack.getMaxDamage() - stack.getDamage()) / stack.getMaxDamage();
                int color = percent > 50 ? 0xFF55FF55 : percent > 20 ? 0xFFFFFF55 : 0xFFFF5555;
                context.drawTextWithShadow(client.textRenderer, percent + "%", 23, y + 4, color);
            }
            y += 17;
        }
    }

    private static void keys(DrawContext context, MinecraftClient client) {
        GameOptions o = client.options;
        int x = context.getScaledWindowWidth() - 66;
        int y = 4;
        key(context, client, "W", x + 21, y, 20, o.forwardKey.isPressed());
        key(context, client, "A", x, y + 21, 20, o.leftKey.isPressed());
        key(context, client, "S", x + 21, y + 21, 20, o.backKey.isPressed());
        key(context, client, "D", x + 42, y + 21, 20, o.rightKey.isPressed());
        key(context, client, "LMB", x, y + 42, 30, o.attackKey.isPressed());
        key(context, client, "RMB", x + 32, y + 42, 30, o.useKey.isPressed());
        key(context, client, "---", x, y + 63, 62, o.jumpKey.isPressed());
    }

    private static void key(DrawContext context, MinecraftClient client, String name, int x, int y, int width, boolean down) {
        context.fill(x, y, x + width, y + 20, down ? Config.accent() : 0x90000000);
        int textX = x + (width - client.textRenderer.getWidth(name)) / 2;
        context.drawTextWithShadow(client.textRenderer, name, textX, y + 6, 0xFFFFFFFF);
    }
}
