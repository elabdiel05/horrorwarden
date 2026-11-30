package dev.horrorwarden.client;

import dev.horrorwarden.HorrorWardenMod;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class HorrorWardenGlowFeatureRenderer extends FeatureRenderer<HorrorWardenRenderState, HorrorWardenModel> {
    private static final Identifier GLOW =
            Identifier.of(HorrorWardenMod.MOD_ID, "textures/entity/horror_warden_glow.png");

    public HorrorWardenGlowFeatureRenderer(FeatureRendererContext<HorrorWardenRenderState, HorrorWardenModel> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                       HorrorWardenRenderState state, float limbAngle, float limbDistance) {
        VertexConsumer consumer = vertexConsumers.getBuffer(RenderLayer.getEyes(GLOW));
        this.getContextModel().render(matrices, consumer, LightmapTextureManager.MAX_LIGHT_COORDINATE, OverlayTexture.DEFAULT_UV);
    }
}