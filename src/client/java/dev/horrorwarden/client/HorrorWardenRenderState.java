package dev.horrorwarden.client;

import dev.horrorwarden.entity.HorrorWardenEntity;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;

public class HorrorWardenRenderState extends LivingEntityRenderState {
public HorrorWardenEntity.Phase phase = HorrorWardenEntity.Phase.STALK;
public float phaseTime;
public boolean enraged;
}