package com.example.espmod.mixin;

import com.example.espmod.EspConfig;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * FPS: skip rendering non-player entities (mobs, items, armor stands...) that
 * are further than the configured distance. Players are never culled.
 * require = 0 so a mapping change can never crash the game on startup.
 */
@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {

    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true, require = 0)
    private void espmod$cullFarEntities(Entity entity, Frustum frustum,
                                        double x, double y, double z,
                                        CallbackInfoReturnable<Boolean> cir) {
        if (!EspConfig.cullingActive() || entity instanceof PlayerEntity) return;

        double max = EspConfig.CULL_DISTANCES[EspConfig.cullDistanceIndex];
        double dx = entity.getX() - x;
        double dy = entity.getY() - y;
        double dz = entity.getZ() - z;
        if (dx * dx + dy * dy + dz * dz > max * max) {
            cir.setReturnValue(false);
        }
    }
}
