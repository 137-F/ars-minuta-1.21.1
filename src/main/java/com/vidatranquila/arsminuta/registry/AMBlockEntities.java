package com.vidatranquila.arsminuta.registry;

import com.vidatranquila.arsminuta.ArsMinuta;
import com.vidatranquila.arsminuta.block.entity.FigurineDisplayCaseBlockEntity;
import com.vidatranquila.arsminuta.block.entity.MaquettePlinthBlockEntity;
import com.vidatranquila.arsminuta.block.entity.ShipInBottleBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class AMBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ArsMinuta.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MaquettePlinthBlockEntity>> MAQUETTE_PLINTH =
            BLOCK_ENTITIES.register("maquette_plinth", () -> BlockEntityType.Builder.of(
                    MaquettePlinthBlockEntity::new, AMBlocks.MAQUETTE_PLINTH.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FigurineDisplayCaseBlockEntity>> FIGURINE_DISPLAY_CASE =
            BLOCK_ENTITIES.register("figurine_display_case", () -> BlockEntityType.Builder.of(
                    FigurineDisplayCaseBlockEntity::new, AMBlocks.FIGURINE_DISPLAY_CASE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ShipInBottleBlockEntity>> SHIP_IN_BOTTLE =
            BLOCK_ENTITIES.register("ship_in_bottle", () -> BlockEntityType.Builder.of(
                    ShipInBottleBlockEntity::new, AMBlocks.SHIP_IN_BOTTLE.get()).build(null));

    private AMBlockEntities() {
    }
}
