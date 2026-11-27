package com.example.deadsun.mixin;

import com.example.deadsun.config.ModConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.PatrolSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PatrolSpawner.class)
public abstract class PatrolSpawnerMixin {

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void deadsun$cancelPatrol(ServerLevel level, boolean forceSpawn, CallbackInfo ci) {
        if (!deadsun$isFeaturesActive(level)) return;
        if (ModConfig.isAllowOtherHostileMobsValue()) return;
        ci.cancel();
    }

    @Unique
    private static boolean deadsun$isFeaturesActive(ServerLevel level) {
        int days = ModConfig.getDaysBeforeActivationValue();
        if (days <= 0) return true;
        return level.getDefaultClockTime() / 24000 >= days;
    }
}
