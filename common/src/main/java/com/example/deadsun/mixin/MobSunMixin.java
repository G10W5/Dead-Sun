package com.example.deadsun.mixin;

import com.example.deadsun.config.ModConfig;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.zombie.Zombie;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class MobSunMixin {

    @Inject(method = "burnUndead", at = @At("HEAD"), cancellable = true)
    private void deadsun$preventSunBurn(CallbackInfo ci) {
        if (!((Object) this instanceof Zombie self)) return;
        if (!deadsun$isFeaturesActive(self)) return;
        ci.cancel();
    }

    @Unique
    private static boolean deadsun$isFeaturesActive(Zombie self) {
        int days = ModConfig.getDaysBeforeActivationValue();
        if (days <= 0) return true;
        return self.level().getDefaultClockTime() / 24000 >= days;
    }
}
