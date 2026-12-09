package com.example.zombieoutbreak.spawn;

import com.example.zombieoutbreak.awareness.FlankingHandler;
import com.example.zombieoutbreak.awareness.HordeHandler;
import com.example.zombieoutbreak.awareness.SoundTrackingHandler;
import com.example.zombieoutbreak.config.ModConfig;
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
