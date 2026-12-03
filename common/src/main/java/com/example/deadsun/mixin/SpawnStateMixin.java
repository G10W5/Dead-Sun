package com.example.deadsun.mixin;

import com.example.deadsun.config.ModConfig;
import com.example.deadsun.spawn.NaturalSpawningHelper;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.LocalMobCapCalculator;
import net.minecraft.world.level.NaturalSpawner;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NaturalSpawner.SpawnState.class)
public abstract class SpawnStateMixin {

    @Shadow
    @Final
    private int spawnableChunkCount;

    @Shadow
    @Final
    private Object2IntOpenHashMap<MobCategory> mobCategoryCounts;

    @Shadow
    @Final
    private LocalMobCapCalculator localMobCapCalculator;

    @Inject(method = "canSpawnForCategoryGlobal", at = @At("HEAD"), cancellable = true)
    private void deadsun$applyDimensionGlobalCap(
            MobCategory category,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (category != MobCategory.MONSTER) return;
        if (this.localMobCapCalculator == null) return;

        ServerLevel level = ((ChunkMapAccessor) ((LocalMobCapCalculatorAccessor) this.localMobCapCalculator)
                .deadsun$getChunkMap()).deadsun$getLevel();
        if (!ModConfig.isFeaturesActive(level)) return;

        int perPlayerCap = NaturalSpawningHelper.getDimensionMonsterCap(level);
        int cap = perPlayerCap * this.spawnableChunkCount / NaturalSpawningHelper.VANILLA_MAGIC_CHUNK_COUNT;
        if (cap == 0 && this.spawnableChunkCount > 0 && perPlayerCap > 0) {
            cap = 1;
        }
        cir.setReturnValue(this.mobCategoryCounts.getInt(category) < cap);
    }
}
