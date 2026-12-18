package com.example.espmod.mixin;

import com.example.espmod.EspConfig;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * X-ray: without this, vanilla's chunk-visibility graph treats solid rock as a
 * wall and never renders chunks behind it, so ores deeper inside would not show.
 * Targeted by name so a missing class in another version can't break compilation.
 */
@Mixin(targets = "net.minecraft.client.render.chunk.ChunkOcclusionDataBuilder")
public abstract class ChunkOcclusionMixin {

    @Inject(method = "markClosed(Lnet/minecraft/util/math/BlockPos;)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void espmod$noOcclusion(BlockPos pos, CallbackInfo ci) {
        if (EspConfig.xrayActive()) {
            ci.cancel();
        }
    }
}
