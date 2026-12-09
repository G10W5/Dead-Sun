package com.example.zombieoutbreak.mixin;

import com.example.zombieoutbreak.awareness.AlphaZombieHandler;
import com.example.zombieoutbreak.awareness.ZombieVariantHandler;
import com.example.zombieoutbreak.config.ModConfig;
import com.example.zombieoutbreak.registry.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Inject(method = "getDefaultDimensions", at = @At("HEAD"), cancellable = true)
    private void zombieoutbreak$crawlDimensions(Pose pose, CallbackInfoReturnable<EntityDimensions> cir) {
        if ((Object) this instanceof Zombie z && !(z instanceof Drowned && z.isInWater()) && pose == Pose.SWIMMING) {
            cir.setReturnValue(EntityDimensions.scalable(0.8f, 0.8f).withEyeHeight(0.45f));
        }
    }

    @Inject(method = "dropAllDeathLoot", at = @At("HEAD"))
    private void zombieoutbreak$dropLootBag(ServerLevel level, DamageSource source, CallbackInfo ci) {
        if (!ModConfig.isFeaturesActive(level)) return;

        LivingEntity self = (LivingEntity) (Object) this;
        if (self instanceof Zombie zombie) {
            ZombieVariantHandler.clearFuse(level, zombie.getId());
            if (AlphaZombieHandler.isAlpha(zombie)) {
                self.spawnAtLocation(level, ModItems.LOOT_BAG);
                self.spawnAtLocation(level, Items.ENDER_PEARL);
                if (level.getRandom().nextFloat() < 0.5f) {
                    self.spawnAtLocation(level, Items.GOLD_INGOT);
                }
                if (level.getRandom().nextFloat() < 0.1f) {
                    self.spawnAtLocation(level, Items.DIAMOND);
                }
                for (int i = 0; i < 3 + level.getRandom().nextInt(3); i++) {
                    self.spawnAtLocation(level, Items.EXPERIENCE_BOTTLE);
                }
            } else {
                float lootChance = ModConfig.getLootBagDropChanceValue();
                if (level.getRandom().nextFloat() < lootChance) {
                    self.spawnAtLocation(level, ModItems.LOOT_BAG);
                }

                float pearlChance = ModConfig.getEnderPearlDropChanceValue();
                if (level.getRandom().nextFloat() < pearlChance) {
                    self.spawnAtLocation(level, Items.ENDER_PEARL);
                }
            }
        }
    }
}
