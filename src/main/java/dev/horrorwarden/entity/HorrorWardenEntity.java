package dev.horrorwarden.entity;

import dev.horrorwarden.registry.ModSounds;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityStatuses;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class HorrorWardenEntity extends HostileEntity {

public enum Phase {
    EMERGING(60),
    STALK(0),
    CHARGE_WINDUP(20),
    CHARGING(30),
    SONIC_WINDUP(30),
    SONIC_FIRE(10),
    MELEE(12),
    RECOVER(40),
    DYING(50);

    public final int duration;

    Phase(int duration) {
        this.duration = duration;
    }

    public static Phase byId(int id) {
        Phase[] values = values();
        return values[MathHelper.clamp(id, 0, values.length - 1)];
    }
}

private static final TrackedData<Integer> PHASE =
        DataTracker.registerData(HorrorWardenEntity.class, TrackedDataHandlerRegistry.INTEGER);

private static final float COOLDOWN_ENRAGED_MULT = 0.6f;
private static final double ENRAGED_SPEED_MULT = 1.35;
private static final double MELEE_START_SQ = 20.25;
private static final double MELEE_HIT_SQ = 25.0;
private static final double CHARGE_MIN_SQ = 36.0;
private static final double CHARGE_MAX_SQ = 484.0;
private static final double SONIC_MIN_SQ = 25.0;
private static final double SONIC_MAX_SQ = 28.0 * 28.0;
private static final double SONIC_RANGE = 28.0;
private static final double CHARGE_SPEED = 0.55;
private static final float CHARGE_DAMAGE = 16.0f;
private static final float SONIC_DAMAGE = 14.0f;
private static final float RECOVER_DAMAGE_MULT = 1.25f;
private static final double FOLLOW_RANGE = 40.0;
private static final int MELEE_BASE_CD = 30;
private static final int CHARGE_BASE_CD = 200;
private static final int SONIC_BASE_CD = 120;

private int phaseTicks;
private int meleeCd;
private int chargeCd;
private int sonicCd;
private boolean cachedSees;
private boolean enrageAnnounced;
private Vec3d chargeDir = Vec3d.ZERO;
private final Set<UUID> chargeHits = new HashSet<>();

public HorrorWardenEntity(EntityType<? extends HorrorWardenEntity> type, World world) {
    super(type, world);
    this.experiencePoints = 250;
    this.setPersistent();
}

public static DefaultAttributeContainer.Builder createAttributes() {
    return MobEntity.createMobAttributes()
            .add(EntityAttributes.MAX_HEALTH, 300.0)
            .add(EntityAttributes.MOVEMENT_SPEED, 0.30)
            .add(EntityAttributes.ATTACK_DAMAGE, 18.0)
            .add(EntityAttributes.ATTACK_KNOCKBACK, 1.5)
            .add(EntityAttributes.KNOCKBACK_RESISTANCE, 1.0)
            .add(EntityAttributes.ARMOR, 8.0)
            .add(EntityAttributes.FOLLOW_RANGE, FOLLOW_RANGE)
            .add(EntityAttributes.STEP_HEIGHT, 1.0);
}

@Override
protected void initDataTracker(DataTracker.Builder builder) {
    super.initDataTracker(builder);
    builder.add(PHASE, Phase.STALK.ordinal());
}

@Override
public void onTrackedDataSet(TrackedData<?> data) {
    super.onTrackedDataSet(data);
    if (PHASE.equals(data)) {
        this.phaseTicks = 0;
    }
}

@Override
public EntityData initialize(ServerWorldAccess world, LocalDifficulty difficulty, SpawnReason spawnReason, @Nullable EntityData entityData) {
    this.setPhase(Phase.EMERGING);
    return super.initialize(world, difficulty, spawnReason, entityData);
}

public Phase getPhase() {
    return Phase.byId(this.dataTracker.get(PHASE));
}

public int getPhaseTicks() {
    return this.phaseTicks;
}

private void setPhase(Phase phase) {
    this.dataTracker.set(PHASE, phase.ordinal());
    this.phaseTicks = 0;
}

public boolean isEnraged() {
    return this.getHealth() < this.getMaxHealth() * 0.5f;
}

private int cd(int base) {
    return this.isEnraged() ? Math.round(base * COOLDOWN_ENRAGED_MULT) : base;
}

@Override
protected boolean isImmobile() {
    Phase p = this.getPhase();
    return p == Phase.EMERGING
            || p == Phase.DYING
            || p == Phase.CHARGE_WINDUP
            || p == Phase.SONIC_WINDUP
            || p == Phase.SONIC_FIRE
            || p == Phase.MELEE
            || p == Phase.RECOVER
            || super.isImmobile();
}

@Override
public boolean canImmediatelyDespawn(double distanceSquared) {
    return false;
}

@Override
public void tick() {
    this.phaseTicks++;
    if (!this.getWorld().isClient() && this.isAlive() && this.getWorld() instanceof ServerWorld sw) {
        this.serverLogic(sw);
    }
    super.tick();
}

private void serverLogic(ServerWorld world) {
    Phase phase = this.getPhase();
    if (phase == Phase.EMERGING) {
        this.tickEmerging(world);
        return;
    }

    if (this.meleeCd > 0) this.meleeCd--;
    if (this.chargeCd > 0) this.chargeCd--;
    if (this.sonicCd > 0) this.sonicCd--;

    if (!this.enrageAnnounced && this.isEnraged()) {
        this.enrageAnnounced = true;
        this.playSound(ModSounds.ROAR, 3.0f, 0.8f);
    }

    this.updateTarget(world);
    LivingEntity target = this.getTarget();

    if (this.age % 5 == 0) {
        this.cachedSees = target != null && this.canSee(target);
    }

    switch (phase) {
        case STALK -> this.tickStalk(target);
        case CHARGE_WINDUP -> {
            if (target != null) this.faceTowards(target);
            if (this.phaseTicks >= Phase.CHARGE_WINDUP.duration) {
                Vec3d d = target != null
                        ? new Vec3d(target.getX() - this.getX(), 0.0, target.getZ() - this.getZ())
                        : new Vec3d(this.getRotationVector().x, 0.0, this.getRotationVector().z);
                this.chargeDir = d.normalize();
                this.chargeHits.clear();
                this.setPhase(Phase.CHARGING);
            }
        }
        case CHARGING -> this.tickCharging(world);
        case SONIC_WINDUP -> {
            if (target != null) this.faceTowards(target);
            if (this.phaseTicks >= Phase.SONIC_WINDUP.duration) {
                this.setPhase(Phase.SONIC_FIRE);
            }
        }
        case SONIC_FIRE -> {
            if (target != null) this.faceTowards(target);
            if (this.phaseTicks == 1) {
                this.fireSonic(world, target);
            }
            if (this.phaseTicks >= Phase.SONIC_FIRE.duration) {
                this.setPhase(Phase.STALK);
            }
        }
        case MELEE -> {
            if (target != null) this.faceTowards(target);
            if (this.phaseTicks == 6 && target != null && target.isAlive()
                    && this.squaredDistanceTo(target) <= MELEE_HIT_SQ) {
                this.tryAttack(world, target);
                this.playSound(ModSounds.ATTACK_IMPACT, 2.0f, 1.0f);
            }
            if (this.phaseTicks >= Phase.MELEE.duration) {
                this.setPhase(Phase.STALK);
            }
        }
        case RECOVER -> {
            if (this.phaseTicks >= Phase.RECOVER.duration) {
                this.setPhase(Phase.STALK);
            }
        }
        default -> {
        }
    }
}

private void tickEmerging(ServerWorld world) {
    this.setVelocity(0.0, this.getVelocity().y, 0.0);
    if (this.phaseTicks == 1) {
        this.playSound(ModSounds.EMERGE, 3.0f, 1.0f);
    }
    if (this.phaseTicks % 3 == 0) {
        this.blockParticles(world, 2, 0.6, 0.1, 0.05);
    }
    if (this.phaseTicks >= Phase.EMERGING.duration) {
        this.setPhase(Phase.STALK);
        this.playSound(ModSounds.ROAR, 3.0f, 1.0f);
    }
}

private void blockParticles(ServerWorld world, int count, double spreadXZ, double spreadY, double speed) {
    BlockState state = world.getBlockState(this.getBlockPos().down());
    if (state.isAir()) {
        state = Blocks.DEEPSLATE.getDefaultState();
    }
    world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, state),
            this.getX(), this.getY(), this.getZ(), count, spreadXZ, spreadY, spreadXZ, speed);
}

