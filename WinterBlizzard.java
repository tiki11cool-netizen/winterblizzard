package com.winter.blizzard;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WinterBlizzard implements ModInitializer {
    public static final String MOD_ID = "winterblizzard";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        BlizzardConfig.load();
        BlizzardCommand.register();
        SnowManager.register();
        LOGGER.info("Winter Blizzard loaded (enabled = {})", BlizzardConfig.isEnabled());
    }
}
