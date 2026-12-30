package com.vidatranquila.arsminuta.maquette;

import com.vidatranquila.arsminuta.content.MasterMaquettePreset;
import com.vidatranquila.arsminuta.block.entity.MaquettePlinthBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Generates detailed, museum-grade 16x16x16 miniature architectural dioramas for the 8 Exploration Blueprints,
 * using real Minecraft blocks so the player can inspect, modify, and populate them with figurines.
 */
public final class MasterMaquetteBuilder {

    public static void buildPreset(MaquettePlinthBlockEntity plinth, MasterMaquettePreset preset, String builderName, long day) {
        plinth.clearAll();
        switch (preset) {
            case STORM_LIGHTHOUSE -> buildStormLighthouse(plinth);
            case COASTAL_CITADEL -> buildCoastalCitadel(plinth);
            case SUNKEN_SANCTUARY -> buildSunkenSanctuary(plinth);
            case SUN_PYRAMID -> buildSunPyramid(plinth);
            case ALPINE_HAMLET -> buildAlpineHamlet(plinth);
            case GOTHIC_CATHEDRAL -> buildGothicCathedral(plinth);
            case NETHER_BASTION_CUT -> buildNetherBastion(plinth);
            case ASTRAL_OBSERVATORY -> buildAstralObservatory(plinth);
        }
        plinth.setMetadata(preset.id(), builderName, day);
    }

    private static void buildStormLighthouse(MaquettePlinthBlockEntity p) {
        // Deep stormy resin sea + foam waves
        fill(p, 0, 0, 0, 15, 1, 15, Blocks.CYAN_STAINED_GLASS);
        fill(p, 0, 0, 0, 15, 0, 15, Blocks.PRISMARINE_BRICKS);
        // Craggy granite/stone headland
        fillCircle(p, 8, 8, 5, 1, 3, Blocks.TUFF);
        fillCircle(p, 8, 8, 4, 3, 4, Blocks.COBBLESTONE);
        // Whitecap waves crashing on rocks
        set(p, 3, 2, 7, Blocks.WHITE_STAINED_GLASS);
        set(p, 4, 2, 11, Blocks.WHITE_STAINED_GLASS);
        set(p, 12, 2, 5, Blocks.WHITE_STAINED_GLASS);
        // Striped red & white lighthouse tower
        for (int y = 4; y <= 12; y++) {
            Block stripe = ((y / 2) % 2 == 0) ? Blocks.RED_CONCRETE : Blocks.QUARTZ_BLOCK;
            int r = y < 9 ? 2 : 1;
            fillCircle(p, 8, 8, r, y, y, stripe);
        }
        // Brass/dark oak gallery deck + glowing beacon lantern room
        fill(p, 6, 12, 6, 10, 12, 10, Blocks.DARK_OAK_PLANKS);
        fill(p, 7, 13, 7, 9, 14, 9, Blocks.GLASS);
        set(p, 8, 13, 8, Blocks.SEA_LANTERN);
        set(p, 8, 14, 8, Blocks.GLOWSTONE);
        fill(p, 7, 15, 7, 9, 15, 9, Blocks.COPPER_BLOCK);
        // Keeper's cottage beside tower
        fill(p, 4, 4, 6, 6, 5, 9, Blocks.STONE_BRICKS);
        fill(p, 4, 6, 6, 6, 6, 9, Blocks.DARK_OAK_PLANKS);
    }