private void updateTarget(ServerWorld world) {
    LivingEntity t = this.getTarget();
    boolean valid = t != null && t.isAlive()
            && !(t instanceof PlayerEntity p && (p.isCreative() || p.isSpectator()))
            && this.squaredDistanceTo(t) <= FOLLOW_RANGE * FOLLOW_RANGE;
    if (!valid) {
        this.setTarget(null);
        if (this.age % 20 == 0) {
            PlayerEntity near = world.getClosestPlayer(this.getX(), this.getY(), this.getZ(), FOLLOW_RANGE, true);
            if (near != null) {
                this.setTarget(near);
            }
        }
    }
}

private void tickStalk(@Nullable LivingEntity target) {
    if (target == null) {
        this.getNavigation().stop();
        return;
    }
    double d2 = this.squaredDistanceTo(target);
    this.getLookControl().lookAt(target, 30.0f, 30.0f);

    if (this.meleeCd <= 0 && d2 <= MELEE_START_SQ) {
        this.begin(Phase.MELEE, target);
        return;
    }
    if (d2 <= MELEE_START_SQ) {
        this.getNavigation().stop();
        return;
    }
    if (this.cachedSees) {
        List<Phase> options = new ArrayList<>(2);
        if (this.chargeCd <= 0 && d2 >= CHARGE_MIN_SQ && d2 <= CHARGE_MAX_SQ) {
            options.add(Phase.CHARGE_WINDUP);
        }
        if (this.sonicCd <= 0 && d2 >= SONIC_MIN_SQ && d2 <= SONIC_MAX_SQ) {
            options.add(Phase.SONIC_WINDUP);
        }
        if (!options.isEmpty()) {
            this.begin(options.get(this.random.nextInt(options.size())), target);
            return;
        }
    }
    double speed = this.isEnraged() ? ENRAGED_SPEED_MULT : 1.0;
    if (this.age % 10 == 0) {
        this.getNavigation().startMovingTo(target, speed);
    } else if (this.getNavigation().isIdle() && d2 > 6.0) {
        this.getMoveControl().moveTo(target.getX(), target.getY(), target.getZ(), speed);
    }
}

