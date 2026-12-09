package com.example.zombieoutbreak;

import com.example.zombieoutbreak.config.ModConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ZombieOutbreakMod {
    public static final String MOD_ID = "zombieoutbreak";
    public static final Logger LOGGER = LoggerFactory.getLogger("zombieoutbreak");

    public static void init() {
        ModConfig.load();
        LOGGER.info("Zombie Outbreak initialized");
    }
}
