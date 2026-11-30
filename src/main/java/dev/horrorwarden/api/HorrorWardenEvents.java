package dev.horrorwarden.api;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

public final class HorrorWardenEvents {
private HorrorWardenEvents() {
}

@FunctionalInterface
public interface BeforeSummon {
    boolean allow(ServerWorld world, BlockPos origin, @Nullable Entity trigger, boolean force);
}

public static final Event<BeforeSummon> BEFORE_SUMMON = EventFactory.createArrayBacked(
        BeforeSummon.class,
        callbacks -> (world, origin, trigger, force) -> {
            for (BeforeSummon cb : callbacks) {
                if (!cb.allow(world, origin, trigger, force)) {
                    return false;
                }
            }
            return true;
        }
);
}