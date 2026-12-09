package com.example.zombieoutbreak.fabric;

import com.example.zombieoutbreak.ZombieOutbreakMod;
import com.example.zombieoutbreak.registry.ModItems;
import net.fabricmc.api.ModInitializer;

public class ZombieOutbreakFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        ZombieOutbreakMod.init();
        ModItems.register();
    }
}
