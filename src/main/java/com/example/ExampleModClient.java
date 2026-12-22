package com.example;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;

public final class ExampleModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ExampleMod.LOGGER.info("Client initialized");
    }

    public static void onResourcesReady(Minecraft client) {
        // examplemod.accesswidener makes this private field accessible to ordinary mod code.
        ExampleMod.LOGGER.info(I18n.getStringParams("examplemod.resources.ready", client.defaultResourcePacks.size()));
    }
}
