package com.example.zombieoutbreak.neoforge;

import com.example.zombieoutbreak.ZombieOutbreakMod;
import com.example.zombieoutbreak.config.ModConfig;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod("zombieoutbreak")
public class ZombieOutbreakNeoForge {
    public ZombieOutbreakNeoForge(ModContainer container, IEventBus modEventBus) {
        ModConfig.load();
        if (FMLEnvironment.getDist().isClient() && ModList.get().isLoaded("cloth_config")) {
            NeoForgeClientConfig.register(container);
        }
        modEventBus.addListener(this::onRegister);
        ZombieOutbreakMod.LOGGER.info("Zombie Outbreak NeoForge initialized");
    }

    private void onRegister(RegisterEvent event) {
        event.register(net.minecraft.core.registries.Registries.ITEM, helper -> {
            com.example.zombieoutbreak.registry.ModItems.register();
        });
    }
}
