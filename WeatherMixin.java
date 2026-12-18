package com.example.espmod.mixin;

import com.example.espmod.EspConfig;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** No rain/thunder visuals on the client (the integrated server's weather is not touched). */
@Mixin(World.class)
public abstract class WeatherMixin {

    @Inject(method = "getRainGradient", at = @At("HEAD"), cancellable = true, require = 0)
    private void espmod$noRain(float delta, CallbackInfoReturnable<Float> cir) {
        if (EspConfig.noRainActive() && ((World) (Object) this).isClient()) {
            cir.setReturnValue(0f);
        }
    }

    @Inject(method = "getThunderGradient", at = @At("HEAD"), cancellable = true, require = 0)
    private void espmod$noThunder(float delta, CallbackInfoReturnable<Float> cir) {
        if (EspConfig.noRainActive() && ((World) (Object) this).isClient()) {
            cir.setReturnValue(0f);
        }
    }
}
