package dev.horrorwarden.client;

import dev.horrorwarden.HorrorWardenMod;
import dev.horrorwarden.entity.HorrorWardenEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class HorrorWardenRenderer extends MobEntityRenderer<HorrorWardenEntity, HorrorWardenRenderState, HorrorWardenModel> {
    private static final Identifier TEXTURE =
            Identifier.of(HorrorWardenMod.MOD_ID, "textures/entity/horror_warden.png");

    public HorrorWardenRenderer(EntityRendererFactory.Context context) {
        super(context, new HorrorWardenModel(context.getPart(HorrorWardenModel.LAYER)), 1.2f);
        this.addFeature(new HorrorWardenGlowFeatureRenderer(this));
    }

    @Override
    public Identifier getTexture(HorrorWardenRenderState state) {
        return TEXTURE;
    }

    @Override
    public HorrorWardenRenderState createRenderState() {
        return new HorrorWardenRenderState();
    }

    @Override
    public void updateRenderState(HorrorWardenEntity entity, HorrorWardenRenderState state, float tickDelta) {
        super.updateRenderState(entity, state, tickDelta);
        state.phase = entity.getPhase();
        state.phaseTime = entity.getPhaseTicks() + tickDelta;
        state.enraged = entity.isEnraged();
    }

    @Override
    protected float getLyingAngle(HorrorWardenRenderState state) {
        return 0.0f;
    }
}