package com.example.espmod.mixin;

import com.example.espmod.EspConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Fullbright: report a huge gamma value to the renderer (the saved option is untouched). */
@Mixin(SimpleOption.class)
public abstract class GammaMixin {

    @Inject(method = "getValue", at = @At("RETURN"), cancellable = true, require = 0)
    private void espmod$fullbright(CallbackInfoReturnable<Object> cir) {
        if (!EspConfig.fullbrightActive()) return;
        GameOptions options = MinecraftClient.getInstance().options;
        if (options != null && (Object) this == options.getGamma()) {
            cir.setReturnValue(16.0);
        }
    }
}
