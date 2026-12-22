package com.example.mixin;

import com.example.ExampleMod;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Runs for both single-player worlds and dedicated servers.
@Mixin(MinecraftServer.class)
abstract class MinecraftServerMixin {
    @Inject(method = "initialWorldChunkLoad", at = @At("RETURN"))
    private void examplemod$onWorldReady(CallbackInfo ci) {
        ExampleMod.LOGGER.info("World is ready!");
    }
}
