package com.example.zombieoutbreak.mixin;

import com.example.zombieoutbreak.spawn.MobCountsAccess;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.world.entity.MobCategory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(targets = "net.minecraft.world.level.LocalMobCapCalculator$MobCounts")
public abstract class MobCountsMixin implements MobCountsAccess {

    @Shadow
    @Final
    private Object2IntMap<MobCategory> counts;

    @Override
    public int zombieoutbreak$getCount(MobCategory category) {
        return this.counts.getOrDefault(category, 0);
    }
}
