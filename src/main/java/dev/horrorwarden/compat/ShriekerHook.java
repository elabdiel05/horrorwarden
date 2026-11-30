package dev.horrorwarden.compat;

import dev.horrorwarden.HorrorWardenMod;
import dev.horrorwarden.api.HorrorWardenApi;
import dev.horrorwarden.entity.HorrorWardenEntity;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

public final class ShriekerHook {
public static final String SHRIEKER_MOD_ID = "customshrieker";

private static boolean present;

private ShriekerHook() {
}

public static void init() {
    present = FabricLoader.getInstance().isModLoaded(SHRIEKER_MOD_ID);
    if (present) {
        HorrorWardenMod.LOGGER.info("Shrieker mod '{}' detectado: usa ShriekerHook.onShriek(...) para invocar al Horror Warden.", SHRIEKER_MOD_ID);
    }
}

public static boolean isPresent() {
    return present;
}

@Nullable
public static HorrorWardenEntity onShriek(ServerWorld world, BlockPos pos, @Nullable Entity trigger) {
    return HorrorWardenApi.trySummon(world, pos, trigger, false);
}
}