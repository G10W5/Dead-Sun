package com.example.zombieoutbreak.spawn;

import net.minecraft.world.level.ChunkPos;

public interface LocalMobCapAccess {
    void zombieoutbreak$addSurfaceMonster(ChunkPos chunkPos);
    boolean zombieoutbreak$canSpawnSurfaceMonster(ChunkPos chunkPos, int surfaceCap);
}
