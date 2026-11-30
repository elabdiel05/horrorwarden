package dev.horrorwarden.registry;

import dev.horrorwarden.HorrorWardenMod;
import dev.horrorwarden.entity.HorrorWardenEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;

public final class ModEntities {
public static final RegistryKey<EntityType<?>> HORROR_WARDEN_KEY =
        RegistryKey.of(RegistryKeys.ENTITY_TYPE, HorrorWardenMod.id("horror_warden"));

public static final EntityType<HorrorWardenEntity> HORROR_WARDEN = Registry.register(
        Registries.ENTITY_TYPE,
        HORROR_WARDEN_KEY,
        EntityType.Builder.create(HorrorWardenEntity::new, SpawnGroup.MONSTER)
                .dimensions(1.5f, 3.6f)
                .maxTrackingRange(16)
                .makeFireImmune()
                .build(HORROR_WARDEN_KEY)
);

private ModEntities() {
}

public static void init() {
    FabricDefaultAttributeRegistry.register(HORROR_WARDEN, HorrorWardenEntity.createAttributes());
}
}