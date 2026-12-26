package de.crystalfx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import net.minecraft.item.Item;

import java.util.ArrayDeque;

public class Hud {
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>();
    private static final ArrayDeque<Long> RIGHT = new ArrayDeque<>();

    public static void click(int button) {
        if (button == 0) LEFT.add(System.currentTimeMillis());
        if (button == 1) RIGHT.add(System.currentTimeMillis());
    }

    private static int count(ArrayDeque<Long> clicks) {
        long limit = System.currentTimeMillis() - 1000;
        while (!clicks.isEmpty() && clicks.peek() < limit) clicks.poll();
        return clicks.size();
    }

    private static int count(MinecraftClient mc, Item item) {
        int total = 0;
        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isOf(item)) total += stack.getCount();
        }
        return total;
    }

    public static void render(DrawContext g) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden || mc.getDebugHud().shouldShowDebugHud()) return;
        Config c = Config.get;
        int y = 4;
        if (c.fps) y = line(g, "FPS: " + mc.getCurrentFps(), y);
        int left = count(LEFT), right = count(RIGHT);
        if (c.cps) y = line(g, "CPS: " + left + " | " + right, y);
        if (c.ping && mc.getNetworkHandler() != null) {
            PlayerListEntry info = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (info != null) y = line(g, "Ping: " + info.getLatency() + " ms", y);
        }
        if (c.totems) y = line(g, "Totems: " + count(mc, Items.TOTEM_OF_UNDYING), y);
        if (c.crystals) y = line(g, "Crystals: " + count(mc, Items.END_CRYSTAL), y);
        if (c.coords) y = line(g, "XYZ: " + mc.player.getBlockPos().toShortString(), y);
        if (c.armor) {
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack stack = mc.player.getEquippedStack(slot);
                if (stack.isEmpty()) continue;
                g.drawItem(stack, 4, y);
                if (stack.isDamageable()) {
                    int percent = 100 * (stack.getMaxDamage() - stack.getDamage()) / stack.getMaxDamage();
                    g.drawTextWithShadow(mc.textRenderer, percent + "%", 24, y + 4, percent < 25 ? 0xFFFF5555 : 0xFFFFFFFF);
                }
                y += 18;
            }
        }
    }

    private static int line(DrawContext g, String text, int y) {
        g.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, text, 4, y, 0xFFFFFFFF);
        return y + 11;
    }
}
