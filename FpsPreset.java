package com.example.espmod.perf;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.ParticlesMode;

/** One-click vanilla video settings tuned for higher FPS. */
public final class FpsPreset {

    private FpsPreset() {}

    public static void apply(MinecraftClient client) {
        GameOptions o = client.options;

        o.getViewDistance().setValue(8);
        o.getSimulationDistance().setValue(6);
        o.getEntityDistanceScaling().setValue(0.75);
        o.getGraphicsMode().setValue(GraphicsMode.FAST);
        o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        o.getParticles().setValue(ParticlesMode.MINIMAL);
        o.getBiomeBlendRadius().setValue(1);
        o.getEntityShadows().setValue(false);
        o.getEnableVsync().setValue(false);
        o.getMaxFps().setValue(260); // 260 = "unlimited" in the vanilla slider

        o.write(); // persist to options.txt
    }
}
