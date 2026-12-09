package com.example.zombieoutbreak.spawn;

import com.example.zombieoutbreak.config.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;

public final class NaturalSpawningHelper {

    public static final int VANILLA_MAGIC_CHUNK_COUNT = 289;
    public static final float OVERWORLD_SURFACE_CAP_SHARE = 0.40f;

    public static final EntityType<?> ZOMBIE =
            BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("zombie"));
    public static final EntityType<?> HUSK =
            BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("husk"));
    public static final EntityType<?> FROSTBITE =
            BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("frostbite"));
    public static final EntityType<?> DROWNED =
            BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("drowned"));
    public static final EntityType<?> ZOMBIE_VILLAGER =
            BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("zombie_villager"));

    private NaturalSpawningHelper() {}

    public static boolean isZombieFamily(EntityType<?> type) {
        return type == ZOMBIE
                || type == HUSK
                || type == FROSTBITE
                || type == DROWNED
                || type == ZOMBIE_VILLAGER;
    }

    public static int getDimensionMonsterCap(ServerLevel level) {
        if (level.dimension() == Level.END) return ModConfig.getMaxZombiesEndValue();
        if (level.dimension() == Level.NETHER) return ModConfig.getMaxZombiesNetherValue();
        return ModConfig.getMaxZombiesOverworldValue();
    }

    public static int getOverworldSurfaceCap() {
        int totalCap = ModConfig.getMaxZombiesOverworldValue();
        if (totalCap <= 0) return 0;
        return Math.max(1, Math.round(totalCap * OVERWORLD_SURFACE_CAP_SHARE));
    }

    public static boolean isSurfaceSpawnPos(ServerLevel level, BlockPos pos) {
        return level.getBrightness(LightLayer.SKY, pos) >= 8;
    }

    public static boolean canFrostbiteSpawnAt(ServerLevelAccessor level, BlockPos pos) {
        if (level.getBiome(pos).is(BiomeTags.SPAWNS_COLD_VARIANTS_UNDERGROUND)) {
            return true;
        }
        BlockPos above = pos;
        do {
            above = above.above();
        } while (level.getBlockState(above).is(Blocks.POWDER_SNOW));
        return level.canSeeSky(above.below());
    }

    /**
     * Transforms vanilla's MONSTER spawn pool for a position while preserving empty
     * monster-free safe biomes (e.g. Mushroom Fields, Deep Dark) and deterministic
     * entries so NaturalSpawner#canSpawnMobAt validates consistently.
     */
    public static WeightedList<MobSpawnSettings.SpawnerData> modifyMonsterPool(
            ServerLevel level,
            BlockPos pos,
            WeightedList<MobSpawnSettings.SpawnerData> original
    ) {
        if (original == null || original.isEmpty()) {
            return original;
        }

        boolean isNetherOrEnd = level.dimension() == Level.NETHER || level.dimension() == Level.END;
        int minCount;
        int maxCount;
        if (!ModConfig.isGroupSpawningValue()) {
            minCount = 1;
            maxCount = 1;
        } else if (isNetherOrEnd) {
            minCount = 1;
            maxCount = Math.min(2, Math.max(1, ModConfig.getMaxGroupSizeValue()));
        } else {
            minCount = Math.max(1, ModConfig.getMinGroupSizeValue());
            maxCount = Math.max(minCount, ModConfig.getMaxGroupSizeValue());
        }

        if (ModConfig.isAllowOtherHostileMobsValue()) {
            boolean hasZombieEntry = false;
            WeightedList.Builder<MobSpawnSettings.SpawnerData> builder = WeightedList.builder();
            for (Weighted<MobSpawnSettings.SpawnerData> entry : original.unwrap()) {
                MobSpawnSettings.SpawnerData data = entry.value();
                if (isZombieFamily(data.type())) {
                    hasZombieEntry = true;
                    builder.add(withConfiguredCounts(data, minCount, maxCount), entry.weight());
                } else {
                    builder.add(data, entry.weight());
                }
            }
            if (!hasZombieEntry) {
                builder.add(new MobSpawnSettings.SpawnerData(ZOMBIE, countRange(minCount, maxCount)), 40);
            }
            return builder.build();
        }

        // Zombie-only mode
        if (ModConfig.isUseBiomeZombieVariantsValue()) {
            boolean inWater = level.getFluidState(pos).is(FluidTags.WATER);
            boolean canSeeSky = level.canSeeSky(pos);
            boolean canFrostbite = canFrostbiteSpawnAt(level, pos);
            WeightedList.Builder<MobSpawnSettings.SpawnerData> builder = WeightedList.builder();
            boolean foundAny = false;
            for (Weighted<MobSpawnSettings.SpawnerData> entry : original.unwrap()) {
                MobSpawnSettings.SpawnerData data = entry.value();
                if (isZombieFamily(data.type())) {
                    if (data.type() == DROWNED && !inWater) continue;
                    if (data.type() == HUSK && !canSeeSky) continue;
                    if (data.type() == FROSTBITE && !canFrostbite) continue;
                    foundAny = true;
                    builder.add(withConfiguredCounts(data, minCount, maxCount), entry.weight());
                }
            }
            if (foundAny) {
                return builder.build();
            }
        }

        // Fallback for dimensions/biomes without native zombie entries (Nether, End, etc.)
        // or when biome variants are disabled
        return WeightedList.<MobSpawnSettings.SpawnerData>builder()
                .add(new MobSpawnSettings.SpawnerData(ZOMBIE, countRange(minCount, maxCount)), 100)
                .build();
    }

    private static IntProvider countRange(int minCount, int maxCount) {
        return minCount >= maxCount ? ConstantInt.of(minCount) : UniformInt.of(minCount, maxCount);
    }

    private static MobSpawnSettings.SpawnerData withConfiguredCounts(
            MobSpawnSettings.SpawnerData data, int minCount, int maxCount) {
        EntityType<?> type = data.type();
        if (type == ZOMBIE_VILLAGER) {
            return new MobSpawnSettings.SpawnerData(type, ConstantInt.of(1));
        }
        if (type == DROWNED) {
            return new MobSpawnSettings.SpawnerData(type, countRange(1, Math.min(2, maxCount)));
        }
        return new MobSpawnSettings.SpawnerData(type, countRange(minCount, maxCount));
    }

    /**
     * Validates natural zombie-family spawns: ignores sky light (allowing broad daylight),
     * while enforcing Peaceful difficulty, vanilla block/water placement rules, optional
     * block-light threshold, and torch/lantern safety zones.
     */
    @SuppressWarnings("unchecked")
    public static boolean checkZombieSpawnRules(
            EntityType<?> type,
            ServerLevelAccessor level,
            EntitySpawnReason reason,
            BlockPos pos,
            RandomSource random
    ) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) return false;

        boolean isSpawner = EntitySpawnReason.isSpawner(reason);

        if (!isSpawner) {
            int maxBlockLight = ModConfig.getMaxBlockLightValue();
            if (maxBlockLight >= 0 && level.getBrightness(LightLayer.BLOCK, pos) > maxBlockLight) {
                return false;
            }
        }

        if (type == DROWNED) {
            if (!isSpawner) {
                if (!level.getFluidState(pos.below()).is(FluidTags.WATER)
                        || !level.getFluidState(pos).is(FluidTags.WATER)) {
                    return false;
                }
                if (reason != EntitySpawnReason.REINFORCEMENT) {
                    boolean frequent = level.getBiome(pos).is(BiomeTags.MORE_FREQUENT_DROWNED_SPAWNS);
                    if (frequent) {
                        if (random.nextInt(15) != 0) return false;
                    } else {
                        if (random.nextInt(40) != 0 || pos.getY() >= level.getSeaLevel() - 5) return false;
                    }
                }
            }
        } else {
            if (!Mob.checkMobSpawnRules((EntityType<? extends Mob>) type, level, reason, pos, random)) {
                return false;
            }
            if (type == HUSK && !isSpawner && !level.canSeeSky(pos)) {
                return false;
            }
            if (type == FROSTBITE && !isSpawner && !canFrostbiteSpawnAt(level, pos)) {
                return false;
            }
        }

        if (!isSpawner && isNearbyTorch(level, pos)) {
            return false;
        }

        return true;
    }

    public static boolean isNearbyTorch(ServerLevelAccessor level, BlockPos pos) {
        int radius = ModConfig.getTorchRadiusValue();
        if (radius <= 0) return false;

        int radiusSq = radius * radius;
        int yRange = Math.min(radius, 8);
        int baseX = pos.getX();
        int baseY = pos.getY();
        int baseZ = pos.getZ();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int dx = -radius; dx <= radius; dx++) {
            int dxSq = dx * dx;
            for (int dz = -radius; dz <= radius; dz++) {
                int horizSq = dxSq + dz * dz;
                if (horizSq > radiusSq) continue;
                for (int dy = -yRange; dy <= yRange; dy++) {
                    if (horizSq + dy * dy > radiusSq) continue;
                    cursor.set(baseX + dx, baseY + dy, baseZ + dz);
                    Block block = level.getBlockState(cursor).getBlock();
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
}
