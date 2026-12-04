package com.example.deadsun.spawn;

import net.minecraft.world.level.ChunkPos;

public interface LocalMobCapAccess {
    void deadsun$addSurfaceMonster(ChunkPos chunkPos);
    boolean deadsun$canSpawnSurfaceMonster(ChunkPos chunkPos, int surfaceCap);
}
