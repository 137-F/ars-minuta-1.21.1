package com.vidatranquila.arsminuta.registry;

import com.vidatranquila.arsminuta.ArsMinuta;
import com.vidatranquila.arsminuta.item.CollectibleItems;
import com.vidatranquila.arsminuta.item.FigurineItem;
import com.vidatranquila.arsminuta.item.MaquetteToolItems;
import com.vidatranquila.arsminuta.item.ModelerSpatulaItem;
import com.vidatranquila.arsminuta.item.SurveyorTheodoliteItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class AMItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.createItems(ArsMinuta.MOD_ID);

    // Block Items
    public static final DeferredHolder<Item, Item> MAQUETTE_PLINTH = ITEMS.register("maquette_plinth",
            () -> new MaquetteToolItems.MaquettePlinthBlockItem(AMBlocks.MAQUETTE_PLINTH.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> FIGURINE_DISPLAY_CASE = ITEMS.register("figurine_display_case",
            () -> new BlockItem(AMBlocks.FIGURINE_DISPLAY_CASE.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> SHIP_IN_BOTTLE = ITEMS.register("ship_in_bottle",
            () -> new CollectibleItems.ShipBottleBlockItem(AMBlocks.SHIP_IN_BOTTLE.get(), new Item.Properties().stacksTo(1)));

    public static final DeferredHolder<Item, Item> MODELER_WORKBENCH = ITEMS.register("modeler_workbench",
            () -> new BlockItem(AMBlocks.MODELER_WORKBENCH.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> DRIFT_BOTTLE_BLOCK_ITEM = ITEMS.register("drift_bottle",
            () -> new BlockItem(AMBlocks.DRIFT_BOTTLE.get(), new Item.Properties()));

    // Grande Museu Curated Exhibits
    public static final DeferredHolder<Item, Item> STEAMPUNK_GENIUS = ITEMS.register("steampunk_genius",
            () -> new BlockItem(AMBlocks.STEAMPUNK_GENIUS.get(), new Item.Properties().rarity(Rarity.RARE)));

    public static final DeferredHolder<Item, Item> ASTRAL_SENTINEL = ITEMS.register("astral_sentinel",
            () -> new BlockItem(AMBlocks.ASTRAL_SENTINEL.get(), new Item.Properties().rarity(Rarity.RARE)));

    public static final DeferredHolder<Item, Item> DRAFTING_PANTOGRAPH = ITEMS.register("drafting_pantograph",
            () -> new BlockItem(AMBlocks.DRAFTING_PANTOGRAPH.get(), new Item.Properties().rarity(Rarity.RARE)));

    public static final DeferredHolder<Item, Item> AETHER_COIL_RIFLE = ITEMS.register("aether_coil_rifle",
            () -> new BlockItem(AMBlocks.AETHER_COIL_RIFLE.get(), new Item.Properties().rarity(Rarity.RARE)));

    public static final DeferredHolder<Item, Item> CHRONOMETRIC_GLOBE = ITEMS.register("chronometric_globe",
            () -> new BlockItem(AMBlocks.CHRONOMETRIC_GLOBE.get(), new Item.Properties().rarity(Rarity.RARE)));

    public static final DeferredHolder<Item, Item> CURATOR_CONSERVATORY_MAQUETTE = ITEMS.register("curator_conservatory_maquette",
            () -> new BlockItem(AMBlocks.CURATOR_CONSERVATORY_MAQUETTE.get(), new Item.Properties().rarity(Rarity.EPIC)));

    public static final DeferredHolder<Item, Item> SHADOW_THEOREM_MAQUETTE = ITEMS.register("shadow_theorem_maquette",
            () -> new BlockItem(AMBlocks.SHADOW_THEOREM_MAQUETTE.get(), new Item.Properties().rarity(Rarity.EPIC)));

    // Precision Modeler's Tools
    public static final DeferredHolder<Item, Item> MODELER_TWEEZERS = ITEMS.register("modeler_tweezers",
            () -> new MaquetteToolItems.ModelerTweezersItem(new Item.Properties().stacksTo(1)));

    public static final DeferredHolder<Item, Item> MODELER_SPATULA = ITEMS.register("modeler_spatula",
            () -> new ModelerSpatulaItem(new Item.Properties().stacksTo(1)));

    public static final DeferredHolder<Item, Item> BOTTLENECK_TWEEZERS = ITEMS.register("bottleneck_tweezers",
            () -> new Item(new Item.Properties().stacksTo(1)));

    public static final DeferredHolder<Item, Item> MODELER_LOUPE = ITEMS.register("modeler_loupe",
            () -> new CollectibleItems.ModelerLoupeItem(new Item.Properties().stacksTo(1)));

    public static final DeferredHolder<Item, Item> SURVEYOR_THEODOLITE = ITEMS.register("surveyor_theodolite",
            () -> new SurveyorTheodoliteItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

    public static final DeferredHolder<Item, Item> FIELD_SAMPLER = ITEMS.register("field_sampler",
            () -> new CollectibleItems.FieldSamplerItem(new Item.Properties().stacksTo(1)));

    public static final DeferredHolder<Item, Item> MINIATURE_PAINT_KIT = ITEMS.register("miniature_paint_kit",
            () -> new Item(new Item.Properties().durability(32)));

    public static final DeferredHolder<Item, Item> CURATOR_COMPENDIUM = ITEMS.register("curator_compendium",
            () -> new CollectibleItems.CuratorCompendiumItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

    // Supplies & Exhibition Materials
    public static final DeferredHolder<Item, Item> GLASS_CLOCHE = ITEMS.register("glass_cloche",
            () -> new Item(new Item.Properties().stacksTo(16)));

    public static final DeferredHolder<Item, Item> MAQUETTE_SUPPLIES = ITEMS.register("maquette_supplies",
            () -> new Item(new Item.Properties()));

    public static final DeferredHolder<Item, Item> SILK_RIGGING = ITEMS.register("silk_rigging",
            () -> new Item(new Item.Properties()));

    public static final DeferredHolder<Item, Item> SEALING_WAX = ITEMS.register("sealing_wax",
            () -> new Item(new Item.Properties()));

    // Collectibles & Exploration Relics
    public static final DeferredHolder<Item, Item> ARCHITECTURAL_BLUEPRINT = ITEMS.register("architectural_blueprint",
            () -> new MaquetteToolItems.ArchitecturalBlueprintItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

    public static final DeferredHolder<Item, Item> FIGURINE = ITEMS.register("figurine",
            () -> new FigurineItem(new Item.Properties().stacksTo(16)));

    public static final DeferredHolder<Item, Item> PEWTER_MOLD = ITEMS.register("pewter_mold",
            () -> new CollectibleItems.PewterMoldItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

    public static final DeferredHolder<Item, Item> NAVAL_HULL_KIT = ITEMS.register("naval_hull_kit",
            () -> new CollectibleItems.NavalHullKitItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));

    public static final DeferredHolder<Item, Item> DIORAMA_SAMPLE = ITEMS.register("diorama_sample",
            () -> new CollectibleItems.DioramaSampleItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));

    public static final DeferredHolder<Item, Item> MASTER_BLUEPRINT_SCROLL = ITEMS.register("master_blueprint_scroll",
            () -> new CollectibleItems.MasterPresetItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), false));

    public static final DeferredHolder<Item, Item> MASTER_MAQUETTE_KIT = ITEMS.register("master_maquette_kit",
            () -> new CollectibleItems.MasterPresetItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC), true));

    public static final DeferredHolder<Item, Item> SEALED_DRIFT_BOTTLE = ITEMS.register("sealed_drift_bottle",
            () -> new CollectibleItems.SealedDriftBottleItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));

    private AMItems() {
    }
}
