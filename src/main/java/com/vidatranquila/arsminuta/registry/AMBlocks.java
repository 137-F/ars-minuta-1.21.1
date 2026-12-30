package com.vidatranquila.arsminuta.registry;

import com.vidatranquila.arsminuta.ArsMinuta;
import com.vidatranquila.arsminuta.block.ExplorationAndWorkbenchBlocks.DriftBottleBlock;
import com.vidatranquila.arsminuta.block.ExplorationAndWorkbenchBlocks.ModelerWorkbenchBlock;
import com.vidatranquila.arsminuta.block.FigurineDisplayCaseBlock;
import com.vidatranquila.arsminuta.block.MaquettePlinthBlock;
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

    private AMBlocks() {
    }
}
