package com.example.deadsun.neoforge;

import com.example.deadsun.DeadSunMod;
import com.example.deadsun.config.ModConfig;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod("deadsun")
public class DeadSunNeoForge {
    public DeadSunNeoForge(ModContainer container, IEventBus modEventBus) {
        ModConfig.load();
        if (FMLEnvironment.getDist().isClient() && ModList.get().isLoaded("cloth_config")) {
            NeoForgeClientConfig.register(container);
        }
        modEventBus.addListener(this::onRegister);
        DeadSunMod.LOGGER.info("Dead Sun NeoForge initialized");
    }

    private void onRegister(RegisterEvent event) {
        event.register(net.minecraft.core.registries.Registries.ITEM, helper -> {
            com.example.deadsun.registry.ModItems.register();
        });
    }
}
