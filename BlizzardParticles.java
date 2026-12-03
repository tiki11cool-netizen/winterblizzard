package com.winter.blizzard.client;

import com.winter.blizzard.BlizzardConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.concurrent.ThreadLocalRandom;

/** Client side: wind-driven snowflakes around the player while the sky is visible. */
public final class BlizzardParticles {
    /** Horizontal spawn radius in blocks. */
    private static final int RADIUS = 16;
    /** Flakes spawn from BELOW blocks under to ABOVE blocks over the player. */
    private static final int BELOW = 3;
    private static final int ABOVE = 10;
    /** One burst every BURST_INTERVAL client ticks, PARTICLES_PER_BURST flakes each. */
    private static final int BURST_INTERVAL = 2;
    private static final int PARTICLES_PER_BURST = 24;

    private static int tickCounter;

    private BlizzardParticles() {
    }

    public static void tick(MinecraftClient client) {
        ClientWorld world = client.world;
        ClientPlayerEntity player = client.player;
        if (world == null || player == null || client.isPaused() || !BlizzardConfig.isEnabled()) {
            return;
        }
        if (world.getRegistryKey() != World.OVERWORLD) {
            return;
        }
        if (++tickCounter % BURST_INTERVAL != 0) {
            return;
        }
        if (!world.isSkyVisible(BlockPos.ofFloored(player.getX(), player.getEyeY(), player.getZ()))) {
            return;
        }

        // Slowly turning wind with gusts.
        double t = world.getTime() * 0.004;
        double angle = t + Math.sin(t * 1.7) * 1.2;
        double speed = 0.22 + 0.08 * Math.sin(t * 3.1);
        double windX = Math.cos(angle) * speed;
        double windZ = Math.sin(angle) * speed;

        ThreadLocalRandom random = ThreadLocalRandom.current();
        double px = player.getX();
        double py = player.getY();
        double pz = player.getZ();

        for (int i = 0; i < PARTICLES_PER_BURST; i++) {
            double x = px + (random.nextDouble() * 2 - 1) * RADIUS;
            double z = pz + (random.nextDouble() * 2 - 1) * RADIUS;
            double y = py - BELOW + random.nextDouble() * (BELOW + ABOVE);

            // no flakes under roofs, trees or inside caves
            int roofY = world.getTopY(Heightmap.Type.MOTION_BLOCKING, MathHelper.floor(x), MathHelper.floor(z));
            if (y < roofY) {
                continue;
            }

            world.addParticleClient(ParticleTypes.SNOWFLAKE, x, y, z,
                    windX + (random.nextDouble() - 0.5) * 0.08,
                    -0.04 - random.nextDouble() * 0.06,
                    windZ + (random.nextDouble() - 0.5) * 0.08);
        }
    }
}
