package com.example.espmod.render;

import com.example.espmod.EspConfig;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Draws floating info labels above other players. The outline itself is handled
 * by the mixins (vanilla glow pass); this class only builds the label text.
 */
public final class PlayerInfoRenderer {

    private PlayerInfoRenderer() {}

    public static void onRenderWorld(WorldRenderContext context) {
        if (!EspConfig.labelsEnabled()) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return;

        for (PlayerEntity target : client.world.getPlayers()) {
            if (target == client.player) continue;

            double dist = target.distanceTo(client.player);
            if (dist > EspConfig.MAX_LABEL_DISTANCE) continue;

            List<TextBillboard.Line> lines = buildLines(target, dist);
            if (!lines.isEmpty()) {
                TextBillboard.render(context, target, lines, dist);
            }
        }
    }

    private static List<TextBillboard.Line> buildLines(PlayerEntity target, double dist) {
        List<TextBillboard.Line> lines = new ArrayList<>();

        // Line 1: name, health, distance
        float hp = target.getHealth() + target.getAbsorptionAmount();
        float frac = target.getHealth() / Math.max(1f, target.getMaxHealth());
        lines.add(new TextBillboard.Line(
                String.format("%s  %.1f hearts  %dm",
                        target.getName().getString(), hp / 2f, Math.round(dist)),
                EspConfig.colorForHealth(frac)));

        // Line 2: held item
        if (EspConfig.heldItemLabels) {
            ItemStack main = target.getMainHandStack();
            ItemStack off = target.getOffHandStack();
            StringBuilder sb = new StringBuilder();
            if (!main.isEmpty()) sb.append(describe(main));
            if (!off.isEmpty()) {
                if (sb.length() > 0) sb.append("  |  ");
                sb.append("Off: ").append(describe(off));
            }
            if (sb.length() > 0) lines.add(new TextBillboard.Line(sb.toString(), 0xFFFFFF));
        }

        // Line 3: armor
        if (EspConfig.armorLabels) {
            String armor = summarizeArmor(target);
            lines.add(new TextBillboard.Line(armor.isEmpty() ? "No armor" : armor,
                    armor.isEmpty() ? 0x9A9A9A : 0x66CCFF));
        }
        return lines;
    }

    private static String describe(ItemStack stack) {
        String name = stack.getItem().getName().getString();
        if (stack.isDamageable()) name += " " + durabilityPercent(stack) + "%";
        return stack.getCount() > 1 ? name + " x" + stack.getCount() : name;
    }

    /** Remaining durability, 0-100. */
    private static int durabilityPercent(ItemStack stack) {
        int max = stack.getMaxDamage();
        if (max <= 0) return 100;
        return Math.round(100f * (max - stack.getDamage()) / max);
    }

    private static String summarizeArmor(PlayerEntity target) {
        StringBuilder sb = new StringBuilder();
        for (EquipmentSlot slot : new EquipmentSlot[]{
                EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack piece = target.getEquippedStack(slot);
            if (piece.isEmpty()) continue;
            if (sb.length() > 0) sb.append("  ");
            sb.append(shortName(piece));
            if (piece.isDamageable()) sb.append(' ').append(durabilityPercent(piece)).append('%');
        }
        return sb.toString();
    }

    /** "Diamond Chestplate" -> "Diamond" */
    private static String shortName(ItemStack stack) {
        String full = stack.getItem().getName().getString();
        int space = full.indexOf(' ');
        return space > 0 ? full.substring(0, space) : full;
    }
}
