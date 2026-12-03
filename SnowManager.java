package com.winter.blizzard;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SnowBlock;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Heightmap;
import net.minecraft.world.LightType;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Server side: snow slowly piles up around players (layers 1..7) and walking on it
 * tramples the layer under the player's feet. Runs in the Overworld only.
 */
public final class SnowManager {
    /** Horizontal radius (blocks) around each player where snow accumulates. */
    private static final int RADIUS = 24;
    /** Accumulation runs once every N server ticks. */
    private static final int ACCUMULATE_INTERVAL = 5;
    /** Random columns tried per player per accumulation step. */
    private static final int ATTEMPTS_PER_STEP = 8;
    /** Highest layer this mod builds (8 layers would be a full block). */
    private static final int MAX_LAYERS = 7;

    /** Block each player stood in on the previous tick (server thread only). */
    private static final Map<UUID, BlockPos> LAST_POS = new HashMap<>();

    private SnowManager() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(SnowManager::onServerTick);
    }

    private static void onServerTick(MinecraftServer server) {
        if (!BlizzardConfig.isEnabled()) {
            LAST_POS.clear();
            return;
        }

        ServerWorld world = server.getOverworld();
        if (world == null) {
            return;
        }

        long time = world.getTime();
        boolean accumulate = time % ACCUMULATE_INTERVAL == 0;

        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator()) {
                continue;
            }
            trample(world, player);
            if (accumulate && isOutdoors(world, player)) {
                accumulate(world, player);
            }
        }

        if (time % 200 == 0) {
            prune(server);
        }
    }

    private static boolean isOutdoors(ServerWorld world, ServerPlayerEntity player) {
        return world.isSkyVisible(BlockPos.ofFloored(player.getX(), player.getEyeY(), player.getZ()));
    }

    // ---------------------------------------------------------------- footprints

    private static void trample(ServerWorld world, ServerPlayerEntity player) {
        BlockPos pos = player.getBlockPos().toImmutable();
        BlockPos last = LAST_POS.put(player.getUuid(), pos);

        // first tick, standing still, or teleported -> no footprint
        if (last == null || last.equals(pos) || !last.isWithinDistance(pos, 4.0)) {
            return;
        }
        if (!player.isOnGround() || player.hasVehicle() || player.getAbilities().flying) {
            return;
        }

        // The player's feet are inside the snow layer block they walk on.
        BlockState state = world.getBlockState(pos);
        if (!state.isOf(Blocks.SNOW)) {
            return;
        }

        int layers = state.get(SnowBlock.LAYERS);
        if (layers > 1) {
            world.setBlockState(pos, state.with(SnowBlock.LAYERS, layers - 1), Block.NOTIFY_ALL);
        } else {
            world.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
        }

        world.spawnParticles(ParticleTypes.SNOWFLAKE,
                player.getX(), player.getY() + 0.1, player.getZ(),
                6, 0.25, 0.05, 0.25, 0.04);
    }

    // ---------------------------------------------------------------- snow drifts

    private static void accumulate(ServerWorld world, ServerPlayerEntity player) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        int px = player.getBlockX();
        int pz = player.getBlockZ();

        for (int i = 0; i < ATTEMPTS_PER_STEP; i++) {
            int x = px + random.nextInt(-RADIUS, RADIUS + 1);
            int z = pz + random.nextInt(-RADIUS, RADIUS + 1);
            addLayer(world, x, z);
        }
    }

    private static void addLayer(ServerWorld world, int x, int z) {
        // First free position above the highest motion-blocking block (snow layers do not block motion,
        // so an existing snow layer is found exactly here, like in vanilla snowfall).
        int topY = world.getTopY(Heightmap.Type.MOTION_BLOCKING, x, z);
        if (topY <= world.getBottomY()) {
            return; // chunk is not loaded
        }

        BlockPos pos = new BlockPos(x, topY, z);
        BlockState state = world.getBlockState(pos);

        if (state.isOf(Blocks.SNOW)) {
            int layers = state.get(SnowBlock.LAYERS);
            if (layers < driftLimit(world, pos)) {
                world.setBlockState(pos, state.with(SnowBlock.LAYERS, layers + 1), Block.NOTIFY_ALL);
            }
            return;
        }

        // air, grass, ferns, flowers... may be covered; fluids and everything else may not
        boolean free = state.isAir() || (state.isReplaceable() && state.getFluidState().isEmpty());
        if (!free) {
            return;
        }

        BlockState snow = Blocks.SNOW.getDefaultState();
        if (!snow.canPlaceAt(world, pos)) {
            return;
        }
        if (world.getLightLevel(LightType.BLOCK, pos) > 11) {
            return; // vanilla snow melts next to bright light sources
        }
        world.setBlockState(pos, snow, Block.NOTIFY_ALL);
    }

    /** Smooth pseudo-noise decides how deep a drift may get; snow piles higher against walls. */
    private static int driftLimit(ServerWorld world, BlockPos pos) {
        double wave = Math.sin(pos.getX() * 0.11 + 1.3)
                + Math.sin(pos.getZ() * 0.09 + 4.1)
                + Math.sin((pos.getX() + pos.getZ()) * 0.045 + 2.2);
        int limit = (int) Math.round(3.5 + wave * 1.3);

        for (Direction direction : Direction.Type.HORIZONTAL) {
            BlockPos neighbor = pos.offset(direction);
            if (world.getBlockState(neighbor).isSolidBlock(world, neighbor)) {
                limit += 2;
                break;
            }
        }
        return Math.max(1, Math.min(MAX_LAYERS, limit));
    }

    private static void prune(MinecraftServer server) {
        if (LAST_POS.isEmpty()) {
            return;
        }
        Set<UUID> online = new HashSet<>();
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            online.add(player.getUuid());
        }
        LAST_POS.keySet().retainAll(online);
    }
}
