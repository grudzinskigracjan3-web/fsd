package com.example.espmod.mixin;

import com.example.espmod.EspConfig;
import com.example.espmod.world.XrayBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * X-ray: decide per block whether its faces are drawn at all.
 * Two overloads are hooked because the signature differs between Minecraft
 * versions; whichever one doesn't exist is simply skipped (require = 0).
 */
@Mixin(Block.class)
public abstract class BlockXrayMixin {

    // Newer signature: (state, neighbourState, side)
    @Inject(method = "shouldDrawSide(Lnet/minecraft/block/BlockState;Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/Direction;)Z",
            at = @At("HEAD"), cancellable = true, require = 0)
    private static void espmod$xrayNew(BlockState state, BlockState neighbor, Direction side,
                                       CallbackInfoReturnable<Boolean> cir) {
        if (EspConfig.xrayActive()) {
            cir.setReturnValue(XrayBlocks.shouldDraw(state.getBlock()));
        }
    }

    // Older signature: (state, world, pos, side, otherPos)
    @Inject(method = "shouldDrawSide(Lnet/minecraft/block/BlockState;Lnet/minecraft/world/BlockView;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;Lnet/minecraft/util/math/BlockPos;)Z",
            at = @At("HEAD"), cancellable = true, require = 0)
    private static void espmod$xrayOld(BlockState state, BlockView world, BlockPos pos, Direction side,
                                       BlockPos otherPos, CallbackInfoReturnable<Boolean> cir) {
        if (EspConfig.xrayActive()) {
            cir.setReturnValue(XrayBlocks.shouldDraw(state.getBlock()));
        }
    }
}
