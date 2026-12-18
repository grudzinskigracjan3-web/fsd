package com.example.espmod.aim;

import com.example.espmod.EspConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Smoothly rotates the local camera toward the player closest to the crosshair. */
public final class AimAssist {

    private AimAssist() {}

    public static void tick(MinecraftClient client) {
        if (!EspConfig.aimActive()) return;
        if (client.world == null || client.player == null || client.currentScreen != null) return;

        ClientPlayerEntity me = client.player;
        double range = EspConfig.AIM_RANGES[EspConfig.aimRangeIndex];
        Vec3d eye = me.getEyePos();

        PlayerEntity best = null;
        float bestAngle = EspConfig.AIM_FOV;
        float bestYaw = 0, bestPitch = 0;

        for (PlayerEntity target : client.world.getPlayers()) {
            if (target == me || !target.isAlive() || target.isSpectator()) continue;
            if (me.distanceTo(target) > range) continue;
            if (!me.canSee(target)) continue; // never aims through walls

            Vec3d point = new Vec3d(target.getX(), target.getBodyY(0.75), target.getZ());
            float[] rot = rotationTo(eye, point);

            float dYaw = MathHelper.wrapDegrees(rot[0] - me.getYaw());
            float dPitch = rot[1] - me.getPitch();
            float angle = (float) Math.sqrt(dYaw * dYaw + dPitch * dPitch);

            if (angle < bestAngle) {
                bestAngle = angle;
                best = target;
                bestYaw = rot[0];
                bestPitch = rot[1];
            }
        }

        if (best == null) return;

        float speed = EspConfig.AIM_SPEEDS[EspConfig.aimSpeedIndex];
        float dYaw = MathHelper.wrapDegrees(bestYaw - me.getYaw());
        float dPitch = bestPitch - me.getPitch();

        me.setYaw(me.getYaw() + dYaw * speed);
        me.setPitch(MathHelper.clamp(me.getPitch() + dPitch * speed, -90f, 90f));
    }

    /** Returns {yaw, pitch} in degrees looking from {@code from} to {@code to}. */
    private static float[] rotationTo(Vec3d from, Vec3d to) {
        double dx = to.x - from.x;
        double dy = to.y - from.y;
        double dz = to.z - from.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, horizontal));
        return new float[]{MathHelper.wrapDegrees(yaw), pitch};
    }
}
