package com.example.deadsun.spawn;

import com.example.deadsun.awareness.FlankingHandler;
import com.example.deadsun.awareness.HordeHandler;
import com.example.deadsun.awareness.SoundTrackingHandler;
import com.example.deadsun.config.ModConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;

public class ZombieSpawnHandler {

    public static void tick(ServerLevel level) {
        if (!ModConfig.isFeaturesActive(level)) return;
        if (level.getDifficulty() == Difficulty.PEACEFUL) return;

        SoundTrackingHandler.tick(level);
        HordeHandler.tick(level);
        FlankingHandler.tick(level);
    }
}
