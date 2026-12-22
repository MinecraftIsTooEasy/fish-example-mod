package com.example;

import net.fabricmc.api.DedicatedServerModInitializer;

public final class ExampleModServer implements DedicatedServerModInitializer {
    @Override
    public void onInitializeServer() {
        ExampleMod.LOGGER.info("Dedicated server initialized");
    }
}
