package com.vidatranquila.arsminuta;

import com.mojang.serialization.MapCodec;
import com.vidatranquila.arsminuta.content.BottleShipType;
import com.vidatranquila.arsminuta.content.BottleShipType.QualityGrade;
import com.vidatranquila.arsminuta.content.DioramaSampleType;
import com.vidatranquila.arsminuta.content.FigurineFinish;
import com.vidatranquila.arsminuta.content.FigurineType;
import com.vidatranquila.arsminuta.content.MasterMaquettePreset;
import com.vidatranquila.arsminuta.item.CollectibleItems;
import com.vidatranquila.arsminuta.item.FigurineItem;
import com.vidatranquila.arsminuta.registry.AMBlockEntities;
import com.vidatranquila.arsminuta.registry.AMBlocks;
import com.vidatranquila.arsminuta.registry.AMDataComponents;
import com.vidatranquila.arsminuta.registry.AMItems;
import com.vidatranquila.arsminuta.world.ArsMinutaExploration.DriftBottleFeature;
import com.vidatranquila.arsminuta.world.ArsMinutaExploration.ExplorationLootModifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(ArsMinuta.MOD_ID)
public class ArsMinuta {

    public static final String MOD_ID = "arsminuta";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, MOD_ID);
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> DRIFT_BOTTLE_FEATURE =
            FEATURES.register("drift_bottle", DriftBottleFeature::new);

    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, MOD_ID);
    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<ExplorationLootModifier>> EXPLORATION_LOOT =
            LOOT_MODIFIERS.register("exploration_loot", () -> ExplorationLootModifier.CODEC);

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB = CREATIVE_TABS.register("arsminuta_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.arsminuta"))
                    .icon(() -> CollectibleItems.ShipBottleBlockItem.createCompletedStack(
                            BottleShipType.IMPERIAL_GALLEON, QualityGrade.IMPERIAL_ARCHIVE, "Acervo Real", 1L))
                    .displayItems((params, out) -> {
                        // Exhibition & Workbench Blocks
                        out.accept(AMItems.MAQUETTE_PLINTH.get());
                        out.accept(AMItems.GLASS_CLOCHE.get());
                        out.accept(AMItems.FIGURINE_DISPLAY_CASE.get());
                        out.accept(AMItems.MODELER_WORKBENCH.get());
                        out.accept(AMItems.SHIP_IN_BOTTLE.get());

                        // Grande Museu Curated Exhibits
                        out.accept(AMItems.STEAMPUNK_GENIUS.get());
                        out.accept(AMItems.ASTRAL_SENTINEL.get());
                        out.accept(AMItems.DRAFTING_PANTOGRAPH.get());
                        out.accept(AMItems.AETHER_COIL_RIFLE.get());
                        out.accept(AMItems.CHRONOMETRIC_GLOBE.get());
                        out.accept(AMItems.CURATOR_CONSERVATORY_MAQUETTE.get());
                        out.accept(AMItems.SHADOW_THEOREM_MAQUETTE.get());

                        // Tools & Supplies
                        out.accept(AMItems.CURATOR_COMPENDIUM.get());
                        out.accept(AMItems.MODELER_TWEEZERS.get());
                        out.accept(AMItems.MODELER_SPATULA.get());
                        out.accept(AMItems.BOTTLENECK_TWEEZERS.get());
                        out.accept(AMItems.MODELER_LOUPE.get());
                        out.accept(AMItems.SURVEYOR_THEODOLITE.get());
                        out.accept(AMItems.FIELD_SAMPLER.get());
                        out.accept(AMItems.MINIATURE_PAINT_KIT.get());
                        out.accept(AMItems.MAQUETTE_SUPPLIES.get());
                        out.accept(AMItems.SILK_RIGGING.get());
                        out.accept(AMItems.SEALING_WAX.get());
                        out.accept(AMItems.SEALED_DRIFT_BOTTLE.get());

                        // 6 Field Samples
                        for (DioramaSampleType s : DioramaSampleType.values()) {
                            out.accept(CollectibleItems.DioramaSampleItem.createStack(s));
                        }

                        // 12 Naval Hull Kits & 12 Completed Ships-in-Bottles
                        for (BottleShipType ship : BottleShipType.values()) {
                            out.accept(CollectibleItems.NavalHullKitItem.createStack(ship));
                        }
                        for (BottleShipType ship : BottleShipType.values()) {
                            out.accept(CollectibleItems.ShipBottleBlockItem.createCompletedStack(
                                    ship, QualityGrade.IMPERIAL_ARCHIVE, "Acervo Real", 1L));
                        }

                        // 8 Master Blueprints & Assembled Kits
                        for (MasterMaquettePreset p : MasterMaquettePreset.values()) {
                            out.accept(CollectibleItems.MasterPresetItem.createScroll(p));
                            out.accept(CollectibleItems.MasterPresetItem.createKit(p));
                        }

                        // All 36 Figurines (Hand-Painted) + Imperial Gold Showcase Relics
                        for (FigurineType f : FigurineType.values()) {
                            out.accept(FigurineItem.createStack(f, FigurineFinish.HAND_PAINTED));
                        }
                        for (FigurineType f : FigurineType.bySeries(FigurineType.Series.COURT)) {
                            out.accept(FigurineItem.createStack(f, FigurineFinish.IMPERIAL_GOLD));
                        }
                        for (FigurineType f : FigurineType.bySeries(FigurineType.Series.TOWNSFOLK)) {
                            out.accept(CollectibleItems.PewterMoldItem.createStack(f));
                        }
                    })
                    .build());

    public ArsMinuta(IEventBus modEventBus) {
        AMDataComponents.DATA_COMPONENTS.register(modEventBus);
        AMBlocks.BLOCKS.register(modEventBus);
        AMBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        AMItems.ITEMS.register(modEventBus);
        FEATURES.register(modEventBus);
        LOOT_MODIFIERS.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
        LOGGER.info("Ars Minuta initialized: 1:16 Maquettes, 36 Figurines, 12 Ships-in-Bottles, and Maritime Relics ready.");
    }

    public static void giveItem(net.minecraft.world.entity.player.Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }
}
