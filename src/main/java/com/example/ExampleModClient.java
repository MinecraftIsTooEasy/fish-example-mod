package com.example;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;

public final class ExampleModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ExampleMod.LOGGER.info("Client initialized");
    }

    public static void onResourcesReady(MinecraftClient client) {
        // examplemod.accesswidener makes this private field accessible to ordinary mod code.
        ExampleMod.LOGGER.info(I18n.translate("examplemod.resources.ready", client.resourcePacks.size()));
    }
}
