package dev.horrorwarden;

import dev.horrorwarden.api.HorrorWardenApi;
import dev.horrorwarden.command.WardenCommands;
import dev.horrorwarden.compat.ShriekerHook;
import dev.horrorwarden.registry.ModEntities;
import dev.horrorwarden.registry.ModItems;
import dev.horrorwarden.registry.ModSounds;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HorrorWardenMod implements ModInitializer {
public static final String MOD_ID = "horrorwarden";
public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

public static Identifier id(String path) {
    return Identifier.of(MOD_ID, path);
}

@Override
public void onInitialize() {
    ModSounds.init();
    ModEntities.init();
    ModItems.init();
    HorrorWardenApi.init();
    WardenCommands.register();
    ShriekerHook.init();
    LOGGER.info("Horror Warden loaded");
}
}