package dev.horrorwarden.client;

import dev.horrorwarden.registry.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class HorrorWardenClient implements ClientModInitializer {
@Override
public void onInitializeClient() {
    EntityModelLayerRegistry.registerModelLayer(HorrorWardenModel.LAYER, HorrorWardenModel::getTexturedModelData);
    EntityRendererRegistry.register(ModEntities.HORROR_WARDEN, HorrorWardenRenderer::new);
}
}