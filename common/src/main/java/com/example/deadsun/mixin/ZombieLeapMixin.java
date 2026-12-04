package com.example.deadsun.mixin;

import com.example.deadsun.awareness.AlphaZombieHandler;
import com.example.deadsun.awareness.LightTrackingHandler;
import com.example.deadsun.awareness.NoisyZombieHandler;
import com.example.deadsun.awareness.SoundTrackingHandler;
import com.example.deadsun.awareness.ZombieVariantHandler;
import com.example.deadsun.config.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Method;
import java.util.List;

@Mixin(Zombie.class)
public abstract class ZombieLeapMixin {

    @Unique
    private static final Method DEADSUN_SWING_METHOD = deadsun$findSwingMethod();

    @Unique
    private static Method deadsun$findSwingMethod() {
        try {
            return LivingEntity.class.getMethod("swing", InteractionHand.class);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    @Unique
    private static void deadsun$swingMainHand(Zombie self) {
        if (DEADSUN_SWING_METHOD == null) return;
        try {
            DEADSUN_SWING_METHOD.invoke(self, InteractionHand.MAIN_HAND);
        } catch (ReflectiveOperationException ignored) {
        }
    }

    @Unique private int deadsun$leapCooldown = 0;
    @Unique private int deadsun$pileUpCooldown = 0;
    @Unique private int deadsun$stuckTicks = 0;

    @Unique private boolean deadsun$isClimbing = false;
    @Unique private int     deadsun$climbTicks = 0;
    @Unique private double  deadsun$climbTargetY = 0;
    @Unique private BlockPos deadsun$climbWallBase = null;
    @Unique private double  deadsun$wallDirX = 0;
    @Unique private double  deadsun$wallDirZ = 0;
    @Unique private float   deadsun$climbSpeed = 0;

    @Unique private int    deadsun$crestTicks = 0;
    @Unique private double deadsun$crestDirX = 0;
    @Unique private double deadsun$crestDirZ = 0;

    @Unique private boolean deadsun$wasCrawling = false;
    @Unique private boolean deadsun$wasSwimming = false;
    @Unique private int     deadsun$crawlStuckTicks = 0;
    @Unique private int     deadsun$waterExitTicks = 0;

    @Inject(method = "tick", at = @At("RETURN"))
    private void deadsun$zombieTick(CallbackInfo ci) {
        Zombie self = (Zombie) (Object) this;
        if (self.level().isClientSide()) return;
        if (!ModConfig.isFeaturesActive(self.level())) return;

        ServerLevel level = (ServerLevel) self.level();

        deadsun$tryLeap(self, level);
        deadsun$tryPileUp(self, level);
        deadsun$tryCrawl(self, level);
        deadsun$trySwim(self, level);

        SoundTrackingHandler.tickZombie(level, self);
        LightTrackingHandler.tick(level, self);
        NoisyZombieHandler.tick(level, self);
        ZombieVariantHandler.tickVariant(level, self);
        AlphaZombieHandler.tickParticles(self);
    }

    @Unique
    private void deadsun$tryLeap(Zombie self, ServerLevel level) {
        boolean isJumper = ZombieVariantHandler.isJumper(self);
        if (!ModConfig.isZombieLeapValue() && !(isJumper && ModConfig.isZombieVariantsValue())) return;
        if (deadsun$leapCooldown > 0) { deadsun$leapCooldown--; return; }
        if (!self.onGround() || self.isInWater() || deadsun$isClimbing || deadsun$crestTicks > 0) return;

        net.minecraft.world.entity.player.Player nearest = level.getNearestPlayer(self, 8.0);
        if (!(nearest instanceof ServerPlayer target)) return;
        if (target.isCreative() || target.isSpectator() || target.isCrouching()) return;
        if (!self.hasLineOfSight(target)) return;

        double dist = self.distanceTo(target);
        double minDist = isJumper ? 2.0 : 1.5;
        double maxDist = isJumper ? 7.5 : 4.0;
        if (dist > maxDist || dist < minDist) return;
        if (self.getRandom().nextInt(4) != 0) return;

        Vec3 flatDir = new Vec3(target.getX() - self.getX(), 0.0, target.getZ() - self.getZ());
        if (flatDir.lengthSqr() < 0.001) return;
        flatDir = flatDir.normalize();

        float strength = ModConfig.getLeapStrengthValue();
        float height = ModConfig.getLeapHeightValue();

        if (isJumper) {
            float boost = ModConfig.getJumperLeapBoostValue();
            strength = Mth.clamp(strength * (1.0f + boost * 0.6f), 0.3f, 1.05f);
            height = Mth.clamp(height + boost * 0.35f, 0.35f, 0.65f);
            level.sendParticles(ParticleTypes.CLOUD,
                    self.getX(), self.getY(), self.getZ(),
                    5, 0.4, 0.2, 0.4, 0.02);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    self.getX(), self.getY() + 0.5, self.getZ(),
                    3, 0.3, 0.3, 0.3, 0.0);
            self.fallDistance = 0;
            deadsun$leapCooldown = Math.max(40, (int) (ModConfig.getLeapCooldownValue() * 0.6f))
                    + self.getRandom().nextInt(30);
        } else {
            deadsun$leapCooldown = ModConfig.getLeapCooldownValue() + self.getRandom().nextInt(40);
        }

        self.setDeltaMovement(flatDir.x * strength, height, flatDir.z * strength);
        self.needsSync = true;
    }

    @Unique
    private void deadsun$tryPileUp(Zombie self, ServerLevel level) {
        if (!ModConfig.isZombiePileUpValue()) {
            if (deadsun$isClimbing || deadsun$crestTicks > 0) {
                deadsun$stopClimb(self);
            }
            return;
        }

        if (deadsun$isClimbing || deadsun$crestTicks > 0) {
            if (!self.isAlive() || self.getTarget() == null || self.isInWater()
                    || (self.hurtTime > 0 && deadsun$isClimbing)) {
                deadsun$stopClimb(self);
                return;
            }
            if (deadsun$crestTicks > 0) deadsun$continueCrest(self);
            else deadsun$continueClimb(self, level);
            return;
        }

        if (deadsun$pileUpCooldown > 0) { deadsun$pileUpCooldown--; return; }

        if (self.getTarget() == null || self.isInWater() || deadsun$wasCrawling) {
            deadsun$stuckTicks = Math.max(0, deadsun$stuckTicks - 2);
            return;
        }

        if (!self.horizontalCollision) {
            deadsun$stuckTicks = Math.max(0, deadsun$stuckTicks - 2);
            return;
        }

        Path path = self.getNavigation().getPath();
        if (path != null && path.canReach() && !self.getNavigation().isDone()) {
            deadsun$stuckTicks = Math.max(0, deadsun$stuckTicks - 2);
            return;
        }

        if (self.getTarget().getY() <= self.getY() + 1.2 && self.hasLineOfSight(self.getTarget())) {
            deadsun$stuckTicks = Math.max(0, deadsun$stuckTicks - 2);
            return;
        }

        Vec3 toTarget = self.getTarget().position().subtract(self.position());
        Vec3 flat = new Vec3(toTarget.x, 0, toTarget.z);
        if (flat.lengthSqr() < 0.001) return;
        Vec3 horizDir = flat.normalize();

        BlockPos front = self.blockPosition().offset(
                (int) Math.round(horizDir.x), 0, (int) Math.round(horizDir.z));

        int wallHeight = deadsun$wallHeight(level, front);
        int maxScan = ModConfig.getMaxWallScanValue();
        if (wallHeight < 2 || wallHeight >= maxScan || deadsun$isBlocking(level, self.blockPosition().above(2))) {
            deadsun$stuckTicks = Math.max(0, deadsun$stuckTicks - 2);
            return;
        }

        deadsun$stuckTicks++;
        if (deadsun$stuckTicks < 8) return;
        deadsun$stuckTicks = 0;

        boolean supported = self.onGround() || deadsun$hasZombieSupport(level, self);
        if (!supported) return;

        int minGroup = ModConfig.getPileUpMinGroupSizeValue();
        int packSize = level.getEntitiesOfClass(Zombie.class,
                self.getBoundingBox().inflate(2.2), Zombie::isAlive).size();
        if (packSize < minGroup) return;

        double wallTopY = Math.floor(self.getY()) + wallHeight;
        double pileTopY = deadsun$nearbyPileHeight(level, self, front);
        float stepMin = ModConfig.getClimbStepMinValue();
        float stepMax = ModConfig.getClimbStepMaxValue();
        double stepHeight = stepMin + self.getRandom().nextDouble() * (stepMax - stepMin);
        double targetY = Math.min(Math.min(pileTopY + stepHeight, self.getY() + stepHeight), wallTopY + 0.15);

        if (targetY - self.getY() < 0.5) return;

        deadsun$isClimbing = true;
        deadsun$climbTicks = 0;
        deadsun$climbTargetY = targetY;
        deadsun$climbWallBase = front.immutable();
        deadsun$wallDirX = horizDir.x;
        deadsun$wallDirZ = horizDir.z;

        float sMin = ModConfig.getClimbSpeedMinValue();
        float sMax = ModConfig.getClimbSpeedMaxValue();
        deadsun$climbSpeed = sMin + self.getRandom().nextFloat() * (sMax - sMin);

        deadsun$crestDirX = horizDir.x;
        deadsun$crestDirZ = horizDir.z;

        self.setNoGravity(true);
        self.needsSync = true;
    }

    @Unique
    private void deadsun$continueClimb(Zombie self, ServerLevel level) {
        if (deadsun$climbWallBase == null) {
            deadsun$stopClimb(self);
            return;
        }

        double dx = (deadsun$climbWallBase.getX() + 0.5) - self.getX();
        double dz = (deadsun$climbWallBase.getZ() + 0.5) - self.getZ();
        if (dx * dx + dz * dz > 2.2 * 2.2) {
            deadsun$stopClimb(self);
            return;
        }

        deadsun$climbTicks++;
        if (deadsun$climbTicks > 45 || deadsun$isBlocking(level, self.blockPosition().above(2))) {
            deadsun$stopClimb(self);
            return;
        }

        BlockPos wallAtY = new BlockPos(deadsun$climbWallBase.getX(), Mth.floor(self.getY()), deadsun$climbWallBase.getZ());
        if (!deadsun$isWallBlock(level, wallAtY) && !deadsun$isWallBlock(level, wallAtY.above())) {
            if (self.getY() >= deadsun$climbWallBase.getY() + 1.5) {
                deadsun$isClimbing = false;
                deadsun$crestTicks = 6;
                return;
            }
            deadsun$stopClimb(self);
            return;
        }

        if (self.getY() >= deadsun$climbTargetY) {
            deadsun$isClimbing = false;
            deadsun$crestTicks = 6;
            return;
        }

        if (self.tickCount % 8 == 0) {
            deadsun$swingMainHand(self);
            level.playSound(null, self.blockPosition(), SoundEvents.ZOMBIE_STEP,
                    SoundSource.HOSTILE, 0.4f, 0.7f + self.getRandom().nextFloat() * 0.5f);
        }

        double wobbleX = (self.getRandom().nextDouble() - 0.5) * 0.02;
        double wobbleZ = (self.getRandom().nextDouble() - 0.5) * 0.02;

        double pressStrength = 0.05;

        double remaining = deadsun$climbTargetY - self.getY();
        double speedMult = Math.min(1.0, remaining / 1.5);
        double speed = deadsun$climbSpeed * (0.5 + 0.5 * speedMult);

        self.setDeltaMovement(
                deadsun$wallDirX * pressStrength + wobbleX,
                speed,
                deadsun$wallDirZ * pressStrength + wobbleZ
        );
        self.fallDistance = 0;
    }

    @Unique
    private void deadsun$continueCrest(Zombie self) {
        deadsun$crestTicks--;
        if (deadsun$crestTicks <= 0 || self.onGround()) {
            deadsun$stopClimb(self);
            return;
        }

        double wobbleX = (self.getRandom().nextDouble() - 0.5) * 0.02;
        double wobbleZ = (self.getRandom().nextDouble() - 0.5) * 0.02;

        self.setDeltaMovement(
                deadsun$crestDirX * 0.14 + wobbleX,
                0.02,
                deadsun$crestDirZ * 0.14 + wobbleZ
        );
        self.fallDistance = 0;
    }

    @Unique
    private void deadsun$stopClimb(Zombie self) {
        deadsun$isClimbing = false;
        deadsun$climbTicks = 0;
        deadsun$crestTicks = 0;
        deadsun$climbWallBase = null;
        self.setNoGravity(false);
        deadsun$pileUpCooldown = 25 + self.getRandom().nextInt(20);
    }

    @Unique
    private static boolean deadsun$hasZombieSupport(ServerLevel level, Zombie self) {
        AABB below = new AABB(
                self.getX() - 0.4, self.getY() - 0.6, self.getZ() - 0.4,
                self.getX() + 0.4, self.getY() - 0.05, self.getZ() + 0.4
        );
        List<Zombie> supporters = level.getEntitiesOfClass(Zombie.class, below, z -> z != self && z.isAlive());
        return !supporters.isEmpty();
    }

    @Unique
    private static double deadsun$nearbyPileHeight(ServerLevel level, Zombie self, BlockPos front) {
        double radius = 1.4;
        AABB box = new AABB(
                front.getX() - radius, self.getY() - 1.0, front.getZ() - radius,
                front.getX() + radius + 1, self.getY() + 1.8, front.getZ() + radius + 1
        );
        List<Zombie> nearby = level.getEntitiesOfClass(Zombie.class, box,
                z -> z != self && z.isAlive() && z.getY() <= self.getY() + 1.8 && (z.onGround() || z.horizontalCollision));
        double maxY = self.getY();
        for (Zombie z : nearby) {
            if (z.getY() > maxY) maxY = z.getY();
        }
        return maxY;
    }

    @Unique
    private static boolean deadsun$isBlocking(ServerLevel level, BlockPos pos) {
        return !level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }

    @Unique
    private static boolean deadsun$isWallBlock(ServerLevel level, BlockPos pos) {
        VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
        return !shape.isEmpty() && shape.max(Direction.Axis.Y) >= 0.9;
    }

    @Unique
    private static int deadsun$wallHeight(ServerLevel level, BlockPos front) {
        int maxScan = ModConfig.getMaxWallScanValue();
        int height = 0;
        for (int i = 0; i < maxScan; i++) {
            if (deadsun$isWallBlock(level, front.above(i))) {
                height++;
            } else {
                break;
            }
        }
        return height;
    }

    @Unique
    private void deadsun$tryCrawl(Zombie self, ServerLevel level) {
        if (!ModConfig.isZombieCrawlingValue()) {
            deadsun$crawlStuckTicks = 0;
            if (deadsun$wasCrawling && !deadsun$isBlocking(level, self.blockPosition().above())) {
                deadsun$wasCrawling = false;
                if (!deadsun$wasSwimming) {
                    self.setPose(Pose.STANDING);
                    self.refreshDimensions();
                }
            }
            return;
        }
        if (deadsun$isClimbing) return;

        BlockPos feet = self.blockPosition();
        boolean feetPassable = !deadsun$isBlocking(level, feet);
        boolean headBlocked = deadsun$isBlocking(level, feet.above());
        boolean insideOneBlockGap = feetPassable && headBlocked;

        boolean gapAhead = false;
        Vec3 horizDir = Vec3.ZERO;
        if (self.getTarget() != null) {
            Vec3 toTarget = self.getTarget().position().subtract(self.position());
            Vec3 flat = new Vec3(toTarget.x, 0, toTarget.z);
            if (flat.lengthSqr() > 0.001) {
                horizDir = flat.normalize();
                int stepX = (int) Math.round(horizDir.x);
                int stepZ = (int) Math.round(horizDir.z);
                BlockPos front = feet.offset(stepX, 0, stepZ);
                gapAhead = deadsun$isOneBlockGap(level, front);
                if (!gapAhead && stepX != 0 && stepZ != 0) {
                    gapAhead = deadsun$isOneBlockGap(level, feet.offset(stepX, 0, 0))
                            || deadsun$isOneBlockGap(level, feet.offset(0, 0, stepZ));
                }
            }
        }

        Path path = self.getNavigation().getPath();
        boolean canReachNormally = path != null && path.canReach() && !self.getNavigation().isDone();

        boolean shouldEnterGapCrawl = false;
        if (self.getTarget() != null && self.onGround() && gapAhead && !canReachNormally
                && (self.horizontalCollision || self.getNavigation().isDone() || path == null || !path.canReach())) {
            deadsun$crawlStuckTicks++;
            shouldEnterGapCrawl = deadsun$wasCrawling || deadsun$crawlStuckTicks >= 6;
        } else {
            deadsun$crawlStuckTicks = Math.max(0, deadsun$crawlStuckTicks - 1);
        }

        if (insideOneBlockGap || shouldEnterGapCrawl) {
            if (self.getPose() != Pose.SWIMMING) {
                self.setPose(Pose.SWIMMING);
                self.refreshDimensions();
            }
            deadsun$wasCrawling = true;

            if (self.getTarget() != null && horizDir.lengthSqr() > 0.001) {
                float yaw = (float) (Mth.atan2(horizDir.z, horizDir.x) * (180.0 / Math.PI)) - 90.0F;
                self.setYRot(yaw);
                self.setYBodyRot(yaw);
                self.setYHeadRot(yaw);
                self.getLookControl().setLookAt(self.getTarget());

                if (insideOneBlockGap || self.horizontalCollision || self.getNavigation().isDone() || !canReachNormally) {
                    self.getNavigation().stop();
                    Vec3 cur = self.getDeltaMovement();
                    self.setDeltaMovement(horizDir.x * 0.045, cur.y, horizDir.z * 0.045);
                }
            }

            // Clamp horizontal speed while crawling so zombies move slowly
            Vec3 cur = self.getDeltaMovement();
            double horizSpeedSq = cur.x * cur.x + cur.z * cur.z;
            if (horizSpeedSq > 0.055 * 0.055) {
                double scale = 0.055 / Math.sqrt(horizSpeedSq);
                self.setDeltaMovement(cur.x * scale, cur.y, cur.z * scale);
            }
        } else if (deadsun$wasCrawling && !headBlocked && !(self.getTarget() != null && gapAhead && !canReachNormally)) {
            deadsun$wasCrawling = false;
            deadsun$crawlStuckTicks = 0;
            if (!deadsun$wasSwimming) {
                self.setPose(Pose.STANDING);
                self.refreshDimensions();
            }
        }
    }

    @Unique
    private static boolean deadsun$isOneBlockGap(ServerLevel level, BlockPos pos) {
        return !deadsun$isBlocking(level, pos) && deadsun$isBlocking(level, pos.above());
    }

    @Unique
    private void deadsun$trySwim(Zombie self, ServerLevel level) {
        if (self instanceof Drowned) return;
        if (!ModConfig.isZombieSwimmingValue()) {
            deadsun$waterExitTicks = 0;
            if (deadsun$wasSwimming) {
                deadsun$wasSwimming = false;
                self.setSwimming(false);
                if (!deadsun$wasCrawling && !deadsun$isBlocking(level, self.blockPosition().above())) {
                    self.setPose(Pose.STANDING);
                    self.refreshDimensions();
                }
            }
            return;
        }
        if (deadsun$isClimbing || deadsun$crestTicks > 0) return;

        if (deadsun$waterExitTicks > 0) {
            deadsun$waterExitTicks--;
            if (!self.isInWater() && self.onGround()) {
                deadsun$waterExitTicks = 0;
                return;
            }
            if (self.getTarget() != null) {
                Vec3 flat = new Vec3(
                        self.getTarget().getX() - self.getX(),
                        0.0,
                        self.getTarget().getZ() - self.getZ()
                );
                if (flat.lengthSqr() > 0.001) {
                    Vec3 horizDir = flat.normalize();
                    Vec3 cur = self.getDeltaMovement();
                    self.setDeltaMovement(horizDir.x * 0.18, cur.y, horizDir.z * 0.18);
                }
            }
            return;
        }

        boolean inWater = self.isInWater();
        boolean deepEnough = self.isUnderWater() || self.getFluidHeight(FluidTags.WATER) >= 0.4;
        boolean hasTarget = self.getTarget() != null;

        if (inWater && deepEnough && hasTarget) {
            Vec3 toTarget = self.getTarget().position().add(0, 0.5, 0).subtract(self.position());
            Vec3 flat = new Vec3(toTarget.x, 0.0, toTarget.z);
            Vec3 horizDir = flat.lengthSqr() > 0.001 ? flat.normalize() : Vec3.ZERO;

            BlockPos feet = self.blockPosition();
            BlockPos bankPos = null;
            if (horizDir.lengthSqr() > 0.001) {
                int stepX = (int) Math.round(horizDir.x);
                int stepZ = (int) Math.round(horizDir.z);
                BlockPos direct = feet.offset(stepX, 0, stepZ);
                if (deadsun$isBlocking(level, direct)) {
                    bankPos = direct;
                } else if (stepX != 0 && stepZ != 0) {
                    BlockPos adjX = feet.offset(stepX, 0, 0);
                    BlockPos adjZ = feet.offset(0, 0, stepZ);
                    if (deadsun$isBlocking(level, adjX)) {
                        bankPos = adjX;
                    } else if (deadsun$isBlocking(level, adjZ)) {
                        bankPos = adjZ;
                    }
                }
            }

            boolean atBank = self.horizontalCollision || bankPos != null;
            boolean waterAboveFeet = level.getFluidState(feet.above()).is(FluidTags.WATER);

            if (atBank && horizDir.lengthSqr() > 0.001 && !waterAboveFeet) {
                boolean spaceAboveFeet = !deadsun$isBlocking(level, feet.above());
                boolean spaceAboveBank = bankPos == null || !deadsun$isBlocking(level, bankPos.above());
                if (spaceAboveFeet && spaceAboveBank) {
                    deadsun$wasSwimming = false;
                    self.setSwimming(false);
                    if (!deadsun$wasCrawling) {
                        self.setPose(Pose.STANDING);
                        self.refreshDimensions();
                    }
                    self.setDeltaMovement(horizDir.x * 0.22, 0.36, horizDir.z * 0.22);
                    self.needsSync = true;
                    deadsun$waterExitTicks = 8;
                    return;
                }
            }

            if (self.getPose() != Pose.SWIMMING) {
                self.setPose(Pose.SWIMMING);
                self.refreshDimensions();
            }
            self.setSwimming(true);
            deadsun$wasSwimming = true;

            // Stop ground navigation so MoveControl doesn't turn the zombie back toward shore
            self.getNavigation().stop();

            if (toTarget.lengthSqr() > 0.001) {
                Vec3 dir = toTarget.normalize();
                double horizDist = Math.sqrt(dir.x * dir.x + dir.z * dir.z);
                float targetYaw = (float) (Mth.atan2(dir.z, dir.x) * (180.0 / Math.PI)) - 90.0F;
                float targetPitch = (float) (-Mth.atan2(dir.y, horizDist) * (180.0 / Math.PI));

                self.setYRot(targetYaw);
                self.setYBodyRot(targetYaw);
                self.setYHeadRot(targetYaw);
                self.setXRot(Mth.clamp(targetPitch, -45.0F, 45.0F));
                self.getLookControl().setLookAt(self.getTarget());

                Vec3 cur = self.getDeltaMovement();
                double dx;
                double dy;
                double dz;
                if (atBank && waterAboveFeet && horizDir.lengthSqr() > 0.001) {
                    dx = Mth.lerp(0.25, cur.x, horizDir.x * 0.06);
                    dy = Math.max(cur.y, 0.14);
                    dz = Mth.lerp(0.25, cur.z, horizDir.z * 0.06);
                } else {
                    dx = Mth.lerp(0.25, cur.x, dir.x * 0.095);
                    double maxUp = toTarget.y > 0.3 ? 0.12 : 0.08;
                    dy = cur.y > 0.18 ? cur.y : Mth.clamp(Mth.lerp(0.25, cur.y, dir.y * 0.08), -0.06, maxUp);
                    dz = Mth.lerp(0.25, cur.z, dir.z * 0.095);
                }
                self.setDeltaMovement(dx, dy, dz);
            }
        } else if (deadsun$wasSwimming && (!inWater || !deepEnough || !hasTarget)) {
            deadsun$wasSwimming = false;
            self.setSwimming(false);
            if (!deadsun$wasCrawling && !deadsun$isBlocking(level, self.blockPosition().above())) {
                self.setPose(Pose.STANDING);
                self.refreshDimensions();
            }
        }
    }
}
