package com.example.deadsun.mixin;

import com.example.deadsun.config.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SpawnPlacements.class)
public abstract class SpawnPlacementsMixin {

    @Unique
    private static final EntityType<?> DEADSUN_ZOMBIE =
            BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("zombie"));
    @Unique
    private static final EntityType<?> DEADSUN_HUSK =
            BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("husk"));
    @Unique
    private static final EntityType<?> DEADSUN_DROWNED =
            BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("drowned"));
    @Unique
    private static final EntityType<?> DEADSUN_ZOMBIE_VILLAGER =
            BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("zombie_villager"));

    @Unique
    private static boolean deadsun$isZombieVariant(EntityType<?> type) {
        return type == DEADSUN_ZOMBIE
                || type == DEADSUN_HUSK
                || type == DEADSUN_DROWNED
                || type == DEADSUN_ZOMBIE_VILLAGER;
    }

    @Unique
    private static boolean deadsun$isNearbyTorch(ServerLevelAccessor level, BlockPos pos) {
        int radius = ModConfig.getTorchRadiusValue();
        int radiusSq = radius * radius;
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    if (x * x + y * y + z * z > radiusSq) continue;
                    Block block = level.getBlockState(pos.offset(x, y, z)).getBlock();
                    if (block == Blocks.TORCH || block == Blocks.WALL_TORCH
                            || block == Blocks.SOUL_TORCH || block == Blocks.SOUL_WALL_TORCH
                            || block == Blocks.COPPER_TORCH || block == Blocks.COPPER_WALL_TORCH
                            || block instanceof LanternBlock) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Inject(method = "checkSpawnRules", at = @At("HEAD"), cancellable = true)
    private static <T extends Entity> void deadsun$allowZombieSpawns(
            EntityType<T> type, ServerLevelAccessor level,
            EntitySpawnReason reason,
            BlockPos pos, RandomSource random,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!ModConfig.isFeaturesActive(level.getLevel())) return;

        if (deadsun$isZombieVariant(type)) {
            if (level.getDifficulty() == Difficulty.PEACEFUL || deadsun$isNearbyTorch(level, pos)) {
                cir.setReturnValue(false);
            } else {
                cir.setReturnValue(true);
            }
        }
    }
}
