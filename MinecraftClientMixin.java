package com.example.espmod.mixin;

import com.example.espmod.EspConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Makes the vanilla glow-outline pass include other players (drawn through walls). */
@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {

    @Inject(method = "hasOutline", at = @At("HEAD"), cancellable = true)
    private void espmod$forceOutline(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (EspConfig.outlinesActive()
                && entity instanceof PlayerEntity
                && entity != ((MinecraftClient) (Object) this).player) {
            cir.setReturnValue(true);
        }
    }
}
