package com.example.mixin.client;

import com.example.ExampleModClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class MinecraftClientMixin {
    @Inject(method = "startGame", at = @At("RETURN"))
    private void examplemod$onResourcesReady(CallbackInfo ci) {
        ExampleModClient.onResourcesReady((Minecraft) (Object) this);
    }
}
