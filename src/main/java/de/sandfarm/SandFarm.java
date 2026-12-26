package de.sandfarm;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;

public class SandFarm implements ClientModInitializer {
    private enum State { OFF, RTP, WAIT_TP, LAND, SEARCH, WALK, MINE, COLLECT, SELL }

    private static State state = State.OFF;

    private Config config;
    private BlockPos target;
    private Vec3d rtpStart;
    private int timer;          // Ticks im aktuellen Zustand
    private int rtpFails;
    private double bestDistance;
    private int stuckTicks;
    private float lastHealth;
    private final Set<BlockPos> skipped = new HashSet<>();

    /** Vom Mixin abgefragt, damit Vanilla den Abbau nicht abbricht. */
    public static boolean isMining() {
        return state == State.MINE;
    }

    @Override
    public void onInitializeClient() {
        config = Config.load();
        KeyBinding toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.sandfarm.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J,
                KeyBinding.Category.create(Identifier.of("sandfarm", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.wasPressed()) {
                if (state == State.OFF) start(client);
                else stop(client, "Gestoppt.");
            }
            if (state != State.OFF) tick(client);
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            releaseKeys(client);
            state = State.OFF;
        });
    }

    private void start(MinecraftClient client) {
        if (client.player == null) return;
        config = Config.load();
        rtpFails = 0;
        skipped.clear();
        lastHealth = client.player.getHealth();
        say(client, "Gestartet. J zum Stoppen.");
        setState(State.SEARCH);
    }

    private void stop(MinecraftClient client, String reason) {
        releaseKeys(client);
        if (client.interactionManager != null) client.interactionManager.cancelBlockBreaking();
        state = State.OFF;
        say(client, reason);
    }

    private void setState(State next) {
        state = next;
        timer = 0;
        stuckTicks = 0;
        bestDistance = Double.MAX_VALUE;
    }

    private void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null || client.interactionManager == null) return;

        // Bei Schaden oder wenig Leben sofort aufhoeren
        float health = player.getHealth();
        if (health < lastHealth || health <= config.minHealth) {
            stop(client, "Abgebrochen: Schaden oder wenig Leben!");
            return;
        }
        lastHealth = health;

        // Solange ein Inventar/Server-Menue offen ist: pausieren
        if (client.currentScreen instanceof HandledScreen<?>) {
            releaseKeys(client);
            return;
        }

        releaseKeys(client);
        timer++;

        if (isInventoryFull(player) && state != State.SELL
                && state != State.WAIT_TP && state != State.LAND) {
            client.interactionManager.cancelBlockBreaking();
            player.networkHandler.sendChatCommand(config.sellCommand);
            setState(State.SELL);
            return;
        }

        switch (state) {
            case RTP -> {
                rtpStart = player.getEntityPos();
                player.networkHandler.sendChatCommand(config.rtpCommand);
                setState(State.WAIT_TP);
            }
            case WAIT_TP -> {
                double dx = player.getX() - rtpStart.x;
                double dz = player.getZ() - rtpStart.z;
                if (dx * dx + dz * dz > 50 * 50) {
                    rtpFails = 0;
                    skipped.clear();
                    setState(State.LAND);
                } else if (timer > config.rtpTimeoutSeconds * 20) {
                    if (++rtpFails >= 3) stop(client, "/" + config.rtpCommand + " klappt nicht (3 Versuche).");
                    else setState(State.RTP);
                }
            }
            case LAND -> {
                // Chunks laden lassen
                if (timer > 60 && player.isOnGround()) setState(State.SEARCH);
                else if (timer > 400) setState(State.RTP);
            }
            case SEARCH -> {
                target = findSand(client);
                if (target != null) setState(State.WALK);
                else if (timer > 20) setState(State.RTP);
            }
            case WALK -> walk(client);
            case MINE -> mine(client);
            case COLLECT -> {
                // Kurz zur Abbaustelle laufen, um den Sand einzusammeln
                if (timer > 20 || horizontalDistance(player, target) < 0.6 || !isSafeAhead(client, target)) {
                    setState(State.SEARCH);
                } else {
                    lookAt(player, Vec3d.ofCenter(target));
                    moveForward(client, player);
                }
            }
            case SELL -> {
                if (timer > 60) {
                    if (isInventoryFull(player)) stop(client, "Inventar noch voll. Verkaufsbefehl pruefen.");
                    else setState(State.SEARCH);
                }
            }
            default -> { }
        }
    }

    private void walk(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (!isSand(client.world.getBlockState(target))) {
            setState(State.SEARCH);
            return;
        }
        double distance = horizontalDistance(player, target);
        if (distance < 2.0 && canReach(client, target)) {
            setState(State.MINE);
            return;
        }
        if (distance < bestDistance - 0.2) {
            bestDistance = distance;
            stuckTicks = 0;
        } else {
            stuckTicks++;
        }
        if (stuckTicks > 60 || !isSafeAhead(client, target)) {
            skipped.add(target);
            setState(State.SEARCH);
            return;
        }
        lookAt(player, Vec3d.ofCenter(target));
        moveForward(client, player);
    }

    private void mine(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (!isSand(client.world.getBlockState(target))) {
            setState(State.COLLECT);
            return;
        }
        if (timer > 100 || !canReach(client, target)) {
            skipped.add(target);
            client.interactionManager.cancelBlockBreaking();
            setState(State.SEARCH);
            return;
        }
        selectShovel(player);
        lookAt(player, Vec3d.ofCenter(target).add(0, 0.45, 0));
        client.interactionManager.updateBlockBreakingProgress(target, Direction.UP);
        player.swingHand(Hand.MAIN_HAND);
    }

    private BlockPos findSand(MinecraftClient client) {
        BlockPos origin = client.player.getBlockPos();
        int r = config.searchRadius;
        BlockPos best = null;
        double bestSq = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.iterate(origin.add(-r, -3, -r), origin.add(r, 2, r))) {
            if (!isSand(client.world.getBlockState(pos))) continue;
            if (skipped.contains(pos) || pos.equals(origin.down())) continue;
            if (!client.world.getBlockState(pos.up()).isAir()) continue;
            if (hasFluidNearby(client, pos)) continue;
            double sq = pos.getSquaredDistance(origin);
            if (sq < bestSq) {
                bestSq = sq;
                best = pos.toImmutable();
            }
        }
        return best;
    }

    private boolean hasFluidNearby(MinecraftClient client, BlockPos pos) {
        for (Direction d : Direction.values()) {
            if (!client.world.getFluidState(pos.offset(d)).isEmpty()) return true;
        }
        return false;
    }

    /** Ist einen Block weiter Boden da (max. 3 tief) und keine Lava / kein Wasser? */
    private boolean isSafeAhead(MinecraftClient client, BlockPos goal) {
        ClientPlayerEntity player = client.player;
        Vec3d dir = Vec3d.ofCenter(goal).subtract(player.getEntityPos()).multiply(1, 0, 1);
        if (dir.lengthSquared() < 0.01) return true;
        Vec3d ahead = player.getEntityPos().add(dir.normalize());
        BlockPos pos = BlockPos.ofFloored(ahead.x, player.getY() + 0.1, ahead.z);
        for (int down = 0; down <= 3; down++) {
            BlockPos check = pos.down(down);
            if (client.world.getFluidState(check).isIn(FluidTags.LAVA)
                    || client.world.getFluidState(check).isIn(FluidTags.WATER)) return false;
            BlockState s = client.world.getBlockState(check);
            if (s.isOf(Blocks.CACTUS)) return false;
            if (!s.getCollisionShape(client.world, check).isEmpty()) return true;
        }
        return false;
    }

    private boolean canReach(MinecraftClient client, BlockPos pos) {
        Vec3d eye = client.player.getEyePos();
        Vec3d point = Vec3d.ofCenter(pos).add(0, 0.45, 0);
        if (eye.squaredDistanceTo(point) > 4.0 * 4.0) return false;
        BlockHitResult hit = client.world.raycast(new RaycastContext(eye, Vec3d.ofCenter(pos),
                RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, client.player));
        return hit.getBlockPos().equals(pos);
    }

    private static boolean isSand(BlockState state) {
        return state.isOf(Blocks.SAND) || state.isOf(Blocks.RED_SAND);
    }

    private static boolean isInventoryFull(ClientPlayerEntity player) {
        for (ItemStack stack : player.getInventory().getMainStacks()) {
            if (stack.isEmpty()) return false;
            if ((stack.isOf(Items.SAND) || stack.isOf(Items.RED_SAND))
                    && stack.getCount() < stack.getMaxCount()) return false;
        }
        return true;
    }

    /** Waehlt eine Schaufel aus der Hotbar; fast kaputte werden geschont. */
    private static void selectShovel(ClientPlayerEntity player) {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.isIn(ItemTags.SHOVELS) && stack.getMaxDamage() - stack.getDamage() > 10) {
                player.getInventory().setSelectedSlot(i);
                return;
            }
        }
        // Keine brauchbare Schaufel: nicht mit einer fast kaputten weiterarbeiten
        if (player.getMainHandStack().isDamageable()) {
            for (int i = 0; i < 9; i++) {
                if (!player.getInventory().getStack(i).isDamageable()) {
                    player.getInventory().setSelectedSlot(i);
                    return;
                }
            }
        }
    }

    private static double horizontalDistance(ClientPlayerEntity player, BlockPos pos) {
        double dx = pos.getX() + 0.5 - player.getX();
        double dz = pos.getZ() + 0.5 - player.getZ();
        return Math.sqrt(dx * dx + dz * dz);
    }

    private static void lookAt(ClientPlayerEntity player, Vec3d point) {
        Vec3d d = point.subtract(player.getEyePos());
        double flat = Math.sqrt(d.x * d.x + d.z * d.z);
        player.setYaw((float) (MathHelper.atan2(d.z, d.x) * 180.0 / Math.PI) - 90.0f);
        player.setPitch((float) -(MathHelper.atan2(d.y, flat) * 180.0 / Math.PI));
    }

    private static void moveForward(MinecraftClient client, ClientPlayerEntity player) {
        client.options.forwardKey.setPressed(true);
        if (player.horizontalCollision) client.options.jumpKey.setPressed(true);
    }

    private static void releaseKeys(MinecraftClient client) {
        client.options.forwardKey.setPressed(false);
        client.options.jumpKey.setPressed(false);
    }

    private static void say(MinecraftClient client, String message) {
        if (client.player != null) client.player.sendMessage(Text.literal("[SandFarm] " + message), false);
    }
}