    private static void buildCoastalCitadel(MaquettePlinthBlockEntity p) {
        // Harbor water on north half, stone cliff on south half
        fill(p, 0, 0, 0, 15, 1, 5, Blocks.LIGHT_BLUE_STAINED_GLASS);
        fill(p, 0, 0, 6, 15, 2, 15, Blocks.STONE);
        // Wooden harbor pier
        fill(p, 7, 2, 2, 9, 2, 5, Blocks.SPRUCE_PLANKS);
        // Fortress curtain walls
        hollowBox(p, 2, 3, 6, 13, 7, 14, Blocks.STONE_BRICKS);
        fill(p, 3, 3, 7, 12, 3, 13, Blocks.SMOOTH_STONE);
        // Four corner battlements
        tower(p, 2, 6, 3, 9, Blocks.POLISHED_ANDESITE);
        tower(p, 12, 6, 3, 9, Blocks.POLISHED_ANDESITE);
        tower(p, 2, 13, 3, 9, Blocks.POLISHED_ANDESITE);
        tower(p, 12, 13, 3, 9, Blocks.POLISHED_ANDESITE);
        // Central keep & royal banner
        fill(p, 6, 4, 9, 9, 11, 12, Blocks.STONE_BRICKS);
        set(p, 7, 12, 10, Blocks.SEA_LANTERN);
        set(p, 8, 13, 10, Blocks.GOLD_BLOCK);
        set(p, 8, 14, 10, Blocks.RED_WOOL);
    }

    private static void buildSunkenSanctuary(MaquettePlinthBlockEntity p) {
        fill(p, 0, 0, 0, 15, 0, 15, Blocks.SAND);
        fill(p, 2, 1, 2, 13, 1, 13, Blocks.PRISMARINE_BRICKS);
        fill(p, 4, 2, 4, 11, 2, 11, Blocks.DARK_PRISMARINE);
        // 4 Atlantis pillars & arches
        int[][] cols = {{4, 4}, {11, 4}, {4, 11}, {11, 11}};
        for (int[] c : cols) {
            fill(p, c[0], 3, c[1], c[0], 9, c[1], Blocks.PRISMARINE);
            set(p, c[0], 10, c[1], Blocks.SEA_LANTERN);
        }
        fill(p, 4, 10, 4, 11, 10, 4, Blocks.DARK_PRISMARINE);
        fill(p, 4, 10, 11, 11, 10, 11, Blocks.DARK_PRISMARINE);
        fill(p, 4, 10, 4, 4, 10, 11, Blocks.DARK_PRISMARINE);
        fill(p, 11, 10, 4, 11, 10, 11, Blocks.DARK_PRISMARINE);
        // Central glowing heart of the sea altar + coral accents
        fill(p, 7, 3, 7, 8, 4, 8, Blocks.GOLD_BLOCK);
        set(p, 7, 5, 7, Blocks.SEA_LANTERN);
        set(p, 8, 5, 8, Blocks.SEA_LANTERN);
        set(p, 2, 1, 7, Blocks.TUBE_CORAL_BLOCK);
        set(p, 13, 1, 9, Blocks.BRAIN_CORAL_BLOCK);
        set(p, 6, 1, 14, Blocks.HORN_CORAL_BLOCK);
    }

    private static void buildSunPyramid(MaquettePlinthBlockEntity p) {
        fill(p, 0, 0, 0, 15, 1, 15, Blocks.SAND);
        // Oasis corner
        fill(p, 1, 1, 1, 4, 1, 4, Blocks.BLUE_STAINED_GLASS);
        set(p, 1, 2, 4, Blocks.JUNGLE_LOG);
        set(p, 1, 3, 4, Blocks.JUNGLE_LOG);
        fill(p, 0, 4, 3, 2, 4, 5, Blocks.JUNGLE_LEAVES);
        // Stepped golden-capped sandstone pyramid
        for (int step = 0; step < 6; step++) {
            int min = 3 + step;
            int max = 14 - step;
            Block mat = step == 5 ? Blocks.GOLD_BLOCK : (step % 2 == 0 ? Blocks.SMOOTH_SANDSTONE : Blocks.CUT_SANDSTONE);
            fill(p, min, 2 + step, min, max, 2 + step, max, mat);
        }
        set(p, 8, 8, 8, Blocks.GLOWSTONE);
        // Twin obelisks
        fill(p, 2, 2, 12, 2, 7, 12, Blocks.CUT_SANDSTONE);
        set(p, 2, 8, 12, Blocks.GOLD_BLOCK);
        fill(p, 12, 2, 2, 12, 7, 2, Blocks.CUT_SANDSTONE);
        set(p, 12, 8, 2, Blocks.GOLD_BLOCK);
    }

