package com.winter.blizzard.client;

import com.winter.blizzard.BlizzardConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class WinterBlizzardClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlizzardConfig.load();
        ClientTickEvents.END_CLIENT_TICK.register(BlizzardParticles::tick);
    }
}
