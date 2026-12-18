package com.example.espmod;

import com.example.espmod.aim.AimAssist;
import com.example.espmod.gui.EspMenuScreen;
import com.example.espmod.render.HitboxRenderer;
import com.example.espmod.render.PlayerInfoRenderer;
import com.example.espmod.world.XrayBlocks;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class EspModClient implements ClientModInitializer {

    private static KeyBinding openMenuKey;
    private static KeyBinding toggleOutlinesKey;
    private static KeyBinding toggleItemLabelsKey;
    private static KeyBinding toggleArmorLabelsKey;
    private static KeyBinding toggleHitboxesKey;
    private static KeyBinding toggleXrayKey;

    @Override
    public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.espmod.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                "category.espmod.general"));

        toggleOutlinesKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.espmod.toggle_outlines",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_F6,
                "category.espmod.general"));

        toggleItemLabelsKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.espmod.toggle_items",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_F7,
                "category.espmod.general"));

        toggleArmorLabelsKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.espmod.toggle_armor",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_F8,
                "category.espmod.general"));

        toggleHitboxesKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.espmod.toggle_hitboxes",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_F9,
                "category.espmod.general"));

        toggleXrayKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.espmod.toggle_xray",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_F10,
                "category.espmod.general"));

        // Poll keybinds once per client tick
        ClientTickEvents.END_CLIENT_TICK.register(AimAssist::tick);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new EspMenuScreen());
                }
            }
            while (toggleOutlinesKey.wasPressed()) {
                EspConfig.playerOutlines = !EspConfig.playerOutlines;
                notify(client, "Player outlines", EspConfig.playerOutlines);
            }
            while (toggleItemLabelsKey.wasPressed()) {
                EspConfig.heldItemLabels = !EspConfig.heldItemLabels;
                notify(client, "Held item labels", EspConfig.heldItemLabels);
            }
            while (toggleArmorLabelsKey.wasPressed()) {
                EspConfig.armorLabels = !EspConfig.armorLabels;
                notify(client, "Armor labels", EspConfig.armorLabels);
            }
            while (toggleXrayKey.wasPressed()) {
                XrayBlocks.set(!EspConfig.xray);
                notify(client, "X-ray", EspConfig.xray);
            }
            // Always-day: pin the client-side clock to noon (server time is untouched)
            if (EspConfig.alwaysDayActive() && client.world != null) {
                client.world.setTimeOfDay(6000L);
            }
            while (toggleHitboxesKey.wasPressed()) {
                EspConfig.hitboxes = !EspConfig.hitboxes;
                notify(client, "Hitboxes", EspConfig.hitboxes);
            }
        });

        // Draw world-space overlays (outlines + floating labels) after
        // the normal world render pass
        WorldRenderEvents.AFTER_TRANSLUCENT.register(PlayerInfoRenderer::onRenderWorld);
        WorldRenderEvents.AFTER_TRANSLUCENT.register(HitboxRenderer::onRenderWorld);
    }

    private void notify(MinecraftClient client, String label, boolean state) {
        if (client.player != null) {
            client.player.sendMessage(
                    Text.literal("[EspMod] " + label + ": " + (state ? "ON" : "OFF")), true);
        }
    }
}
