package com.example.deadsun.mixin;

import com.example.deadsun.config.ModConfig;
import com.example.deadsun.spawn.NaturalSpawningHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NaturalSpawner.class)
public abstract class NaturalSpawnerMixin {

    @Inject(
            method = "mobsAt",
            at = @At("RETURN"),
            cancellable = true
    )
    private static void deadsun$modifyMonsterPool(
            ServerLevel level,
            StructureManager structureManager,
            ChunkGenerator chunkGenerator,
            MobCategory category,
            BlockPos pos,
            Holder<Biome> biome,
            CallbackInfoReturnable<WeightedList<MobSpawnSettings.SpawnerData>> cir
    ) {
        if (category != MobCategory.MONSTER) return;
        if (!ModConfig.isFeaturesActive(level)) return;

        WeightedList<MobSpawnSettings.SpawnerData> original = cir.getReturnValue();
        WeightedList<MobSpawnSettings.SpawnerData> modified =
                NaturalSpawningHelper.modifyMonsterPool(level, original);
        if (modified != original) {
            cir.setReturnValue(modified);
        }
    }
}
