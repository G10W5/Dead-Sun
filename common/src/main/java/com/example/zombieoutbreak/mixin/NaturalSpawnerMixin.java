package com.example.zombieoutbreak.mixin;

import com.example.zombieoutbreak.config.ModConfig;
import com.example.zombieoutbreak.spawn.LocalMobCapAccess;
import com.example.zombieoutbreak.spawn.NaturalSpawningHelper;
import com.example.zombieoutbreak.spawn.SpawnStateAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LocalMobCapCalculator;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.StructureManager;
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
    private static void zombieoutbreak$modifyMonsterPool(
            ServerLevel level,
            StructureManager structureManager,
            ChunkGenerator chunkGenerator,
            MobCategory category,
            BlockPos pos,
            CallbackInfoReturnable<WeightedList<MobSpawnSettings.SpawnerData>> cir
    ) {
        if (category != MobCategory.MONSTER) return;
        if (!ModConfig.isFeaturesActive(level)) return;

        WeightedList<MobSpawnSettings.SpawnerData> original = cir.getReturnValue();
        WeightedList<MobSpawnSettings.SpawnerData> modified =
                NaturalSpawningHelper.modifyMonsterPool(level, pos, original);
        if (modified != original) {
            cir.setReturnValue(modified);
        }
    }

    @Inject(method = "createState", at = @At("RETURN"))
    private static void zombieoutbreak$countSurfaceMonsters(
            int spawnableChunkCount,
            ServerLevel level,
            NaturalSpawner.ChunkGetter chunkGetter,
            LocalMobCapCalculator localMobCapCalculator,
            CallbackInfoReturnable<NaturalSpawner.SpawnState> cir
    ) {
        NaturalSpawner.SpawnState state = cir.getReturnValue();
        if (state == null || localMobCapCalculator == null) return;
        if (level.dimension() != Level.OVERWORLD || !ModConfig.isFeaturesActive(level)) return;

        for (Entity entity : level.getAllEntities()) {
            if (!(entity instanceof Mob mob)) continue;
            if (mob.isPersistenceRequired() || mob.requiresCustomPersistence()) continue;
            if (mob.getType().getCategory() != MobCategory.MONSTER) continue;

            BlockPos pos = mob.blockPosition();
            chunkGetter.query(ChunkPos.pack(pos), chunk -> {
                if (NaturalSpawningHelper.isSurfaceSpawnPos(level, pos)) {
                    ((SpawnStateAccess) state).zombieoutbreak$addSurfaceMonster();
                    ((LocalMobCapAccess) localMobCapCalculator).zombieoutbreak$addSurfaceMonster(chunk.getPos());
                }
            });
        }
    }
}
