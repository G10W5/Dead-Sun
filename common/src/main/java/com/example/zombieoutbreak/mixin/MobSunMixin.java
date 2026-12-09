package com.example.zombieoutbreak.mixin;

import com.example.zombieoutbreak.config.ModConfig;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.zombie.Zombie;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class MobSunMixin {

    @Inject(method = "burnUndead", at = @At("HEAD"), cancellable = true)
    private void zombieoutbreak$preventSunBurn(CallbackInfo ci) {
        if (!((Object) this instanceof Zombie self)) return;
        if (!ModConfig.isFeaturesActive(self.level())) return;
        ci.cancel();
    }
}
