package com.example.espmod.gui;

import com.example.espmod.EspConfig;
import com.example.espmod.perf.FpsPreset;
import com.example.espmod.world.XrayBlocks;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** Mod menu, opened with C. Two columns: players (left), world + performance (right). */
public class EspMenuScreen extends Screen {

    private static final int BUTTON_WIDTH = 170;
    private static final int BUTTON_HEIGHT = 20;
    private static final int SPACING = 24;
    private static final int COLUMN_GAP = 12;

    public EspMenuScreen() {
        super(Text.literal("Player Info Overlay"));
    }

    @Override
    protected void init() {
        int left = this.width / 2 - BUTTON_WIDTH - COLUMN_GAP / 2;
        int right = this.width / 2 + COLUMN_GAP / 2;
        int top = Math.max(30, this.height / 2 - 100);

        // ---- Left column: players ----
        addToggle(left, top, "Mod enabled",
                () -> EspConfig.enabled, v -> EspConfig.enabled = v);
        addToggle(left, top + SPACING * 1 + 6, "Player outlines",
                () -> EspConfig.playerOutlines, v -> EspConfig.playerOutlines = v);
        addToggle(left, top + SPACING * 2 + 6, "Coloured hitboxes",
                () -> EspConfig.hitboxes, v -> EspConfig.hitboxes = v);
        addToggle(left, top + SPACING * 3 + 6, "Held item labels",
                () -> EspConfig.heldItemLabels, v -> EspConfig.heldItemLabels = v);
        addToggle(left, top + SPACING * 4 + 6, "Armor labels",
                () -> EspConfig.armorLabels, v -> EspConfig.armorLabels = v);
        addToggle(left, top + SPACING * 5 + 12, "Aim assist",
                () -> EspConfig.aimAssist, v -> EspConfig.aimAssist = v);

        addDrawableChild(ButtonWidget.builder(rangeText(), b -> {
                    EspConfig.aimRangeIndex = (EspConfig.aimRangeIndex + 1) % EspConfig.AIM_RANGES.length;
                    b.setMessage(rangeText());
                })
                .dimensions(left, top + SPACING * 6 + 12, BUTTON_WIDTH, BUTTON_HEIGHT).build());

        addDrawableChild(ButtonWidget.builder(speedText(), b -> {
                    EspConfig.aimSpeedIndex = (EspConfig.aimSpeedIndex + 1) % EspConfig.AIM_SPEEDS.length;
                    b.setMessage(speedText());
                })
                .dimensions(left, top + SPACING * 7 + 12, BUTTON_WIDTH, BUTTON_HEIGHT).build());

        // ---- Right column: world + performance ----
        addToggle(right, top, "X-ray",
                () -> EspConfig.xray, XrayBlocks::set);
        addToggle(right, top + SPACING * 1 + 6, "Fullbright",
                () -> EspConfig.fullbright, v -> EspConfig.fullbright = v);
        addToggle(right, top + SPACING * 2 + 6, "Always day",
                () -> EspConfig.alwaysDay, v -> EspConfig.alwaysDay = v);
        addToggle(right, top + SPACING * 3 + 6, "No rain / thunder",
                () -> EspConfig.noRain, v -> EspConfig.noRain = v);

        addToggle(right, top + SPACING * 5 + 12, "Cull distant entities",
                () -> EspConfig.entityCulling, v -> EspConfig.entityCulling = v);

        addDrawableChild(ButtonWidget.builder(cullText(), b -> {
                    EspConfig.cullDistanceIndex = (EspConfig.cullDistanceIndex + 1) % EspConfig.CULL_DISTANCES.length;
                    b.setMessage(cullText());
                })
                .dimensions(right, top + SPACING * 6 + 12, BUTTON_WIDTH, BUTTON_HEIGHT).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Apply FPS video settings"), b -> {
                    FpsPreset.apply(client);
                    b.setMessage(Text.literal("FPS settings applied"));
                })
                .dimensions(right, top + SPACING * 7 + 12, BUTTON_WIDTH, BUTTON_HEIGHT).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> close())
                .dimensions(this.width / 2 - BUTTON_WIDTH / 2, top + SPACING * 8 + 20,
                        BUTTON_WIDTH, BUTTON_HEIGHT).build());
    }

    private static Text rangeText() {
        return Text.literal("Aim range: " + (int) EspConfig.AIM_RANGES[EspConfig.aimRangeIndex] + " blocks");
    }

    private static Text cullText() {
        return Text.literal("Cull range: " + (int) EspConfig.CULL_DISTANCES[EspConfig.cullDistanceIndex] + " blocks");
    }

    private static Text speedText() {
        return Text.literal("Aim speed: " + EspConfig.AIM_SPEED_NAMES[EspConfig.aimSpeedIndex]);
    }

    private void addToggle(int x, int y, String label,
                           BooleanSupplier getter, Consumer<Boolean> setter) {
        ButtonWidget button = ButtonWidget.builder(stateText(label, getter.getAsBoolean()), b -> {
                    boolean next = !getter.getAsBoolean();
                    setter.accept(next);
                    b.setMessage(stateText(label, next));
                })
                .dimensions(x, y, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build();
        addDrawableChild(button);
    }

    private static Text stateText(String label, boolean on) {
        return Text.literal(label + ": " + (on ? "ON" : "OFF"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title,
                this.width / 2, Math.max(30, this.height / 2 - 100) - 18, 0xFFFFFF);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // Pressing C again closes the menu
        if (keyCode == GLFW.GLFW_KEY_C) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
