package dev.horrorwarden.registry;

import dev.horrorwarden.HorrorWardenMod;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class ModSounds {
public static final SoundEvent EMERGE = register("entity.horror_warden.emerge");
public static final SoundEvent ROAR = register("entity.horror_warden.roar");
public static final SoundEvent SONIC_CHARGE = register("entity.horror_warden.sonic_charge");
public static final SoundEvent SONIC_BOOM = register("entity.horror_warden.sonic_boom");
public static final SoundEvent ATTACK_IMPACT = register("entity.horror_warden.attack_impact");
public static final SoundEvent AMBIENT = register("entity.horror_warden.ambient");
public static final SoundEvent HURT = register("entity.horror_warden.hurt");
public static final SoundEvent DEATH = register("entity.horror_warden.death");
public static final SoundEvent STEP = register("entity.horror_warden.step");

private ModSounds() {
}

private static SoundEvent register(String path) {
    Identifier id = HorrorWardenMod.id(path);
    return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
}

public static void init() {
}
}