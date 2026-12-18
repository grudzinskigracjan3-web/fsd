package com.example.espmod;

import net.minecraft.util.math.MathHelper;

/**
 * In-memory toggle state, bound to keybinds in EspModClient.
 * Reads only data the vanilla client already receives from the server.
 */
public class EspConfig {
    public static boolean enabled = true;         // master switch for the whole mod
    public static boolean playerOutlines = false; // glow outline, visible through walls
    public static boolean heldItemLabels = false; // show what they're holding
    public static boolean armorLabels = false;    // show armor pieces worn

    // Aim assist (smoothly turns the camera toward the nearest visible player)
    public static boolean aimAssist = false;
    public static final double[] AIM_RANGES = {6, 12, 20, 30};
    public static int aimRangeIndex = 2;
    public static final String[] AIM_SPEED_NAMES = {"Slow", "Medium", "Fast"};
    public static final float[] AIM_SPEEDS = {0.15f, 0.30f, 0.60f};
    public static int aimSpeedIndex = 1;
    public static final float AIM_FOV = 70f; // max angle from crosshair to pick a target

    public static boolean aimActive() {
        return enabled && aimAssist;
    }

    // Coloured hitboxes (colour by distance, same palette as outlines)
    public static boolean hitboxes = false;

    // Performance: skip rendering entities further away than this
    public static boolean entityCulling = false;
    public static final double[] CULL_DISTANCES = {24, 32, 48, 64};
    public static int cullDistanceIndex = 1;

    // World: x-ray (only ores & co. are drawn) and cosmetic tweaks
    public static boolean xray = false;
    public static boolean fullbright = false;
    public static boolean alwaysDay = false;
    public static boolean noRain = false;

    public static boolean xrayActive()       { return enabled && xray; }
    public static boolean fullbrightActive() { return enabled && fullbright; }
    public static boolean alwaysDayActive()  { return enabled && alwaysDay; }
    public static boolean noRainActive()     { return enabled && noRain; }

    public static final double MAX_LABEL_DISTANCE = 64.0;

    public static boolean hitboxesActive() {
        return enabled && hitboxes;
    }

    public static boolean cullingActive() {
        return enabled && entityCulling;
    }

    public static boolean outlinesActive() {
        return enabled && playerOutlines;
    }

    public static boolean labelsEnabled() {
        return enabled && (heldItemLabels || armorLabels);
    }

    public static boolean anyEnabled() {
        return outlinesActive() || labelsEnabled();
    }

    /** Outline colour (0xRRGGBB) by distance: close = red, far = green. */
    public static int colorForDistance(double dist) {
        if (dist <= 8)  return 0xFF3030;
        if (dist <= 20) return 0xFF9A1F;
        if (dist <= 40) return 0xFFE030;
        return 0x40FF60;
    }

    /** Health bar colour: green (full) -> red (low). */
    public static int colorForHealth(float fraction) {
        float f = MathHelper.clamp(fraction, 0f, 1f);
        int r = (int) (255 * (1f - f));
        int g = (int) (255 * f);
        return (r << 16) | (g << 8) | 0x30;
    }
}
