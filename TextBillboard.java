package com.example.espmod.render;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

import java.util.List;

/** Multi-line, camera-facing, see-through text block above an entity. */
final class TextBillboard {
    private TextBillboard() {}

    record Line(String text, int rgb) {}

    private static final int LINE_HEIGHT = 10;
    private static final int BACKGROUND = 0x66000000;

    static void render(WorldRenderContext context, PlayerEntity target,
                       List<Line> lines, double dist) {
        MatrixStack matrices = context.matrixStack();
        if (matrices == null) return;

        MinecraftClient client = MinecraftClient.getInstance();
        TextRenderer renderer = client.textRenderer;
        Vec3d camPos = context.camera().getPos();

        double x = target.getX() - camPos.x;
        double y = target.getY() + target.getHeight() + 0.45 - camPos.y;
        double z = target.getZ() - camPos.z;

        // Grow with distance so far labels stay readable
        float scale = 0.025f * (float) Math.max(1.0, dist / 10.0);

        matrices.push();
        matrices.translate(x, y, z);
        matrices.multiply(context.camera().getRotation());
        matrices.scale(-scale, -scale, scale);

        VertexConsumerProvider.Immediate vcp = client.getBufferBuilders().getEntityVertexConsumers();

        for (int i = 0; i < lines.size(); i++) {
            Line line = lines.get(i);
            float w = renderer.getWidth(line.text());
            float lineY = (i - lines.size()) * LINE_HEIGHT;
            renderer.draw(line.text(), -w / 2f, lineY, 0xFF000000 | line.rgb(), false,
                    matrices.peek().getPositionMatrix(), vcp,
                    TextRenderer.TextLayerType.SEE_THROUGH, BACKGROUND, 0xF000F0);
        }
        vcp.draw();

        matrices.pop();
    }
}
