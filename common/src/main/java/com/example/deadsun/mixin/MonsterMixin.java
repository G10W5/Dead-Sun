package com.example.deadsun.mixin;

import com.example.deadsun.config.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.LevelReader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Monster.class)
public abstract class MonsterMixin {

    @Inject(method = "getWalkTargetValue", at = @At("HEAD"), cancellable = true)
    private void deadsun$allowOpenSkyWalkAndSpawn(
            BlockPos pos,
            LevelReader level,
            CallbackInfoReturnable<Float> cir
    ) {
        if ((Object) this instanceof Zombie self && ModConfig.isFeaturesActive(self.level())) {
            cir.setReturnValue(0.0F);
        }
    }
}