    private static void buildAlpineHamlet(MaquettePlinthBlockEntity p) {
        fill(p, 0, 0, 0, 15, 1, 15, Blocks.STONE);
        fill(p, 0, 2, 0, 15, 2, 15, Blocks.SNOW_BLOCK);
        // Frozen mountain stream & arched cobble bridge
        fill(p, 0, 2, 6, 15, 2, 8, Blocks.PACKED_ICE);
        fill(p, 6, 3, 5, 8, 3, 9, Blocks.COBBLESTONE);
        // Timber-frame chalet
        fill(p, 4, 3, 10, 11, 5, 14, Blocks.SPRUCE_PLANKS);
        fill(p, 5, 4, 10, 10, 5, 10, Blocks.WHITE_TERRACOTTA);
        set(p, 7, 4, 10, Blocks.GLOWSTONE);
        // Pitched snowy roof + chimney
        fill(p, 3, 6, 9, 12, 6, 15, Blocks.DARK_OAK_PLANKS);
        fill(p, 4, 7, 10, 11, 7, 14, Blocks.SNOW_BLOCK);
        fill(p, 5, 8, 11, 10, 8, 13, Blocks.SNOW_BLOCK);
        fill(p, 10, 6, 13, 10, 10, 13, Blocks.BRICKS);
        // Snowy pine trees
        pineTree(p, 3, 3, 2);
        pineTree(p, 12, 3, 3);
    }

    private static void buildGothicCathedral(MaquettePlinthBlockEntity p) {
        fill(p, 0, 0, 0, 15, 0, 15, Blocks.POLISHED_DEEPSLATE);
        // Nave
        fill(p, 4, 1, 3, 11, 7, 13, Blocks.QUARTZ_BRICKS);
        fill(p, 5, 2, 4, 10, 6, 12, Blocks.AIR);
        // Stained glass windows & rose window
        for (int z = 5; z <= 11; z += 2) {
            set(p, 4, 4, z, Blocks.BLUE_STAINED_GLASS);
            set(p, 11, 4, z, Blocks.RED_STAINED_GLASS);
        }
        set(p, 7, 5, 3, Blocks.MAGENTA_STAINED_GLASS);
        set(p, 8, 5, 3, Blocks.GOLD_BLOCK);
        set(p, 7, 5, 10, Blocks.SEA_LANTERN);
        // Pitched copper roof
        fill(p, 4, 8, 3, 11, 8, 13, Blocks.WEATHERED_COPPER);
        fill(p, 5, 9, 3, 10, 9, 13, Blocks.WEATHERED_COPPER);
        fill(p, 7, 10, 3, 8, 10, 13, Blocks.OXIDIZED_COPPER);
        // Twin front gothic spires
        fill(p, 4, 1, 2, 5, 12, 3, Blocks.STONE_BRICKS);
        fill(p, 10, 1, 2, 11, 12, 3, Blocks.STONE_BRICKS);
        fill(p, 4, 13, 2, 4, 15, 2, Blocks.DEEPSLATE_BRICKS);
        fill(p, 11, 13, 2, 11, 15, 2, Blocks.DEEPSLATE_BRICKS);
    }

    private static void buildNetherBastion(MaquettePlinthBlockEntity p) {
        fill(p, 0, 0, 0, 15, 1, 15, Blocks.NETHERRACK);
        // Glowing lava chasm
        fill(p, 0, 1, 5, 15, 1, 9, Blocks.MAGMA_BLOCK);
        fill(p, 2, 1, 6, 13, 1, 8, Blocks.SHROOMLIGHT);
        // Blackstone bastion walls & gilded bridge
        fill(p, 2, 2, 10, 13, 10, 14, Blocks.POLISHED_BLACKSTONE_BRICKS);
        fill(p, 6, 4, 3, 9, 4, 10, Blocks.BLACKSTONE);
        set(p, 7, 7, 10, Blocks.GILDED_BLACKSTONE);
        set(p, 8, 7, 10, Blocks.GOLD_BLOCK);
        set(p, 4, 11, 12, Blocks.SHROOMLIGHT);
        set(p, 11, 11, 12, Blocks.SHROOMLIGHT);
        // Basalt columns
        fill(p, 2, 2, 2, 3, 8, 3, Blocks.BASALT);
        fill(p, 12, 2, 1, 13, 6, 2, Blocks.BASALT);
    }

