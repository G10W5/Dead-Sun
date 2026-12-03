package com.example.deadsun.mixin;

import com.example.deadsun.config.ModConfig;
import com.example.deadsun.spawn.MobCountsAccess;
import com.example.deadsun.spawn.NaturalSpawningHelper;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LocalMobCapCalculator;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Map;

@Mixin(LocalMobCapCalculator.class)
public abstract class LocalMobCapCalculatorMixin {

    @Shadow
    @Final
    private ChunkMap chunkMap;

    @Shadow
    @Final
    private Map<ServerPlayer, ?> playerMobCounts;

    @Shadow
    protected abstract List<ServerPlayer> getPlayersNear(ChunkPos chunkPos);

    @Inject(method = "canSpawn", at = @At("HEAD"), cancellable = true)
    private void deadsun$applyDimensionLocalCap(
            MobCategory category,
            ChunkPos chunkPos,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (category != MobCategory.MONSTER) return;

        ServerLevel level = ((ChunkMapAccessor) this.chunkMap).deadsun$getLevel();
        if (!ModConfig.isFeaturesActive(level)) return;

        int cap = NaturalSpawningHelper.getDimensionMonsterCap(level);
        for (ServerPlayer player : this.getPlayersNear(chunkPos)) {
            Object counts = this.playerMobCounts.get(player);
            if (counts == null || ((MobCountsAccess) counts).deadsun$getCount(category) < cap) {
                cir.setReturnValue(true);
                return;
            }
        }
        cir.setReturnValue(false);
    }
}
