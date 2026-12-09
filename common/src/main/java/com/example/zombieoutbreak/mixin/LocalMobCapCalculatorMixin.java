package com.example.zombieoutbreak.mixin;

import com.example.zombieoutbreak.config.ModConfig;
import com.example.zombieoutbreak.spawn.LocalMobCapAccess;
import com.example.zombieoutbreak.spawn.MobCountsAccess;
import com.example.zombieoutbreak.spawn.NaturalSpawningHelper;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LocalMobCapCalculator;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Map;

@Mixin(LocalMobCapCalculator.class)
public abstract class LocalMobCapCalculatorMixin implements LocalMobCapAccess {

    @Shadow
    @Final
    private ChunkMap chunkMap;

    @Shadow
    @Final
    private Map<ServerPlayer, ?> playerMobCounts;

    @Shadow
    protected abstract List<ServerPlayer> getPlayersNear(ChunkPos chunkPos);

    @Unique
    private final Object2IntMap<ServerPlayer> zombieoutbreak$playerSurfaceMonsters = new Object2IntOpenHashMap<>();

    @Override
    public void zombieoutbreak$addSurfaceMonster(ChunkPos chunkPos) {
        for (ServerPlayer player : this.getPlayersNear(chunkPos)) {
            this.zombieoutbreak$playerSurfaceMonsters.mergeInt(player, 1, Integer::sum);
        }
    }

    @Override
    public boolean zombieoutbreak$canSpawnSurfaceMonster(ChunkPos chunkPos, int surfaceCap) {
        for (ServerPlayer player : this.getPlayersNear(chunkPos)) {
            if (this.zombieoutbreak$playerSurfaceMonsters.getOrDefault(player, 0) < surfaceCap) {
                return true;
            }
        }
        return false;
    }

    @Inject(method = "canSpawn", at = @At("HEAD"), cancellable = true)
    private void zombieoutbreak$applyDimensionLocalCap(
            MobCategory category,
            ChunkPos chunkPos,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (category != MobCategory.MONSTER) return;

        ServerLevel level = ((ChunkMapAccessor) this.chunkMap).zombieoutbreak$getLevel();
        if (!ModConfig.isFeaturesActive(level)) return;

        int cap = NaturalSpawningHelper.getDimensionMonsterCap(level);
        for (ServerPlayer player : this.getPlayersNear(chunkPos)) {
            Object counts = this.playerMobCounts.get(player);
            if (counts == null || ((MobCountsAccess) counts).zombieoutbreak$getCount(category) < cap) {
                cir.setReturnValue(true);
                return;
            }
        }
        cir.setReturnValue(false);
    }
}