    private static void buildAstralObservatory(MaquettePlinthBlockEntity p) {
        // Floating End-stone island suspended above the plinth
        fillCircle(p, 8, 8, 3, 1, 1, Blocks.END_STONE);
        fillCircle(p, 8, 8, 5, 2, 2, Blocks.END_STONE);
        fillCircle(p, 8, 8, 6, 3, 4, Blocks.END_STONE_BRICKS);
        // Cylindrical quartz observatory & purpur dome
        fillCircle(p, 8, 8, 4, 5, 8, Blocks.QUARTZ_BRICKS);
        fillCircle(p, 8, 8, 4, 9, 10, Blocks.PURPUR_BLOCK);
        fillCircle(p, 8, 8, 3, 11, 11, Blocks.PURPUR_BLOCK);
        fillCircle(p, 8, 8, 2, 12, 12, Blocks.GOLD_BLOCK);
        // Brass/Gold telescope barrel protruding toward the stars
        set(p, 8, 10, 4, Blocks.RAW_GOLD_BLOCK);
        set(p, 8, 11, 3, Blocks.GOLD_BLOCK);
        set(p, 8, 12, 2, Blocks.SEA_LANTERN);
    }

    private static void pineTree(MaquettePlinthBlockEntity p, int cx, int baseY, int cz) {
        fill(p, cx, baseY, cz, cx, baseY + 4, cz, Blocks.SPRUCE_LOG);
        fill(p, cx - 1, baseY + 2, cz - 1, cx + 1, baseY + 3, cz + 1, Blocks.SPRUCE_LEAVES);
        set(p, cx, baseY + 5, cz, Blocks.SPRUCE_LEAVES);
        set(p, cx, baseY + 6, cz, Blocks.SNOW_BLOCK);
    }

    private static void tower(MaquettePlinthBlockEntity p, int x, int z, int y0, int y1, Block b) {
        fill(p, x, y0, z, x + 1, y1, z + 1, b);
    }

    private static void hollowBox(MaquettePlinthBlockEntity p, int x0, int y0, int z0, int x1, int y1, int z1, Block b) {
        fill(p, x0, y0, z0, x1, y1, z1, b);
        fill(p, x0 + 1, y0, z0 + 1, x1 - 1, y1, z1 - 1, Blocks.AIR);
    }

    private static void fillCircle(MaquettePlinthBlockEntity p, int cx, int cz, int r, int y0, int y1, Block b) {
        int r2 = r * r;
        for (int y = y0; y <= y1; y++) {
            for (int z = Math.max(0, cz - r); z <= Math.min(15, cz + r); z++) {
                for (int x = Math.max(0, cx - r); x <= Math.min(15, cx + r); x++) {
                    int dx = x - cx;
                    int dz = z - cz;
                    if (dx * dx + dz * dz <= r2) {
                        set(p, x, y, z, b);
                    }
                }
            }
        }
    }

    private static void fill(MaquettePlinthBlockEntity p, int x0, int y0, int z0, int x1, int y1, int z1, Block b) {
        BlockState state = b.defaultBlockState();
        for (int y = Math.max(0, y0); y <= Math.min(15, y1); y++) {
            for (int z = Math.max(0, z0); z <= Math.min(15, z1); z++) {
                for (int x = Math.max(0, x0); x <= Math.min(15, x1); x++) {
                    p.setMicroBlock(x, y, z, state, false);
                }
            }
        }
        p.markVoxelsChanged();
    }

    private static void set(MaquettePlinthBlockEntity p, int x, int y, int z, Block b) {
        p.setMicroBlock(x, y, z, b.defaultBlockState(), false);
    }

    private MasterMaquetteBuilder() {
    }
}
