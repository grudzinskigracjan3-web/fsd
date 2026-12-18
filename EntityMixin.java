package com.example.espmod.mixin;

import com.example.espmod.EspConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Colours the outline of other players by distance. */
@Mixin(Entity.class)
public abstract class EntityMixin {

    @Inject(method = "getTeamColorValue", at = @At("HEAD"), cancellable = true)
    private void espmod$outlineColor(CallbackInfoReturnable<Integer> cir) {
        Entity self = (Entity) (Object) this;
        MinecraftClient client = MinecraftClient.getInstance();
        if (EspConfig.outlinesActive()
                && self instanceof PlayerEntity
                && client.player != null
                && self != client.player) {
            cir.setReturnValue(EspConfig.colorForDistance(self.distanceTo(client.player)));
        }
    }
}