private void begin(Phase next, LivingEntity target) {
    this.getNavigation().stop();
    this.setVelocity(0.0, this.getVelocity().y, 0.0);
    this.setPhase(next);
    switch (next) {
        case MELEE -> this.meleeCd = this.cd(MELEE_BASE_CD);
        case CHARGE_WINDUP -> {
            this.chargeCd = this.cd(CHARGE_BASE_CD);
            this.playSound(ModSounds.ROAR, 2.5f, 1.0f);
        }
        case SONIC_WINDUP -> {
            this.sonicCd = this.cd(SONIC_BASE_CD);
            this.playSound(ModSounds.SONIC_CHARGE, 3.0f, 1.0f);
        }
        default -> {
        }
    }
    this.faceTowards(target);
}

private void tickCharging(ServerWorld world) {
    this.setVelocity(this.chargeDir.x * CHARGE_SPEED, this.getVelocity().y, this.chargeDir.z * CHARGE_SPEED);
    this.velocityModified = true;
    float yaw = (float) (MathHelper.atan2(this.chargeDir.z, this.chargeDir.x) * 57.2957795) - 90.0f;
    this.setYaw(yaw);
    this.setBodyYaw(yaw);
    this.setHeadYaw(yaw);

    List<LivingEntity> victims = world.getEntitiesByClass(LivingEntity.class,
            this.getBoundingBox().expand(0.4, 0.1, 0.4),
            e -> e != this && e.isAlive()
                    && !(e instanceof HorrorWardenEntity)
                    && !this.chargeHits.contains(e.getUuid())
                    && !(e instanceof PlayerEntity p && (p.isCreative() || p.isSpectator())));
    for (LivingEntity e : victims) {
        this.chargeHits.add(e.getUuid());
        if (e.damage(world, this.getDamageSources().mobAttack(this), CHARGE_DAMAGE)) {
            e.takeKnockback(1.5, this.getX() - e.getX(), this.getZ() - e.getZ());
            e.addVelocity(0.0, 0.45, 0.0);
            e.velocityModified = true;
            this.playSound(ModSounds.ATTACK_IMPACT, 2.0f, 1.0f);
        }
    }

    if (this.horizontalCollision && this.phaseTicks > 4) {
        this.playSound(ModSounds.ATTACK_IMPACT, 3.0f, 0.7f);
        this.blockParticles(world, 24, 0.8, 0.6, 0.15);
        this.setVelocity(Vec3d.ZERO);
        this.setPhase(Phase.RECOVER);
        return;
    }
    if (this.phaseTicks >= Phase.CHARGING.duration) {
        this.setVelocity(0.0, this.getVelocity().y, 0.0);
        this.setPhase(Phase.STALK);
    }
}

