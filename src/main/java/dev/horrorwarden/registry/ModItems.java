package dev.horrorwarden.registry;

import dev.horrorwarden.HorrorWardenMod;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;

public final class ModItems {
public static final RegistryKey<Item> HORROR_WARDEN_SPAWN_EGG_KEY =
        RegistryKey.of(RegistryKeys.ITEM, HorrorWardenMod.id("horror_warden_spawn_egg"));

public static final Item HORROR_WARDEN_SPAWN_EGG = Registry.register(
        Registries.ITEM,
        HORROR_WARDEN_SPAWN_EGG_KEY,
        new SpawnEggItem(ModEntities.HORROR_WARDEN, new Item.Settings().registryKey(HORROR_WARDEN_SPAWN_EGG_KEY))
);

private ModItems() {
}

public static void init() {
    ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS)
            .register(entries -> entries.add(HORROR_WARDEN_SPAWN_EGG));
}
}