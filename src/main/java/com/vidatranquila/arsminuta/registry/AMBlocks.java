package com.vidatranquila.arsminuta.registry;

import com.vidatranquila.arsminuta.ArsMinuta;
import com.vidatranquila.arsminuta.block.ExplorationAndWorkbenchBlocks.DriftBottleBlock;
import com.vidatranquila.arsminuta.block.ExplorationAndWorkbenchBlocks.ModelerWorkbenchBlock;
import com.vidatranquila.arsminuta.block.FigurineDisplayCaseBlock;
import com.vidatranquila.arsminuta.block.MaquettePlinthBlock;
import com.vidatranquila.arsminuta.block.MuseumExhibitBlock;
import com.vidatranquila.arsminuta.block.ShipInBottleBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class AMBlocks {

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.createBlocks(ArsMinuta.MOD_ID);

    public static final DeferredHolder<Block, MaquettePlinthBlock> MAQUETTE_PLINTH = BLOCKS.register("maquette_plinth",
            () -> new MaquettePlinthBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(MaquettePlinthBlock.CLOCHE) ? 4 : 0)));

    public static final DeferredHolder<Block, FigurineDisplayCaseBlock> FIGURINE_DISPLAY_CASE = BLOCKS.register("figurine_display_case",
            () -> new FigurineDisplayCaseBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .lightLevel(state -> 3)));

    public static final DeferredHolder<Block, ShipInBottleBlock> SHIP_IN_BOTTLE = BLOCKS.register("ship_in_bottle",
            () -> new ShipInBottleBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.NONE)
                    .strength(0.8F, 2.0F)
                    .sound(SoundType.GLASS)
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(ShipInBottleBlock.EMISSIVE) ? 9 : 0)));

    public static final DeferredHolder<Block, ModelerWorkbenchBlock> MODELER_WORKBENCH = BLOCKS.register("modeler_workbench",
            () -> new ModelerWorkbenchBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(2.5F, 6.0F)
                    .sound(SoundType.WOOD)
                    .lightLevel(state -> 5)));

    public static final DeferredHolder<Block, DriftBottleBlock> DRIFT_BOTTLE = BLOCKS.register("drift_bottle",
            () -> new DriftBottleBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WATER)
                    .strength(0.3F, 1.0F)
                    .sound(SoundType.GLASS)
                    .noOcclusion()
                    .pushReaction(PushReaction.DESTROY)));

    // Grande Museu Curated Exhibits (Steampunk 5-in-1 + Conservatory + Shadow Theorem)
    public static final DeferredHolder<Block, MuseumExhibitBlock> STEAMPUNK_GENIUS = BLOCKS.register("steampunk_genius",
            () -> new MuseumExhibitBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .strength(2.2F, 6.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(state -> 6),
                    Block.box(1.2D, 0.0D, 1.15D, 14.8D, 24.0D, 14.5D),
                    "arsminuta.tooltip.exhibit.steampunk"));

    public static final DeferredHolder<Block, MuseumExhibitBlock> ASTRAL_SENTINEL = BLOCKS.register("astral_sentinel",
            () -> new MuseumExhibitBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(2.4F, 6.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(state -> 6),
                    Block.box(0.0D, 0.0D, 0.6D, 16.0D, 24.0D, 15.4D),
                    "arsminuta.tooltip.exhibit.steampunk"));

    public static final DeferredHolder<Block, MuseumExhibitBlock> DRAFTING_PANTOGRAPH = BLOCKS.register("drafting_pantograph",
            () -> new MuseumExhibitBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .lightLevel(state -> 4),
                    Block.box(0.0D, 0.0D, 0.0D, 16.0D, 20.75D, 14.85D),
                    "arsminuta.tooltip.exhibit.steampunk"));

    public static final DeferredHolder<Block, MuseumExhibitBlock> AETHER_COIL_RIFLE = BLOCKS.register("aether_coil_rifle",
            () -> new MuseumExhibitBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(2.2F, 6.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(state -> 7),
                    Block.box(0.0D, 0.0D, 0.0D, 16.0D, 14.18D, 14.65D),
                    "arsminuta.tooltip.exhibit.steampunk"));

    public static final DeferredHolder<Block, MuseumExhibitBlock> CHRONOMETRIC_GLOBE = BLOCKS.register("chronometric_globe",
            () -> new MuseumExhibitBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .strength(2.2F, 6.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(state -> 7),
                    Block.box(0.75D, 0.0D, 0.0D, 15.25D, 22.65D, 15.25D),
                    "arsminuta.tooltip.exhibit.steampunk"));

    public static final DeferredHolder<Block, MuseumExhibitBlock> CURATOR_CONSERVATORY_MAQUETTE = BLOCKS.register("curator_conservatory_maquette",
            () -> new MuseumExhibitBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .lightLevel(state -> 5),
                    Block.box(0.0D, 0.0D, 0.0D, 16.0D, 22.65D, 16.0D),
                    "arsminuta.tooltip.exhibit.conservatory"));

    public static final DeferredHolder<Block, MuseumExhibitBlock> SHADOW_THEOREM_MAQUETTE = BLOCKS.register("shadow_theorem_maquette",
            () -> new MuseumExhibitBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(2.4F, 6.0F)
                    .sound(SoundType.DEEPSLATE)
                    .noOcclusion()
                    .lightLevel(state -> 6),
                    Block.box(0.02D, 0.0D, 0.45D, 15.98D, 21.35D, 15.32D),
                    "arsminuta.tooltip.exhibit.shadow_theorem"));

    private AMBlocks() {
    }
}
