package com.example.espmod.render;

import com.example.espmod.EspConfig;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * Draws a coloured hitbox around other players. Colour follows the same
 * distance palette as the outlines (close = red ... far = green).
 * Also draws a thin eye-height box, like the vanilla F3+B hitboxes.
 */
public final class HitboxRenderer {

    private HitboxRenderer() {}

    public static void onRenderWorld(WorldRenderContext context) {
        if (!EspConfig.hitboxesActive()) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return;

        MatrixStack matrices = context.matrixStack();
        VertexConsumerProvider consumers = context.consumers();
        if (matrices == null || consumers == null) return;

        Vec3d cam = context.camera().getPos();
        float tickProgress = context.tickCounter().getTickProgress(false);
        VertexConsumer lines = consumers.getBuffer(RenderLayer.getLines());

        for (PlayerEntity target : client.world.getPlayers()) {
            if (target == client.player || !target.isAlive() || target.isSpectator()) continue;

            double dist = target.distanceTo(client.player);
            if (dist > EspConfig.MAX_LABEL_DISTANCE) continue;

            // Interpolate between ticks so the box doesn't jitter
            Vec3d lerped = target.getLerpedPos(tickProgress);
            Box box = target.getBoundingBox()
                    .offset(lerped.subtract(target.getPos()))
                    .offset(-cam.x, -cam.y, -cam.z);

            int rgb = EspConfig.colorForDistance(dist);
            float r = ((rgb >> 16) & 0xFF) / 255f;
            float g = ((rgb >> 8) & 0xFF) / 255f;
            float b = (rgb & 0xFF) / 255f;

            VertexRendering.drawBox(matrices, lines, box, r, g, b, 1f);

            // Eye-height strip
            double eye = target.getStandingEyeHeight();
            Box eyeBox = new Box(box.minX, box.minY + eye - 0.01, box.minZ,
                    box.maxX, box.minY + eye + 0.01, box.maxZ);
            VertexRendering.drawBox(matrices, lines, eyeBox, 1f, 1f, 1f, 1f);
        }

        if (consumers instanceof VertexConsumerProvider.Immediate immediate) {
            immediate.draw(RenderLayer.getLines());
        }
    }
}
