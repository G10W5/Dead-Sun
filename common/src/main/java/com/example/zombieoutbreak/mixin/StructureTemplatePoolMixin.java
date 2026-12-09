package com.example.zombieoutbreak.mixin;

import com.example.zombieoutbreak.config.ModConfig;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(StructureTemplatePool.class)
public abstract class StructureTemplatePoolMixin {

    @Shadow
    @Final
    private ObjectArrayList<StructurePoolElement> templates;

    @Unique
    private volatile List<StructurePoolElement> zombieoutbreak$zombieTownCenters;

    @Inject(method = "getRandomTemplate", at = @At("HEAD"), cancellable = true)
    private void zombieoutbreak$forceAbandonedVillage(RandomSource random, CallbackInfoReturnable<StructurePoolElement> cir) {
        if (!ModConfig.isAbandonedVillagesValue()) return;
        if (this.templates.isEmpty()) return;

        List<StructurePoolElement> zombieCenters = zombieoutbreak$getZombieTownCenters();
        if (!zombieCenters.isEmpty()) {
            cir.setReturnValue(zombieCenters.get(random.nextInt(zombieCenters.size())));
        }
    }

    @Unique
    private List<StructurePoolElement> zombieoutbreak$getZombieTownCenters() {
        List<StructurePoolElement> cached = this.zombieoutbreak$zombieTownCenters;
        if (cached != null) return cached;

        List<StructurePoolElement> found = new ArrayList<>();
        for (StructurePoolElement element : this.templates) {
            if (element instanceof SinglePoolElement single) {
                try {
                    Identifier id = single.getTemplateLocation();
                    String path = id.getPath();
                    if (path.startsWith("village/") && path.contains("/zombie/town_centers/")) {
                        found.add(element);
                    }
                } catch (Exception ignored) {
                }
            }
        }

        List<StructurePoolElement> result = found.isEmpty() ? List.of() : List.copyOf(found);
        this.zombieoutbreak$zombieTownCenters = result;
        return result;
    }
}
