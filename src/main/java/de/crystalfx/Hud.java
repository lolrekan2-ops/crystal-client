package de.crystalfx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public class Hud {
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>();
    private static final ArrayDeque<Long> RIGHT = new ArrayDeque<>();

    public static void click(int button) {
        if (button == 0) LEFT.add(System.currentTimeMillis());
        if (button == 1) RIGHT.add(System.currentTimeMillis());
    }

    private static int cps(ArrayDeque<Long> clicks) {
        long limit = System.currentTimeMillis() - 1000;
        while (!clicks.isEmpty() && clicks.peek() < limit) clicks.poll();
        return clicks.size();
    }

    private static int count(ClientPlayerEntity player, Item item) {
        int total = 0;
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.isOf(item)) total += stack.getCount();
        }
        return total;
    }

    public static void render(DrawContext g) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity player = mc.player;
        int left = cps(LEFT), right = cps(RIGHT);
        if (player == null || mc.options.hudHidden || mc.getDebugHud().shouldShowDebugHud()) return;
        Config c = Config.get;

        List<String> lines = new ArrayList<>();
        if (c.fps) lines.add("FPS " + mc.getCurrentFps());
        if (c.cps) lines.add("CPS " + left + " | " + right);
        if (c.ping && mc.getNetworkHandler() != null) {
            PlayerListEntry info = mc.getNetworkHandler().getPlayerListEntry(player.getUuid());
            if (info != null) lines.add("Ping " + info.getLatency() + " ms");
        }
        if (c.totems) lines.add("Totems " + count(player, Items.TOTEM_OF_UNDYING));
        if (c.crystals) lines.add("Crystals " + count(player, Items.END_CRYSTAL));
        if (c.coords) lines.add("XYZ " + player.getBlockPos().toShortString());
        if (c.direction) lines.add("Blick " + player.getHorizontalFacing().asString());
        if (c.speed) lines.add(String.format("Tempo %.1f b/s", player.getVelocity().horizontalLength() * 20));
        if (c.clock) lines.add("Uhr " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        if (c.potions) {
            for (StatusEffectInstance effect : player.getStatusEffects()) {
                int seconds = effect.getDuration() / 20;
                String time = effect.isInfinite() ? "∞" : String.format("%d:%02d", seconds / 60, seconds % 60);
                lines.add(effect.getEffectType().value().getName().getString() + " " + (effect.getAmplifier() + 1) + "  " + time);
            }
        }

        int y = 4;
        for (String line : lines) {
            int w = mc.textRenderer.getWidth(line) + 8;
            int x = c.hudRight ? g.getScaledWindowWidth() - w - 3 : 3;
            if (c.hudBackground) {
                g.fill(x, y, x + w, y + 11, 0x90101018);
                int bar = c.hudRight ? x + w - 1 : x;
                g.fill(bar, y, bar + 1, y + 11, 0xFF000000 | c.accent);
            }
            g.drawTextWithShadow(mc.textRenderer, line, x + 4, y + 2, 0xFFFFFFFF);
            y += 12;
        }
        if (c.armor) {
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack stack = player.getEquippedStack(slot);
                if (stack.isEmpty()) continue;
                int x = c.hudRight ? g.getScaledWindowWidth() - 20 : 4;
                g.drawItem(stack, x, y);
                if (stack.isDamageable()) {
                    int percent = 100 * (stack.getMaxDamage() - stack.getDamage()) / stack.getMaxDamage();
                    String text = percent + "%";
                    int tx = c.hudRight ? x - mc.textRenderer.getWidth(text) - 3 : x + 20;
                    g.drawTextWithShadow(mc.textRenderer, text, tx, y + 4, percent < 25 ? 0xFFFF5555 : 0xFFFFFFFF);
                }
                y += 17;
            }
        }
        if (c.keystrokes) keys(g, mc);
    }

    private static void keys(DrawContext g, MinecraftClient mc) {
        int x = 4, y = g.getScaledWindowHeight() - 90;
        key(g, mc, "W", mc.options.forwardKey, x + 19, y, 18);
        key(g, mc, "A", mc.options.leftKey, x, y + 19, 18);
        key(g, mc, "S", mc.options.backKey, x + 19, y + 19, 18);
        key(g, mc, "D", mc.options.rightKey, x + 38, y + 19, 18);
        key(g, mc, "LMB", mc.options.attackKey, x, y + 38, 27);
        key(g, mc, "RMB", mc.options.useKey, x + 29, y + 38, 27);
    }

    private static void key(DrawContext g, MinecraftClient mc, String name, KeyBinding binding, int x, int y, int w) {
        g.fill(x, y, x + w, y + 18, binding.isPressed() ? 0xE0000000 | Config.get.accent : 0x90101018);
        g.drawCenteredTextWithShadow(mc.textRenderer, name, x + w / 2, y + 5, 0xFFFFFFFF);
    }
}
