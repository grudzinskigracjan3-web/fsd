package com.example.espmod.world;

import com.example.espmod.EspConfig;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;

import java.util.Set;

/** Which blocks stay visible in x-ray mode, plus a helper to rebuild the chunk meshes. */
public final class XrayBlocks {

    private XrayBlocks() {}

    private static final Set<Block> VISIBLE = Set.of(
            Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE,
            Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE,
            Blocks.COPPER_ORE, Blocks.DEEPSLATE_COPPER_ORE,
            Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE,
            Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE,
            Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE,
            Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE,
            Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE,
            Blocks.NETHER_GOLD_ORE, Blocks.NETHER_QUARTZ_ORE,
            Blocks.ANCIENT_DEBRIS, Blocks.SPAWNER,
            Blocks.CHEST, Blocks.TRAPPED_CHEST, Blocks.ENDER_CHEST);

    public static boolean isVisible(Block block) {
        return VISIBLE.contains(block);
    }

    /** True if the block's faces should be drawn: always for listed blocks, never for the rest. */
    public static boolean shouldDraw(Block block) {
        return isVisible(block);
    }

    /** Set x-ray on/off and rebuild all chunk meshes so the change shows immediately. */
    public static void set(boolean on) {
        EspConfig.xray = on;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.worldRenderer != null && client.world != null) {
            client.worldRenderer.reload();
        }
    }
}
