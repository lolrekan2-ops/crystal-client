package de.crystalfx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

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

    public static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) return;
        Config c = Config.get;
        int y = 4;
        if (c.fps) y = line(g, "FPS: " + mc.getFps(), y);
        int left = count(LEFT), right = count(RIGHT);
        if (c.cps) y = line(g, "CPS: " + left + " | " + right, y);
        if (c.ping && mc.getConnection() != null) {
            PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) y = line(g, "Ping: " + info.getLatency() + " ms", y);
        }
        if (c.totems) y = line(g, "Totems: " + mc.player.getInventory().countItem(Items.TOTEM_OF_UNDYING), y);
        if (c.crystals) y = line(g, "Crystals: " + mc.player.getInventory().countItem(Items.END_CRYSTAL), y);
        if (c.coords) y = line(g, "XYZ: " + mc.player.blockPosition().toShortString(), y);
        if (c.armor) {
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack stack = mc.player.getItemBySlot(slot);
                if (stack.isEmpty()) continue;
                g.renderItem(stack, 4, y);
                if (stack.isDamageableItem()) {
                    int percent = 100 * (stack.getMaxDamage() - stack.getDamageValue()) / stack.getMaxDamage();
                    g.drawString(mc.font, percent + "%", 24, y + 4, percent < 25 ? 0xFFFF5555 : 0xFFFFFFFF);
                }
                y += 18;
            }
        }
    }

    private static int line(GuiGraphics g, String text, int y) {
        g.drawString(Minecraft.getInstance().font, text, 4, y, 0xFFFFFFFF);
        return y + 11;
    }
}