private void fireSonic(ServerWorld world, @Nullable LivingEntity target) {
    if (target == null || !target.isAlive()) {
        return;
    }
    Vec3d start = this.getEyePos();
    Vec3d aim = new Vec3d(target.getX(), target.getBodyY(0.5), target.getZ());
    Vec3d dir = aim.subtract(start);
    double dist = dir.length();
    if (dist < 1.0E-3) {
        return;
    }
    Vec3d n = dir.normalize();
    Vec3d end = start.add(n.multiply(SONIC_RANGE));
    BlockHitResult hit = world.raycast(new RaycastContext(start, end,
            RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, this));
    double beam = hit.getType() == HitResult.Type.BLOCK ? hit.getPos().distanceTo(start) : SONIC_RANGE;

    this.playSound(ModSounds.SONIC_BOOM, 3.0f, 1.0f);

    int steps = MathHelper.floor(beam);
    for (int i = 1; i <= steps; i++) {
        Vec3d p = start.add(n.multiply(i));
        world.spawnParticles(new DustParticleEffect(0x9E0612, 1.7f), p.x, p.y, p.z, 5, 0.14, 0.14, 0.14, 0.02);
    }

    boolean blocked = beam < dist - 0.5;
    if (!blocked && dist <= SONIC_RANGE + 1.0) {
        if (target.damage(world, world.getDamageSources().sonicBoom(this), SONIC_DAMAGE)) {
            double res = 1.0 - target.getAttributeValue(EntityAttributes.KNOCKBACK_RESISTANCE);
            target.addVelocity(n.x * 2.5 * res, 0.5 * res, n.z * 2.5 * res);
            target.velocityModified = true;
        }
    }
}

private void faceTowards(Entity e) {
    double dx = e.getX() - this.getX();
    double dz = e.getZ() - this.getZ();
    float yaw = (float) (MathHelper.atan2(dz, dx) * 57.2957795) - 90.0f;
    this.setYaw(yaw);
    this.setBodyYaw(yaw);
    this.setHeadYaw(yaw);
    this.setPitch(0.0f);
}

@Override
public boolean damage(ServerWorld world, DamageSource source, float amount) {
    if (this.getPhase() == Phase.RECOVER) {
        amount *= RECOVER_DAMAGE_MULT;
    }
    return super.damage(world, source, amount);
}

@Override
public void onDeath(DamageSource damageSource) {
    super.onDeath(damageSource);
    if (!this.getWorld().isClient()) {
        this.getNavigation().stop();
        this.setPhase(Phase.DYING);
    }
}

@Override
protected void updatePostDeath() {
    this.deathTime++;
    if (this.deathTime >= Phase.DYING.duration && !this.getWorld().isClient() && !this.isRemoved()) {
        this.getWorld().sendEntityStatus(this, EntityStatuses.ADD_DEATH_PARTICLES);
        this.remove(Entity.RemovalReason.KILLED);
    }
}

@Override
protected @Nullable SoundEvent getAmbientSound() {
    return this.getPhase() == Phase.EMERGING ? null : ModSounds.AMBIENT;
}

@Override
protected SoundEvent getHurtSound(DamageSource source) {
    return ModSounds.HURT;
}

@Override
protected SoundEvent getDeathSound() {
    return ModSounds.DEATH;
}

@Override
protected void playStepSound(BlockPos pos, BlockState state) {
    this.playSound(ModSounds.STEP, 0.8f, 1.0f);
}
}
