package de.example.crystal;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** Automatik-Funktionen. Laufen ausschließlich in einer eigenen Singleplayer-Welt. */
public final class Cheats {
    private static int cooldown = 0;
    private static int totemWait = 0;

    public static boolean allowed(MinecraftClient client) {
        // isRemote() ist true, sobald die Welt im LAN geöffnet wurde
        return client.isIntegratedServerRunning()
                && client.getServer() != null
                && !client.getServer().isRemote();
    }

    public static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null || client.interactionManager == null) return;
        if (!allowed(client)) return;
        // Läuft über den eingebauten Server der eigenen Welt
        var server = client.getServer();
        var uuid = player.getUuid();
        server.execute(() -> ServerCheats.apply(server.getPlayerManager().getPlayer(uuid)));

        if (player.isSpectator() || client.currentScreen != null) return;
        if (Config.Toggle.AUTO_SPRINT.on && client.options.forwardKey.isPressed() && !player.isSneaking()) {
            player.setSprinting(true);
        }

        if (Config.Toggle.AUTO_TOTEM.on) totem(client, player);
        if (Config.Toggle.AUTO_FARM.on && --cooldown <= 0) farm(client, player);
    }

    private static void totem(MinecraftClient client, ClientPlayerEntity player) {
        if (player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
            totemWait = 0;
            return;
        }
        if (totemWait++ < Config.Value.TOTEM_DELAY.value) return;
        if (player.currentScreenHandler != player.playerScreenHandler) return;
        if (!player.currentScreenHandler.getCursorStack().isEmpty()) return;
        if (player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;

        PlayerInventory inventory = player.getInventory();
        for (int i = 0; i < 36; i++) {
            if (!inventory.getStack(i).isOf(Items.TOTEM_OF_UNDYING)) continue;
            int slot = i < 9 ? i + 36 : i;
            client.interactionManager.clickSlot(
                    player.playerScreenHandler.syncId, slot, 40, SlotActionType.SWAP, player);
            return;
        }
    }

    /** Pro Durchlauf eine Aktion: erst leeres Ackerland bepflanzen, sonst reife Pflanze ernten. */
    private static void farm(MinecraftClient client, ClientPlayerEntity player) {
        BlockPos center = player.getBlockPos();
        int range = Config.Value.FARM_RANGE.value;
        int seedSlot = findSeed(player.getInventory());
        BlockPos ripe = null;

        for (BlockPos pos : BlockPos.iterate(center.add(-range, -1, -range), center.add(range, 1, range))) {
            if (player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(pos)) > range * range + 1) continue;
            BlockState state = client.world.getBlockState(pos);
            BlockPos below = pos.down();

            if (seedSlot >= 0 && state.isAir() && client.world.getBlockState(below).isOf(Blocks.FARMLAND)) {
                player.getInventory().setSelectedSlot(seedSlot);
                BlockHitResult hit = new BlockHitResult(
                        Vec3d.ofCenter(below).add(0, 0.5, 0), Direction.UP, below, false);
                client.interactionManager.interactBlock(player, Hand.MAIN_HAND, hit);
                player.swingHand(Hand.MAIN_HAND);
                cooldown = Config.Value.FARM_DELAY.value;
                return;
            }
            if (ripe == null && state.getBlock() instanceof CropBlock crop && crop.isMature(state)) {
                ripe = pos.toImmutable();
            }
        }

        if (ripe != null) {
            client.interactionManager.attackBlock(ripe, Direction.UP);
            player.swingHand(Hand.MAIN_HAND);
            cooldown = Config.Value.FARM_DELAY.value;
        }
    }

    private static int findSeed(PlayerInventory inventory) {
        Item[] seeds = {Items.WHEAT_SEEDS, Items.CARROT, Items.POTATO, Items.BEETROOT_SEEDS};
        for (int i = 0; i < 9; i++) {
            for (Item seed : seeds) {
                if (inventory.getStack(i).isOf(seed)) return i;
            }
        }
        return -1;
    }
}
