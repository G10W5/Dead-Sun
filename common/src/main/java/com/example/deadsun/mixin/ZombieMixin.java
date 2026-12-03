package com.example.deadsun.mixin;

import com.example.deadsun.awareness.AlphaZombieHandler;
import com.example.deadsun.awareness.ZombieVariantHandler;
import com.example.deadsun.config.ModConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Zombie.class)
public abstract class ZombieMixin {

    @Inject(method = "finalizeSpawn", at = @At("RETURN"))
    private void deadsun$onFinalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            EntitySpawnReason reason,
            SpawnGroupData spawnData,
            CallbackInfoReturnable<SpawnGroupData> cir
    ) {
        Zombie self = (Zombie) (Object) this;
        if (!ModConfig.isAllowBabyZombiesValue()) {
            self.setBaby(false);
        }

        if (reason == EntitySpawnReason.NATURAL && ModConfig.isFeaturesActive(level.getLevel())) {
            // Preserve Drowned (tridents/water) and Zombie Villagers (curable) from variant overrides
            if (!(self instanceof Drowned) && !(self instanceof ZombieVillager)) {
                ServerLevel serverLevel = level.getLevel();
                if (AlphaZombieHandler.shouldSpawnAlpha(serverLevel)) {
                    AlphaZombieHandler.markAsAlpha(self);
                }
                ZombieVariantHandler.assignVariant(self);
            }
        }
    }
}
