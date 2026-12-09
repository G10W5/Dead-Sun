package com.example.zombieoutbreak.mixin;

import com.example.zombieoutbreak.awareness.AlphaZombieHandler;
import com.example.zombieoutbreak.awareness.LightTrackingHandler;
import com.example.zombieoutbreak.awareness.NoisyZombieHandler;
import com.example.zombieoutbreak.awareness.SoundTrackingHandler;
import com.example.zombieoutbreak.awareness.ZombieVariantHandler;
import com.example.zombieoutbreak.config.ModConfig;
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
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(Zombie.class)
public abstract class ZombieLeapMixin {

    @Unique
    private static void zombieoutbreak$swingMainHand(Zombie self) {
        self.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, true);
    }

    @Unique private int zombieoutbreak$leapCooldown = 0;
    @Unique private int zombieoutbreak$pileUpCooldown = 0;
    @Unique private int zombieoutbreak$stuckTicks = 0;

    @Unique private boolean zombieoutbreak$isClimbing = false;
    @Unique private int     zombieoutbreak$climbTicks = 0;
    @Unique private double  zombieoutbreak$climbTargetY = 0;
    @Unique private BlockPos zombieoutbreak$climbWallBase = null;
    @Unique private double  zombieoutbreak$climbWallTopY = 0;
    @Unique private int     zombieoutbreak$climbHoldTicks = 0;
    @Unique private double  zombieoutbreak$wallDirX = 0;
    @Unique private double  zombieoutbreak$wallDirZ = 0;
    @Unique private float   zombieoutbreak$climbSpeed = 0;

    @Unique private int    zombieoutbreak$crestTicks = 0;
    @Unique private double zombieoutbreak$crestDirX = 0;
    @Unique private double zombieoutbreak$crestDirZ = 0;

    @Unique private boolean zombieoutbreak$wasCrawling = false;
    @Unique private boolean zombieoutbreak$wasSwimming = false;
    @Unique private int     zombieoutbreak$crawlStuckTicks = 0;
    @Unique private int     zombieoutbreak$waterExitTicks = 0;
    @Unique private int     zombieoutbreak$shallowTicks = 0;
    @Unique private int     zombieoutbreak$swimReenterCooldown = 0;

    @Inject(method = "tick", at = @At("RETURN"))
    private void zombieoutbreak$zombieTick(CallbackInfo ci) {
        Zombie self = (Zombie) (Object) this;
        if (self.level().isClientSide()) return;
        if (!ModConfig.isFeaturesActive(self.level())) return;

        ServerLevel level = (ServerLevel) self.level();

        zombieoutbreak$tryLeap(self, level);
        zombieoutbreak$tryPileUp(self, level);
        zombieoutbreak$tryCrawl(self, level);
        zombieoutbreak$trySwim(self, level);

        SoundTrackingHandler.tickZombie(level, self);
        LightTrackingHandler.tick(level, self);
        NoisyZombieHandler.tick(level, self);
        ZombieVariantHandler.tickVariant(level, self);
        AlphaZombieHandler.tickParticles(self);
    }

    @Unique
    private void zombieoutbreak$tryLeap(Zombie self, ServerLevel level) {
        boolean isJumper = ZombieVariantHandler.isJumper(self);
        if (!ModConfig.isZombieLeapValue() && !(isJumper && ModConfig.isZombieVariantsValue())) return;
        if (zombieoutbreak$leapCooldown > 0) { zombieoutbreak$leapCooldown--; return; }
        if (!self.onGround() || self.isInWater() || zombieoutbreak$isClimbing || zombieoutbreak$crestTicks > 0) return;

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
            strength = Math.clamp(strength * (1.0f + boost * 0.6f), 0.3f, 1.05f);
            height = Math.clamp(height + boost * 0.35f, 0.35f, 0.65f);
            level.sendParticles(ParticleTypes.CLOUD,
                    self.getX(), self.getY(), self.getZ(),
                    5, 0.4, 0.2, 0.4, 0.02);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    self.getX(), self.getY() + 0.5, self.getZ(),
                    3, 0.3, 0.3, 0.3, 0.0);
            self.fallDistance = 0;
            zombieoutbreak$leapCooldown = Math.max(40, (int) (ModConfig.getLeapCooldownValue() * 0.6f))
                    + self.getRandom().nextInt(30);
        } else {
            zombieoutbreak$leapCooldown = ModConfig.getLeapCooldownValue() + self.getRandom().nextInt(40);
        }

        self.setDeltaMovement(flatDir.x * strength, height, flatDir.z * strength);
        self.needsSync = true;
    }

    @Unique
    private void zombieoutbreak$tryPileUp(Zombie self, ServerLevel level) {
        if (!ModConfig.isZombiePileUpValue()) {
            if (zombieoutbreak$isClimbing || zombieoutbreak$crestTicks > 0) {
                zombieoutbreak$stopClimb(self);
            }
            return;
        }

        if (zombieoutbreak$isClimbing || zombieoutbreak$crestTicks > 0) {
            if (!self.isAlive() || self.getTarget() == null || self.isInWater()
                    || (self.hurtTime > 0 && zombieoutbreak$isClimbing)) {
                zombieoutbreak$stopClimb(self);
                return;
            }
            if (zombieoutbreak$crestTicks > 0) zombieoutbreak$continueCrest(self);
            else zombieoutbreak$continueClimb(self, level);
            return;
        }

        if (zombieoutbreak$pileUpCooldown > 0) { zombieoutbreak$pileUpCooldown--; return; }

        if (self.getTarget() == null || self.isInWater() || zombieoutbreak$wasCrawling) {
            zombieoutbreak$stuckTicks = Math.max(0, zombieoutbreak$stuckTicks - 1);
            return;
        }

        Vec3 toTarget = self.getTarget().position().subtract(self.position());
        Vec3 flat = new Vec3(toTarget.x, 0, toTarget.z);
        if (flat.lengthSqr() < 0.001) return;
        Vec3 horizDir = flat.normalize();

        if (self.getTarget().getY() <= self.getY() + 1.0 && self.hasLineOfSight(self.getTarget())) {
            zombieoutbreak$stuckTicks = Math.max(0, zombieoutbreak$stuckTicks - 1);
            return;
        }

        int maxScan = ModConfig.getMaxWallScanValue();
        BlockPos feet = new BlockPos(self.getBlockX(), Mth.floor(self.getY() + 0.1), self.getBlockZ());
        BlockPos front = zombieoutbreak$findWallAhead(level, feet, horizDir, maxScan);
        if (front == null || zombieoutbreak$isBlocking(level, feet.above(2))) {
            zombieoutbreak$stuckTicks = Math.max(0, zombieoutbreak$stuckTicks - 1);
            return;
        }

        double toWallX = (front.getX() + 0.5) - self.getX();
        double toWallZ = (front.getZ() + 0.5) - self.getZ();
        double distToWallSq = toWallX * toWallX + toWallZ * toWallZ;
        if (distToWallSq > 1.75 * 1.75) {
            zombieoutbreak$stuckTicks = Math.max(0, zombieoutbreak$stuckTicks - 1);
            return;
        }

        Path path = self.getNavigation().getPath();
        boolean hasActiveReachablePath = path != null && path.canReach() && !self.getNavigation().isDone();
        if (hasActiveReachablePath && !self.horizontalCollision) {
            zombieoutbreak$stuckTicks = Math.max(0, zombieoutbreak$stuckTicks - 1);
            return;
        }

        zombieoutbreak$stuckTicks++;
        if (zombieoutbreak$stuckTicks < 5) return;
        zombieoutbreak$stuckTicks = 0;

        boolean supported = self.onGround() || zombieoutbreak$hasZombieSupport(level, self);
        if (!supported) return;

        int minGroup = ModConfig.getPileUpMinGroupSizeValue();
        int packSize = level.getEntitiesOfClass(Zombie.class,
                self.getBoundingBox().inflate(3.0), Zombie::isAlive).size();
        if (packSize < minGroup) return;

        int wallHeight = zombieoutbreak$wallHeight(level, front, maxScan);
        double wallTopY = front.getY() + wallHeight;
        double pileTopY = zombieoutbreak$nearbyPileHeight(level, self, front, wallTopY);
        float stepMin = ModConfig.getClimbStepMinValue();
        float stepMax = ModConfig.getClimbStepMaxValue();
        double stepHeight = stepMin + self.getRandom().nextDouble() * (stepMax - stepMin);
        double targetY = Math.min(pileTopY + stepHeight, wallTopY + 0.15);
        if (wallTopY - targetY > 0.0 && wallTopY - targetY <= 0.45) {
            targetY = wallTopY + 0.15;
        }

        if (targetY - self.getY() < 0.45) return;

        Vec3 wallDir = distToWallSq > 0.001
                ? new Vec3(toWallX, 0, toWallZ).normalize()
                : horizDir;

        zombieoutbreak$isClimbing = true;
        zombieoutbreak$climbTicks = 0;
        zombieoutbreak$climbHoldTicks = 0;
        zombieoutbreak$climbTargetY = targetY;
        zombieoutbreak$climbWallTopY = wallTopY;
        zombieoutbreak$climbWallBase = front.immutable();
        zombieoutbreak$wallDirX = wallDir.x;
        zombieoutbreak$wallDirZ = wallDir.z;

        float sMin = ModConfig.getClimbSpeedMinValue();
        float sMax = ModConfig.getClimbSpeedMaxValue();
        zombieoutbreak$climbSpeed = sMin + self.getRandom().nextFloat() * (sMax - sMin);

        zombieoutbreak$crestDirX = wallDir.x;
        zombieoutbreak$crestDirZ = wallDir.z;

        self.getNavigation().stop();
        self.setNoGravity(true);
        self.needsSync = true;
    }

    @Unique
    private void zombieoutbreak$continueClimb(Zombie self, ServerLevel level) {
        if (zombieoutbreak$climbWallBase == null) {
            zombieoutbreak$stopClimb(self);
            return;
        }

        double dx = (zombieoutbreak$climbWallBase.getX() + 0.5) - self.getX();
        double dz = (zombieoutbreak$climbWallBase.getZ() + 0.5) - self.getZ();
        if (dx * dx + dz * dz > 2.3 * 2.3) {
            zombieoutbreak$stopClimb(self);
            return;
        }

        zombieoutbreak$climbTicks++;
        if (zombieoutbreak$climbTicks > 70
                || (self.getY() < zombieoutbreak$climbWallTopY - 0.5 && zombieoutbreak$isBlocking(level, self.blockPosition().above(2)))) {
            zombieoutbreak$stopClimb(self);
            return;
        }

        BlockPos wallAtY = new BlockPos(zombieoutbreak$climbWallBase.getX(), Mth.floor(self.getY()), zombieoutbreak$climbWallBase.getZ());
        boolean hasWallBeside = zombieoutbreak$isWallBlock(level, wallAtY)
                || zombieoutbreak$isWallBlock(level, wallAtY.above())
                || (self.getY() >= zombieoutbreak$climbWallTopY - 0.25 && zombieoutbreak$isWallBlock(level, wallAtY.below()));
        if (!hasWallBeside) {
            if (self.getY() >= zombieoutbreak$climbWallBase.getY() + 1.5) {
                zombieoutbreak$isClimbing = false;
                zombieoutbreak$climbHoldTicks = 0;
                zombieoutbreak$crestTicks = 12;
                return;
            }
            zombieoutbreak$stopClimb(self);
            return;
        }

        if (self.getY() >= zombieoutbreak$climbWallTopY - 0.05) {
            zombieoutbreak$isClimbing = false;
            zombieoutbreak$climbHoldTicks = 0;
            zombieoutbreak$crestTicks = 12;
            return;
        }

        if (zombieoutbreak$climbHoldTicks > 0) {
            zombieoutbreak$climbHoldTicks--;
            if (zombieoutbreak$climbHoldTicks <= 0) {
                zombieoutbreak$stopClimb(self);
                return;
            }
            self.setDeltaMovement(zombieoutbreak$wallDirX * 0.05, 0.0, zombieoutbreak$wallDirZ * 0.05);
            self.fallDistance = 0;
            return;
        }

        if (self.getY() >= zombieoutbreak$climbTargetY) {
            zombieoutbreak$climbHoldTicks = 14;
            self.setDeltaMovement(zombieoutbreak$wallDirX * 0.05, 0.0, zombieoutbreak$wallDirZ * 0.05);
            self.fallDistance = 0;
            return;
        }

        if (self.tickCount % 8 == 0) {
            zombieoutbreak$swingMainHand(self);
            level.playSound(null, self.blockPosition(), SoundEvents.ZOMBIE_STEP,
                    SoundSource.HOSTILE, 0.4f, 0.7f + self.getRandom().nextFloat() * 0.5f);
        }

        double wobbleX = (self.getRandom().nextDouble() - 0.5) * 0.02;
        double wobbleZ = (self.getRandom().nextDouble() - 0.5) * 0.02;

        double pressStrength = 0.06;

        double remaining = zombieoutbreak$climbTargetY - self.getY();
        double speedMult = Math.min(1.0, remaining / 1.5);
        double speed = zombieoutbreak$climbSpeed * (0.5 + 0.5 * speedMult);

        self.setDeltaMovement(
                zombieoutbreak$wallDirX * pressStrength + wobbleX,
                speed,
                zombieoutbreak$wallDirZ * pressStrength + wobbleZ
        );
        self.fallDistance = 0;
    }

    @Unique
    private void zombieoutbreak$continueCrest(Zombie self) {
        zombieoutbreak$crestTicks--;
        if (zombieoutbreak$crestTicks <= 0 || self.onGround()) {
            zombieoutbreak$stopClimb(self);
            return;
        }

        double wobbleX = (self.getRandom().nextDouble() - 0.5) * 0.02;
        double wobbleZ = (self.getRandom().nextDouble() - 0.5) * 0.02;
        double vertSpeed = zombieoutbreak$crestTicks > 8 ? 0.04 : -0.05;
        double fwdSpeed = 0.20;

        self.setDeltaMovement(
                zombieoutbreak$crestDirX * fwdSpeed + wobbleX,
                vertSpeed,
                zombieoutbreak$crestDirZ * fwdSpeed + wobbleZ
        );
        self.fallDistance = 0;
    }

    @Unique
    private void zombieoutbreak$stopClimb(Zombie self) {
        zombieoutbreak$isClimbing = false;
        zombieoutbreak$climbTicks = 0;
        zombieoutbreak$climbHoldTicks = 0;
        zombieoutbreak$crestTicks = 0;
        zombieoutbreak$climbWallBase = null;
        zombieoutbreak$climbWallTopY = 0;
        self.setNoGravity(false);
        zombieoutbreak$pileUpCooldown = 20 + self.getRandom().nextInt(15);
    }

    @Unique
    private static boolean zombieoutbreak$hasZombieSupport(ServerLevel level, Zombie self) {
        AABB below = new AABB(
                self.getX() - 0.4, self.getY() - 0.6, self.getZ() - 0.4,
                self.getX() + 0.4, self.getY() - 0.05, self.getZ() + 0.4
        );
        List<Zombie> supporters = level.getEntitiesOfClass(Zombie.class, below, z -> z != self && z.isAlive());
        return !supporters.isEmpty();
    }

    @Unique
    private static double zombieoutbreak$nearbyPileHeight(ServerLevel level, Zombie self, BlockPos front, double wallTopY) {
        double radius = 1.6;
        AABB box = new AABB(
                front.getX() - radius, self.getY() - 1.0, front.getZ() - radius,
                front.getX() + radius + 1, wallTopY, front.getZ() + radius + 1
        );
        List<Zombie> nearby = level.getEntitiesOfClass(Zombie.class, box,
                z -> z != self && z.isAlive() && z.getY() < wallTopY
                        && (z.onGround() || z.isNoGravity() || z.horizontalCollision));
        double maxY = self.getY();
        for (Zombie z : nearby) {
            if (z.getY() > maxY) maxY = z.getY();
        }
        return maxY;
    }

    @Unique
    private static boolean zombieoutbreak$isBlocking(ServerLevel level, BlockPos pos) {
        return !level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }

    @Unique
    private static boolean zombieoutbreak$isWallBlock(ServerLevel level, BlockPos pos) {
        VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
        return !shape.isEmpty() && shape.max(Direction.Axis.Y) >= 0.9;
    }

    @Unique
    private static BlockPos zombieoutbreak$findWallAhead(ServerLevel level, BlockPos feet, Vec3 horizDir, int maxScan) {
        int stepX = (int) Math.round(horizDir.x);
        int stepZ = (int) Math.round(horizDir.z);

        BlockPos best = null;
        int bestHeight = Integer.MAX_VALUE;

        BlockPos direct = feet.offset(stepX, 0, stepZ);
        int directH = zombieoutbreak$wallHeight(level, direct, maxScan);
        if (directH >= 2 && directH <= maxScan) {
            best = direct;
            bestHeight = directH;
        }

        if (stepX != 0 && stepZ != 0) {
            BlockPos adjX = feet.offset(stepX, 0, 0);
            int adjXH = zombieoutbreak$wallHeight(level, adjX, maxScan);
            if (adjXH >= 2 && adjXH <= maxScan && adjXH < bestHeight) {
                best = adjX;
                bestHeight = adjXH;
            }

            BlockPos adjZ = feet.offset(0, 0, stepZ);
            int adjZH = zombieoutbreak$wallHeight(level, adjZ, maxScan);
            if (adjZH >= 2 && adjZH <= maxScan && adjZH < bestHeight) {
                best = adjZ;
            }
        }

        return best;
    }

    @Unique
    private static int zombieoutbreak$wallHeight(ServerLevel level, BlockPos front, int maxScan) {
        int height = 0;
        for (int i = 0; i <= maxScan; i++) {
            if (zombieoutbreak$isWallBlock(level, front.above(i))) {
                height++;
            } else {
                break;
            }
        }
        return height;
    }

    @Unique
    private void zombieoutbreak$tryCrawl(Zombie self, ServerLevel level) {
        if (!ModConfig.isZombieCrawlingValue()) {
            zombieoutbreak$crawlStuckTicks = 0;
            if (zombieoutbreak$wasCrawling && !zombieoutbreak$isBlocking(level, self.blockPosition().above())) {
                zombieoutbreak$wasCrawling = false;
                if (!zombieoutbreak$wasSwimming) {
                    self.setPose(Pose.STANDING);
                    self.refreshDimensions();
                }
            }
            return;
        }
        if (zombieoutbreak$isClimbing) return;

        BlockPos feet = self.blockPosition();
        boolean feetPassable = !zombieoutbreak$isBlocking(level, feet);
        boolean headBlocked = zombieoutbreak$isBlocking(level, feet.above());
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
                gapAhead = zombieoutbreak$isOneBlockGap(level, front);
                if (!gapAhead && stepX != 0 && stepZ != 0) {
                    gapAhead = zombieoutbreak$isOneBlockGap(level, feet.offset(stepX, 0, 0))
                            || zombieoutbreak$isOneBlockGap(level, feet.offset(0, 0, stepZ));
                }
            }
        }

        Path path = self.getNavigation().getPath();
        boolean canReachNormally = path != null && path.canReach() && !self.getNavigation().isDone();

        boolean shouldEnterGapCrawl = false;
        if (self.getTarget() != null && self.onGround() && gapAhead && !canReachNormally
                && (self.horizontalCollision || self.getNavigation().isDone() || path == null || !path.canReach())) {
            zombieoutbreak$crawlStuckTicks++;
            shouldEnterGapCrawl = zombieoutbreak$wasCrawling || zombieoutbreak$crawlStuckTicks >= 6;
        } else {
            zombieoutbreak$crawlStuckTicks = Math.max(0, zombieoutbreak$crawlStuckTicks - 1);
        }

        if (insideOneBlockGap || shouldEnterGapCrawl) {
            if (self.getPose() != Pose.SWIMMING) {
                self.setPose(Pose.SWIMMING);
                self.refreshDimensions();
            }
            zombieoutbreak$wasCrawling = true;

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
        } else if (zombieoutbreak$wasCrawling && !headBlocked && !(self.getTarget() != null && gapAhead && !canReachNormally)) {
            zombieoutbreak$wasCrawling = false;
            zombieoutbreak$crawlStuckTicks = 0;
            if (!zombieoutbreak$wasSwimming) {
                self.setPose(Pose.STANDING);
                self.refreshDimensions();
            }
        }
    }

    @Unique
    private static boolean zombieoutbreak$isOneBlockGap(ServerLevel level, BlockPos pos) {
        return !zombieoutbreak$isBlocking(level, pos) && zombieoutbreak$isBlocking(level, pos.above());
    }

    @Unique
    private void zombieoutbreak$trySwim(Zombie self, ServerLevel level) {
        if (self instanceof Drowned) return;
        if (!ModConfig.isZombieSwimmingValue()) {
            zombieoutbreak$waterExitTicks = 0;
            zombieoutbreak$shallowTicks = 0;
            zombieoutbreak$swimReenterCooldown = 0;
            if (zombieoutbreak$wasSwimming) {
                zombieoutbreak$wasSwimming = false;
                if (!zombieoutbreak$wasCrawling && !zombieoutbreak$isBlocking(level, self.blockPosition().above())) {
                    self.setPose(Pose.STANDING);
                    self.refreshDimensions();
                }
            }
            return;
        }
        if (zombieoutbreak$isClimbing || zombieoutbreak$crestTicks > 0) return;

        if (zombieoutbreak$swimReenterCooldown > 0) {
            zombieoutbreak$swimReenterCooldown--;
        }

        if (zombieoutbreak$waterExitTicks > 0) {
            zombieoutbreak$waterExitTicks--;
            if (!self.isInWater() && self.onGround()) {
                zombieoutbreak$waterExitTicks = 0;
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
                    self.setDeltaMovement(horizDir.x * 0.20, cur.y, horizDir.z * 0.20);
                }
            }
            return;
        }

        BlockPos feet = self.blockPosition();
        boolean inWater = self.isInWater();
        boolean hasTarget = self.getTarget() != null;
        boolean waterAtFeet = level.getFluidState(feet).is(FluidTags.WATER);
        boolean waterAboveFeet = level.getFluidState(feet.above()).is(FluidTags.WATER);
        boolean waterBelowFeet = level.getFluidState(feet.below()).is(FluidTags.WATER);
        boolean inDeepWater = (waterAtFeet && (waterAboveFeet || waterBelowFeet))
                || (inWater && waterBelowFeet && level.getFluidState(feet.below(2)).is(FluidTags.WATER));

        // Branch A: Shallow 1-block water bank assist (stay standing, never enter swim pose)
        if (inWater && !inDeepWater && !zombieoutbreak$wasSwimming && hasTarget) {
            Vec3 flat = new Vec3(
                    self.getTarget().getX() - self.getX(),
                    0.0,
                    self.getTarget().getZ() - self.getZ()
            );
            if (self.horizontalCollision && self.onGround() && flat.lengthSqr() > 0.001) {
                Vec3 horizDir = flat.normalize();
                BlockPos bankPos = zombieoutbreak$findBlockingAhead(level, feet, horizDir);
                if (zombieoutbreak$isClimbableDryBank(level, feet, bankPos)) {
                    self.setDeltaMovement(horizDir.x * 0.22, 0.42, horizDir.z * 0.22);
                    self.needsSync = true;
                    zombieoutbreak$waterExitTicks = 8;
                }
            }
            return;
        }

        // Branch B: Deep water swimming
        if (inWater && inDeepWater && hasTarget
                && (zombieoutbreak$wasSwimming || zombieoutbreak$swimReenterCooldown == 0 || self.isUnderWater())) {
            zombieoutbreak$shallowTicks = 0;

            Vec3 toTarget = self.getTarget().position().add(0, 0.5, 0).subtract(self.position());
            Vec3 flat = new Vec3(toTarget.x, 0.0, toTarget.z);
            Vec3 horizDir = flat.lengthSqr() > 0.001 ? flat.normalize() : Vec3.ZERO;

            if (self.horizontalCollision && !waterAboveFeet && horizDir.lengthSqr() > 0.001) {
                BlockPos bankPos = zombieoutbreak$findBlockingAhead(level, feet, horizDir);
                if (bankPos == null && !waterAtFeet && waterBelowFeet) {
                    bankPos = zombieoutbreak$findBlockingAhead(level, feet.below(), horizDir);
                }
                if (zombieoutbreak$isClimbableDryBank(level, feet, bankPos)) {
                    zombieoutbreak$wasSwimming = false;
                    zombieoutbreak$shallowTicks = 0;
                    zombieoutbreak$swimReenterCooldown = 12;
                    if (!zombieoutbreak$wasCrawling) {
                        self.setPose(Pose.STANDING);
                        self.refreshDimensions();
                    }
                    self.setDeltaMovement(horizDir.x * 0.24, 0.42, horizDir.z * 0.24);
                    self.needsSync = true;
                    zombieoutbreak$waterExitTicks = 12;
                    return;
                }
            }

            if (self.getPose() != Pose.SWIMMING) {
                self.setPose(Pose.SWIMMING);
                self.refreshDimensions();
            }
            zombieoutbreak$wasSwimming = true;

            // Stop ground navigation so MoveControl doesn't turn the zombie back toward shore
            self.getNavigation().stop();

            if (toTarget.lengthSqr() > 0.001) {
                Vec3 dir = toTarget.normalize();
                double horizDist = Math.sqrt(dir.x * dir.x + dir.z * dir.z);
                float targetYaw = (float) (Mth.atan2(dir.z, dir.x) * (180.0 / Math.PI)) - 90.0F;
                float rawPitch = (float) (-Mth.atan2(dir.y, horizDist) * (180.0 / Math.PI));
                float targetPitch = (!waterAboveFeet && toTarget.y > 0)
                        ? Math.clamp(rawPitch, -10.0F, 25.0F)
                        : Math.clamp(rawPitch, -45.0F, 45.0F);

                self.setYRot(targetYaw);
                self.setYBodyRot(targetYaw);
                self.setYHeadRot(targetYaw);
                self.setXRot(targetPitch);
                self.getLookControl().setLookAt(self.getTarget());

                Vec3 cur = self.getDeltaMovement();
                double dx;
                double dy;
                double dz;
                if (self.horizontalCollision && waterAboveFeet && !zombieoutbreak$isBlocking(level, feet.above())
                        && horizDir.lengthSqr() > 0.001) {
                    dx = Mth.lerp(0.25, cur.x, horizDir.x * 0.06);
                    dy = Math.max(cur.y, 0.14);
                    dz = Mth.lerp(0.25, cur.z, horizDir.z * 0.06);
                } else if (!waterAboveFeet) {
                    dx = Mth.lerp(0.25, cur.x, horizDir.x * 0.095);
                    dz = Mth.lerp(0.25, cur.z, horizDir.z * 0.095);
                    if (toTarget.y < -1.0) {
                        dy = Math.clamp(Mth.lerp(0.25, cur.y, dir.y * 0.08), -0.08, 0.02);
                    } else {
                        double surfaceTargetY = (waterAtFeet ? feet.getY() : feet.getY() - 1) + 0.25;
                        dy = Math.clamp((surfaceTargetY - self.getY()) * 0.25, -0.05, 0.04);
                    }
                } else {
                    dx = Mth.lerp(0.25, cur.x, dir.x * 0.095);
                    dy = Math.clamp(Mth.lerp(0.25, cur.y, dir.y * 0.09), -0.07, 0.12);
                    dz = Mth.lerp(0.25, cur.z, dir.z * 0.095);
                }
                self.setDeltaMovement(dx, dy, dz);
            }
            return;
        }

        // Branch C: Clean exit with hysteresis
        if (zombieoutbreak$wasSwimming) {
            if (!inWater || !hasTarget) {
                zombieoutbreak$wasSwimming = false;
                zombieoutbreak$shallowTicks = 0;
                zombieoutbreak$swimReenterCooldown = 10;
                if (!zombieoutbreak$wasCrawling && !zombieoutbreak$isBlocking(level, feet.above())) {
                    self.setPose(Pose.STANDING);
                    self.refreshDimensions();
                }
            } else if (!inDeepWater) {
                zombieoutbreak$shallowTicks++;
                if (self.onGround() || zombieoutbreak$shallowTicks >= 5) {
                    zombieoutbreak$wasSwimming = false;
                    zombieoutbreak$shallowTicks = 0;
                    zombieoutbreak$swimReenterCooldown = 12;
                    if (!zombieoutbreak$wasCrawling && !zombieoutbreak$isBlocking(level, feet.above())) {
                        self.setPose(Pose.STANDING);
                        self.refreshDimensions();
                    }
                }
            }
        }
    }

    @Unique
    private static BlockPos zombieoutbreak$findBlockingAhead(ServerLevel level, BlockPos feet, Vec3 horizDir) {
        int stepX = (int) Math.round(horizDir.x);
        int stepZ = (int) Math.round(horizDir.z);
        BlockPos direct = feet.offset(stepX, 0, stepZ);
        if (zombieoutbreak$isBlocking(level, direct)) {
            return direct;
        }
        if (stepX != 0 && stepZ != 0) {
            BlockPos adjX = feet.offset(stepX, 0, 0);
            if (zombieoutbreak$isBlocking(level, adjX)) {
                return adjX;
            }
            BlockPos adjZ = feet.offset(0, 0, stepZ);
            if (zombieoutbreak$isBlocking(level, adjZ)) {
                return adjZ;
            }
        }
        return null;
    }

    @Unique
    private static boolean zombieoutbreak$isClimbableDryBank(ServerLevel level, BlockPos feet, BlockPos bankPos) {
        if (bankPos == null) return false;
        if (zombieoutbreak$isBlocking(level, feet.above())) return false;
        if (zombieoutbreak$isBlocking(level, bankPos.above())) return false;
        if (level.getFluidState(bankPos.above()).is(FluidTags.WATER)) return false;
        return !zombieoutbreak$isBlocking(level, bankPos.above(2)) || ModConfig.isZombieCrawlingValue();
    }
}
