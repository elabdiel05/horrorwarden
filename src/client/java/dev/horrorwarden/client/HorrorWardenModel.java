package dev.horrorwarden.client;

import dev.horrorwarden.HorrorWardenMod;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.math.MathHelper;

/*
 * Mapa UV (128x128):
 * left_leg 0,0 | right_leg 30,0 | hump 60,0 | core 60,20 | body 0,28
 * jaw_left 60,34 | jaw_right 78,34 | head 0,62
 * left_arm 0,92 | right_arm 26,92 | left_forearm 52,92 | right_forearm 82,92
 */
public final class HorrorWardenModel extends EntityModel<HorrorWardenRenderState> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(HorrorWardenMod.id("horror_warden"), "main");

    private static final float DEG = (float) Math.PI / 180.0f;

    private final ModelPart base;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;
    private final ModelPart body;
    private final ModelPart hump;
    private final ModelPart core;
    private final ModelPart head;
    private final ModelPart jawLeft;
    private final ModelPart jawRight;
    private final ModelPart leftArm;
    private final ModelPart leftForearm;
    private final ModelPart rightArm;
    private final ModelPart rightForearm;

    public HorrorWardenModel(ModelPart root) {
        super(root);
        this.base = root.getChild("base");
        this.leftLeg = this.base.getChild("left_leg");
        this.rightLeg = this.base.getChild("right_leg");
        this.body = this.base.getChild("body");
        this.hump = this.body.getChild("hump");
        this.core = this.body.getChild("core");
        this.head = this.body.getChild("head");
        this.jawLeft = this.head.getChild("jaw_left");
        this.jawRight = this.head.getChild("jaw_right");
        this.leftArm = this.body.getChild("left_arm");
        this.leftForearm = this.leftArm.getChild("left_forearm");
        this.rightArm = this.body.getChild("right_arm");
        this.rightForearm = this.rightArm.getChild("right_forearm");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();

        ModelPartData base = root.addChild("base", ModelPartBuilder.create(), ModelTransform.pivot(0.0f, 24.0f, 0.0f));

        base.addChild("left_leg",
                ModelPartBuilder.create().uv(0, 0).cuboid(-3.5f, 0.0f, -3.5f, 7.0f, 18.0f, 7.0f),
                ModelTransform.pivot(5.0f, -18.0f, 0.0f));
        base.addChild("right_leg",
                ModelPartBuilder.create().uv(30, 0).cuboid(-3.5f, 0.0f, -3.5f, 7.0f, 18.0f, 7.0f),
                ModelTransform.pivot(-5.0f, -18.0f, 0.0f));

        ModelPartData body = base.addChild("body",
                ModelPartBuilder.create().uv(0, 28).cuboid(-9.0f, -22.0f, -5.0f, 18.0f, 22.0f, 10.0f),
                ModelTransform.pivot(0.0f, -18.0f, 0.0f));

        body.addChild("hump",
                ModelPartBuilder.create().uv(60, 0).cuboid(-6.0f, -8.0f, 0.0f, 12.0f, 10.0f, 8.0f),
                ModelTransform.pivot(0.0f, -14.0f, 5.0f));
        body.addChild("core",
                ModelPartBuilder.create().uv(60, 20).cuboid(-4.0f, -4.0f, -1.5f, 8.0f, 8.0f, 3.0f),
                ModelTransform.pivot(0.0f, -10.0f, -5.0f));

        ModelPartData head = body.addChild("head",
                ModelPartBuilder.create().uv(0, 62).cuboid(-7.0f, -14.0f, -7.0f, 14.0f, 14.0f, 14.0f),
                ModelTransform.pivot(0.0f, -22.0f, -1.0f));
        head.addChild("jaw_left",
                ModelPartBuilder.create().uv(60, 34).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 6.0f, 4.0f),
                ModelTransform.pivot(4.5f, -3.0f, -5.5f));
        head.addChild("jaw_right",
                ModelPartBuilder.create().uv(78, 34).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 6.0f, 4.0f),
                ModelTransform.pivot(-4.5f, -3.0f, -5.5f));

        ModelPartData leftArm = body.addChild("left_arm",
                ModelPartBuilder.create().uv(0, 92).cuboid(-3.0f, -3.0f, -3.0f, 6.0f, 18.0f, 6.0f),
                ModelTransform.pivot(12.0f, -18.0f, 0.0f));
        leftArm.addChild("left_forearm",
                ModelPartBuilder.create().uv(52, 92).cuboid(-3.5f, 0.0f, -3.5f, 7.0f, 20.0f, 7.0f),
                ModelTransform.pivot(0.0f, 15.0f, 0.0f));

        ModelPartData rightArm = body.addChild("right_arm",
                ModelPartBuilder.create().uv(26, 92).cuboid(-3.0f, -3.0f, -3.0f, 6.0f, 18.0f, 6.0f),
                ModelTransform.pivot(-12.0f, -18.0f, 0.0f));
        rightArm.addChild("right_forearm",
                ModelPartBuilder.create().uv(82, 92).cuboid(-3.5f, 0.0f, -3.5f, 7.0f, 20.0f, 7.0f),
                ModelTransform.pivot(0.0f, 15.0f, 0.0f));

        return TexturedModelData.of(data, 128, 128);
    }

    private static float lerp(float t, float a, float b) {
        return a + (b - a) * MathHelper.clamp(t, 0.0f, 1.0f);
    }

    private void jaws(float open) {
        this.jawLeft.roll = -0.05f - open * 0.6f;
        this.jawRight.roll = 0.05f + open * 0.6f;
    }

    @Override
    public void setAngles(HorrorWardenRenderState state) {
        super.setAngles(state);

        final float t = state.phaseTime;
        final float age = state.age;
        final float amp = Math.min(state.limbAmplitudeMultiplier, 1.0f);
        final float swing = MathHelper.cos(state.limbFrequency * 0.6662f) * amp;
        final float breathe = MathHelper.sin(age * 0.08f);

        this.head.pitch = state.pitch * DEG - 0.15f;
        this.head.yaw = MathHelper.clamp(state.yawDegrees, -50.0f, 50.0f) * DEG;
        this.body.pitch = 0.25f + breathe * 0.03f;
        this.hump.pitch = breathe * 0.04f;
        this.leftLeg.pitch = swing * 1.1f;
        this.rightLeg.pitch = -swing * 1.1f;
        this.leftArm.pitch = swing * 0.55f;
        this.rightArm.pitch = -swing * 0.55f;
        this.leftArm.roll = -0.12f;
        this.rightArm.roll = 0.12f;
        this.leftForearm.pitch = -0.3f;
        this.rightForearm.pitch = -0.3f;
        this.jaws(0.0f);
        if (state.enraged) {
            this.body.pitch += 0.15f;
            this.leftForearm.pitch -= 0.2f;
            this.rightForearm.pitch -= 0.2f;
        }

        switch (state.phase) {
            case EMERGING -> {
                float p = MathHelper.clamp(t / 60.0f, 0.0f, 1.0f);
                float e = 1.0f - (1.0f - p) * (1.0f - p);
                float open = MathHelper.clamp((p - 0.55f) / 0.4f, 0.0f, 1.0f);
                this.base.pivotY = 24.0f + (1.0f - e) * 42.0f;
                this.body.pitch = 0.25f + (1.0f - e) * 0.9f;
                this.leftArm.pitch = -2.4f * (1.0f - e);
                this.rightArm.pitch = -2.4f * (1.0f - e);
                this.leftArm.roll = -(0.12f + 0.5f * (1.0f - e));
                this.rightArm.roll = 0.12f + 0.5f * (1.0f - e);
                this.head.pitch = -0.7f * open;
                this.jaws(open);
            }
            case STALK -> {
            }
            case CHARGE_WINDUP -> {
                float p = MathHelper.clamp(t / 20.0f, 0.0f, 1.0f);
                this.body.pitch = 0.25f + 0.5f * p;
                this.head.pitch = 0.3f * p;
                this.leftArm.pitch = 0.8f * p;
                this.rightArm.pitch = 0.8f * p;
                this.rightLeg.pitch = -0.6f * MathHelper.sin(t * 0.9f) * p;
                this.jaws(p * 0.8f);
            }
            case CHARGING -> {
                float stride = MathHelper.cos(age * 1.15f);
                this.body.pitch = 0.45f;
                this.head.pitch = -0.25f;
                this.leftArm.pitch = -0.85f + stride * 0.45f;
                this.rightArm.pitch = -0.85f - stride * 0.45f;
                this.leftArm.roll = -0.18f;
                this.rightArm.roll = 0.18f;
                this.leftForearm.pitch = -0.65f;
                this.rightForearm.pitch = -0.65f;
                this.leftLeg.pitch = stride * 1.0f;
                this.rightLeg.pitch = -stride * 1.0f;
                this.jaws(0.75f);
            }
            case SONIC_WINDUP -> {
                float p = MathHelper.clamp(t / 30.0f, 0.0f, 1.0f);
                this.body.pitch = 0.25f - 0.45f * p;
                this.head.pitch = -0.6f * p;
                this.leftArm.pitch = -0.4f * p;
                this.rightArm.pitch = -0.4f * p;
                this.leftArm.roll = -(0.12f + 1.0f * p);
                this.rightArm.roll = 0.12f + 1.0f * p;
                this.core.pivotZ -= 1.5f * p * (0.5f + 0.5f * MathHelper.sin(t * 1.2f));
                this.jaws(p);
            }
            case SONIC_FIRE -> {
                float p = MathHelper.clamp(t / 10.0f, 0.0f, 1.0f);
                this.body.pitch = -0.2f + 0.5f * p;
                this.head.pitch = 0.05f;
                this.leftArm.pitch = -1.0f;
                this.rightArm.pitch = -1.0f;
                this.leftArm.roll = -0.2f;
                this.rightArm.roll = 0.2f;
                this.core.pivotZ -= 1.5f;
                this.jaws(1.0f);
            }
            case MELEE -> {
                float a;
                if (t < 4.0f) {
                    a = lerp(t / 4.0f, 0.0f, -2.6f);
                } else if (t < 7.0f) {
                    a = lerp((t - 4.0f) / 3.0f, -2.6f, 0.5f);
                } else {
                    a = lerp((t - 7.0f) / 5.0f, 0.5f, 0.0f);
                }
                this.rightArm.pitch = a;
                this.rightForearm.pitch = -0.4f;
                this.leftArm.pitch = -0.4f;
                this.body.pitch = 0.25f - a * 0.12f;
                this.jaws(0.5f);
            }
            case RECOVER -> {
                float p = MathHelper.clamp(t / 40.0f, 0.0f, 1.0f);
                this.body.pitch = lerp(p, 0.9f, 0.25f);
                this.head.pitch = lerp(p, 0.5f, 0.0f);
                this.leftArm.pitch = 0.3f;
                this.rightArm.pitch = 0.3f;
                this.body.roll = MathHelper.sin(age * 0.3f) * 0.06f * (1.0f - p);
            }
            case DYING -> {
                float d = MathHelper.clamp(state.deathTime / 50.0f, 0.0f, 1.0f);
                this.base.pivotY = 24.0f + 9.0f * d + MathHelper.clamp((d - 0.6f) / 0.4f, 0.0f, 1.0f) * 20.0f;
                this.leftLeg.pitch = -1.1f * d;
                this.rightLeg.pitch = -1.1f * d;
                this.body.pitch = 0.25f + 1.0f * d;
                this.head.pitch = 0.6f * d;
                this.leftArm.pitch = 0.3f;
                this.rightArm.pitch = 0.3f;
                this.jaws(0.4f * d);
            }
        }
    }
}