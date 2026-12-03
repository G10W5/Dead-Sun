package com.example.deadsun.neoforge;

import com.example.deadsun.client.ConfigScreenBuilder;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

final class NeoForgeClientConfig {
    private NeoForgeClientConfig() {}

    static void register(ModContainer container) {
        container.registerExtensionPoint(
                IConfigScreenFactory.class,
                (mc, parent) -> ConfigScreenBuilder.buildScreen(parent)
        );
    }
}
