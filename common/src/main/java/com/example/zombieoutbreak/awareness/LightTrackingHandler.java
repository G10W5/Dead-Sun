package com.example.zombieoutbreak.awareness;

import com.example.zombieoutbreak.config.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.LightLayer;

public class LightTrackingHandler {

    public static void tick(ServerLevel level, Zombie zombie) {
        if (!ModConfig.isLightTrackingValue()) return;
        if (!ModConfig.isFeaturesActive(level)) return;
        if (!isNight(level)) return;
        if (zombie.getTarget() != null) return;
        if (!zombie.onGround()) return;

        if (level.getRandom().nextInt(160) != 0) return;

        int range = ModConfig.getLightSearchRangeValue();
        tryPathToLight(level, zombie, range);
    }

    private static void tryPathToLight(ServerLevel level, Zombie zombie, int range) {
        float minBrightness = ModConfig.getLightMinBrightnessValue();

        for (int attempt = 0; attempt < 8; attempt++) {
            int x = (int) zombie.getX() + level.getRandom().nextIntBetweenInclusive(-range, range);
            int y = (int) zombie.getY() + level.getRandom().nextIntBetweenInclusive(-8, 16);
            int z = (int) zombie.getZ() + level.getRandom().nextIntBetweenInclusive(-range, range);

            BlockPos pos = new BlockPos(x, y, z);
            if (!level.isLoaded(pos)) continue;

            float brightness = level.getBrightness(LightLayer.BLOCK, pos) / 15.0f;
            if (brightness < minBrightness) continue;

            zombie.getNavigation().moveTo(x + 0.5, y, z + 0.5, 0.8);
            return;
        }
    }

    private static boolean isNight(ServerLevel level) {
        return !level.isBrightOutside();
    }
}
