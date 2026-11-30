package dev.horrorwarden.api;

import dev.horrorwarden.entity.HorrorWardenEntity;
import dev.horrorwarden.registry.ModEntities;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class HorrorWardenApi {
public static final long COOLDOWN_TICKS = 1200L;
public static final double ALIVE_RADIUS = 64.0;
public static final double TARGET_RADIUS = 48.0;
public static final double MIN_SPAWN_DIST = 4.0;
public static final double MAX_SPAWN_DIST = 9.0;

private static final Map<RegistryKey<World>, Long> LAST_SUMMON = new HashMap<>();

private HorrorWardenApi() {
}

public static void init() {
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> LAST_SUMMON.clear());
}

public static boolean isOnCooldown(ServerWorld world) {
    Long last = LAST_SUMMON.get(world.getRegistryKey());
    return last != null && world.getTime() - last < COOLDOWN_TICKS;
}

public static boolean hasWardenNearby(ServerWorld world, BlockPos origin) {
    Vec3d c = Vec3d.ofCenter(origin);
    List<HorrorWardenEntity> found = world.getEntitiesByClass(
            HorrorWardenEntity.class,
            new Box(origin).expand(ALIVE_RADIUS),
            e -> e.isAlive() && e.squaredDistanceTo(c) <= ALIVE_RADIUS * ALIVE_RADIUS);
    return !found.isEmpty();
}

@Nullable
public static HorrorWardenEntity trySummon(ServerWorld world, BlockPos origin, @Nullable Entity trigger, boolean force) {
    if (!force) {
        if (isOnCooldown(world)) {
            return null;
        }
        if (hasWardenNearby(world, origin)) {
            return null;
        }
        if (!HorrorWardenEvents.BEFORE_SUMMON.invoker().allow(world, origin, trigger, false)) {
            return null;
        }
    }

    HorrorWardenEntity warden = ModEntities.HORROR_WARDEN.create(world, SpawnReason.EVENT);
    if (warden == null) {
        return null;
    }

    Vec3d spot = findSpawn(world, origin, warden);
    if (spot == null) {
        warden.discard();
        return null;
    }

    float yaw = (float) (MathHelper.atan2(origin.getZ() + 0.5 - spot.z, origin.getX() + 0.5 - spot.x) * 57.2957795) - 90.0f;
    warden.refreshPositionAndAngles(spot.x, spot.y, spot.z, yaw, 0.0f);
    warden.setHeadYaw(yaw);
    warden.setBodyYaw(yaw);
    warden.initialize(world, world.getLocalDifficulty(BlockPos.ofFloored(spot)), SpawnReason.EVENT, null);

    LivingEntity target = pickTarget(world, origin, trigger);
    if (target != null) {
        warden.setTarget(target);
    }

    world.spawnEntity(warden);
    LAST_SUMMON.put(world.getRegistryKey(), world.getTime());
    return warden;
}

@Nullable
private static LivingEntity pickTarget(ServerWorld world, BlockPos origin, @Nullable Entity trigger) {
    if (trigger instanceof LivingEntity living && living.isAlive()
            && !(living instanceof PlayerEntity p && (p.isCreative() || p.isSpectator()))) {
        return living;
    }
    return world.getClosestPlayer(origin.getX() + 0.5, origin.getY() + 0.5, origin.getZ() + 0.5, TARGET_RADIUS, true);
}

@Nullable
private static Vec3d findSpawn(ServerWorld world, BlockPos origin, HorrorWardenEntity probe) {
    Random r = world.getRandom();
    for (int attempt = 0; attempt < 40; attempt++) {
        double ang = r.nextDouble() * Math.PI * 2.0;
        double dist = MIN_SPAWN_DIST + r.nextDouble() * (MAX_SPAWN_DIST - MIN_SPAWN_DIST);
        int x = MathHelper.floor(origin.getX() + 0.5 + Math.cos(ang) * dist);
        int z = MathHelper.floor(origin.getZ() + 0.5 + Math.sin(ang) * dist);
        for (int dy = 4; dy >= -6; dy--) {
            BlockPos feet = new BlockPos(x, origin.getY() + dy, z);
            BlockPos below = feet.down();
            if (!world.getBlockState(below).isSideSolidFullSquare(world, below, Direction.UP)) {
                continue;
            }
            probe.refreshPositionAndAngles(x + 0.5, feet.getY(), z + 0.5, 0.0f, 0.0f);
            if (world.isSpaceEmpty(probe)) {
                return new Vec3d(x + 0.5, feet.getY(), z + 0.5);
            }
        }
    }
    return null;
}
}