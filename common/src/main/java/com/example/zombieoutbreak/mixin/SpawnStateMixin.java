package com.example.zombieoutbreak.mixin;

import com.example.zombieoutbreak.config.ModConfig;
import com.example.zombieoutbreak.spawn.LocalMobCapAccess;
import com.example.zombieoutbreak.spawn.NaturalSpawningHelper;
import com.example.zombieoutbreak.spawn.SpawnStateAccess;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LocalMobCapCalculator;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NaturalSpawner.SpawnState.class)
public abstract class SpawnStateMixin implements SpawnStateAccess {

    @Shadow
    @Final
    private int spawnableChunkCount;

    @Shadow
    @Final
    private Object2IntOpenHashMap<MobCategory> mobCategoryCounts;

    @Shadow
    @Final
    private LocalMobCapCalculator localMobCapCalculator;

    @Unique
    private int zombieoutbreak$surfaceMonsterCount = 0;

    @Override
    public void zombieoutbreak$addSurfaceMonster() {
        this.zombieoutbreak$surfaceMonsterCount++;
    }

    @Inject(method = "canSpawnForCategoryGlobal", at = @At("HEAD"), cancellable = true)
    private void zombieoutbreak$applyDimensionGlobalCap(
            MobCategory category,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (category != MobCategory.MONSTER) return;
        if (this.localMobCapCalculator == null) return;

        ServerLevel level = ((ChunkMapAccessor) ((LocalMobCapCalculatorAccessor) this.localMobCapCalculator)
                .zombieoutbreak$getChunkMap()).zombieoutbreak$getLevel();
        if (!ModConfig.isFeaturesActive(level)) return;

        int perPlayerCap = NaturalSpawningHelper.getDimensionMonsterCap(level);
        int cap = perPlayerCap * this.spawnableChunkCount / NaturalSpawningHelper.VANILLA_MAGIC_CHUNK_COUNT;
        if (cap == 0 && this.spawnableChunkCount > 0 && perPlayerCap > 0) {
            cap = 1;
        }
        cir.setReturnValue(this.mobCategoryCounts.getInt(category) < cap);
    }

    @Inject(method = "canSpawn", at = @At("HEAD"), cancellable = true)
    private void zombieoutbreak$enforceOverworldSurfaceShare(
            EntityType<?> type,
            Level spawnLevel,
            BlockPos pos,
            ChunkAccess chunk,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (type.getCategory() != MobCategory.MONSTER || this.localMobCapCalculator == null) return;

        ServerLevel level = ((ChunkMapAccessor) ((LocalMobCapCalculatorAccessor) this.localMobCapCalculator)
                .zombieoutbreak$getChunkMap()).zombieoutbreak$getLevel();
        if (level.dimension() != Level.OVERWORLD || !ModConfig.isFeaturesActive(level)) return;
        if (!NaturalSpawningHelper.isSurfaceSpawnPos(level, pos)) return;

        int perPlayerSurfaceCap = NaturalSpawningHelper.getOverworldSurfaceCap();
        int globalSurfaceCap = perPlayerSurfaceCap * this.spawnableChunkCount
                / NaturalSpawningHelper.VANILLA_MAGIC_CHUNK_COUNT;
        if (globalSurfaceCap == 0 && this.spawnableChunkCount > 0 && perPlayerSurfaceCap > 0) {
            globalSurfaceCap = 1;
        }

        if (this.zombieoutbreak$surfaceMonsterCount >= globalSurfaceCap
                || !((LocalMobCapAccess) this.localMobCapCalculator)
                .zombieoutbreak$canSpawnSurfaceMonster(ChunkPos.containing(pos), perPlayerSurfaceCap)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "afterSpawn", at = @At("RETURN"))
    private void zombieoutbreak$trackSurfaceMonsterSpawn(Mob mob, ChunkAccess chunk, CallbackInfo ci) {
        if (mob.getType().getCategory() != MobCategory.MONSTER || this.localMobCapCalculator == null) return;

        ServerLevel level = ((ChunkMapAccessor) ((LocalMobCapCalculatorAccessor) this.localMobCapCalculator)
                .zombieoutbreak$getChunkMap()).zombieoutbreak$getLevel();
        if (level.dimension() != Level.OVERWORLD || !ModConfig.isFeaturesActive(level)) return;

        BlockPos pos = mob.blockPosition();
        if (NaturalSpawningHelper.isSurfaceSpawnPos(level, pos)) {
            this.zombieoutbreak$surfaceMonsterCount++;
            ((LocalMobCapAccess) this.localMobCapCalculator).zombieoutbreak$addSurfaceMonster(ChunkPos.containing(pos));
        }
    }
}
