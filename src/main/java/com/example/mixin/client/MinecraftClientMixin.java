package com.example.mixin.client;

import com.example.ExampleModClient;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
abstract class MinecraftClientMixin {
    @Inject(method = "initializeGame", at = @At("RETURN"))
    private void examplemod$onResourcesReady(CallbackInfo ci) {
        ExampleModClient.onResourcesReady((MinecraftClient) (Object) this);
    }
}
