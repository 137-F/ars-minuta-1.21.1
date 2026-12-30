package com.vidatranquila.arsminuta.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.vidatranquila.arsminuta.block.ExplorationAndWorkbenchBlocks.DriftBottleBlock;
import com.vidatranquila.arsminuta.content.BottleShipType;
import com.vidatranquila.arsminuta.content.FigurineFinish;
import com.vidatranquila.arsminuta.content.FigurineType;
import com.vidatranquila.arsminuta.content.MasterMaquettePreset;
import com.vidatranquila.arsminuta.item.CollectibleItems;
import com.vidatranquila.arsminuta.item.FigurineItem;
import com.vidatranquila.arsminuta.registry.AMBlocks;
import com.vidatranquila.arsminuta.registry.AMItems;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;

import com.vidatranquila.arsminuta.ArsMinuta;

public final class ArsMinutaExploration {

    /**
     * Lightweight single-block worldgen feature placing wax-sealed Drift Bottles
     * floating on ocean waves or washed ashore on sandy/stony beaches (zero heavy structures!).
     */
    public static class DriftBottleFeature extends Feature<NoneFeatureConfiguration> {
        public DriftBottleFeature() {
            super(NoneFeatureConfiguration.CODEC);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
            WorldGenLevel level = ctx.level();
            BlockPos origin = ctx.origin();
            int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, origin.getX(), origin.getZ());
            BlockPos surface = new BlockPos(origin.getX(), y - 1, origin.getZ());
            BlockState surfaceState = level.getBlockState(surface);

            // Case 1: Floating right in the top layer of ocean water
            if (level.getFluidState(surface).is(FluidTags.WATER) && level.getBlockState(surface.above()).isAir()) {
                level.setBlock(surface, AMBlocks.DRIFT_BOTTLE.get().defaultBlockState()
                        .setValue(DriftBottleBlock.WATERLOGGED, true), 2);
                return true;
            }

            // Case 2: Washed ashore on sand or gravel near sea level
            BlockPos above = surface.above();
            if ((surfaceState.is(Blocks.SAND) || surfaceState.is(Blocks.GRAVEL) || surfaceState.is(Blocks.STONE))
                    && surface.getY() >= 60 && surface.getY() <= 66 && level.getBlockState(above).isAir()) {
                level.setBlock(above, AMBlocks.DRIFT_BOTTLE.get().defaultBlockState()
                        .setValue(DriftBottleBlock.WATERLOGGED, false), 2);
                return true;
            }
            return false;
        }
    }

    /**
     * Global Loot Modifier distributing rare Naval Hulls, Master Maquette Blueprints, Soapstone Molds,
     * and Bronze/Imperial Gold Relic Figurines across existing vanilla & modded chests, fishing, and archaeology.
     */
    public static class ExplorationLootModifier extends LootModifier {
        public static final MapCodec<ExplorationLootModifier> CODEC = RecordCodecBuilder.mapCodec(inst ->
                codecStart(inst).apply(inst, ExplorationLootModifier::new));

        public ExplorationLootModifier(LootItemCondition[] conditionsIn) {
            super(conditionsIn);
        }

        @Override
        protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
            String table = context.getQueriedLootTableId().toString();
            RandomSource rng = context.getRandom();

            // 1. Fishing Treasure & Shipwrecks & Underwater Ruins
            if (table.contains("fishing/treasure") || table.contains("shipwreck") || table.contains("underwater_ruin")) {
                if (rng.nextFloat() < 0.45F) {
                    generatedLoot.add(new ItemStack(AMItems.SEALED_DRIFT_BOTTLE.get()));
                }
                if (table.contains("underwater_ruin") && rng.nextFloat() < 0.30F) {
                    generatedLoot.add(CollectibleItems.NavalHullKitItem.createStack(BottleShipType.BRASS_NAUTILUS));
                    generatedLoot.add(CollectibleItems.MasterPresetItem.createScroll(MasterMaquettePreset.SUNKEN_SANCTUARY));
                }
            }

            // 2. Archaeology & Desert / Jungle Temples
            if (table.contains("archaeology") || table.contains("desert_pyramid") || table.contains("jungle_temple")) {
                if (rng.nextFloat() < 0.35F) {
                    FigurineType[] ancient = {FigurineType.ARCHAEOLOGIST, FigurineType.CROWNED_KING,
                            FigurineType.IMPERIAL_QUEEN, FigurineType.CLASSICAL_SERAPH};
                    generatedLoot.add(FigurineItem.createStack(ancient[rng.nextInt(ancient.length)], FigurineFinish.PATINATED_BRONZE));
                }
                if (table.contains("desert_pyramid") && rng.nextFloat() < 0.40F) {
                    generatedLoot.add(CollectibleItems.MasterPresetItem.createScroll(MasterMaquettePreset.SUN_PYRAMID));
                    generatedLoot.add(CollectibleItems.NavalHullKitItem.createStack(BottleShipType.SCARLET_JUNK));
                }
            }

            // 3. Mineshafts, Strongholds & Villages
            if (table.contains("abandoned_mineshaft") || table.contains("stronghold") || table.contains("village/")) {
                if (rng.nextFloat() < 0.30F) {
                    var townsfolk = FigurineType.bySeries(FigurineType.Series.TOWNSFOLK);
                    generatedLoot.add(CollectibleItems.PewterMoldItem.createStack(townsfolk.get(rng.nextInt(townsfolk.size()))));
                }
                if (table.contains("abandoned_mineshaft") && rng.nextFloat() < 0.28F) {
                    generatedLoot.add(CollectibleItems.NavalHullKitItem.createStack(BottleShipType.PADDLE_STEAMER));
                }
                if (table.contains("stronghold_library") && rng.nextFloat() < 0.50F) {
                    generatedLoot.add(CollectibleItems.MasterPresetItem.createScroll(MasterMaquettePreset.GOTHIC_CATHEDRAL));
                }
            }

            // 4. Ancient Cities & Woodland Mansions -> Imperial Gold Relics!
            if (table.contains("ancient_city") || table.contains("woodland_mansion")) {
                if (rng.nextFloat() < 0.45F) {
                    var court = FigurineType.bySeries(FigurineType.Series.COURT);
                    generatedLoot.add(FigurineItem.createStack(court.get(rng.nextInt(court.size())), FigurineFinish.IMPERIAL_GOLD));
                }
                if (rng.nextFloat() < 0.35F) {
                    generatedLoot.add(CollectibleItems.MasterPresetItem.createScroll(
                            table.contains("ancient_city") ? MasterMaquettePreset.GOTHIC_CATHEDRAL : MasterMaquettePreset.ALPINE_HAMLET));
                }
            }

            // 5. Nether Bastions & Fortresses
            if (table.contains("bastion") || table.contains("nether_bridge")) {
                if (rng.nextFloat() < 0.35F) {
                    generatedLoot.add(CollectibleItems.MasterPresetItem.createScroll(MasterMaquettePreset.NETHER_BASTION_CUT));
                    FigurineType netherFig = rng.nextBoolean() ? FigurineType.INFERNAL_BLAZE : FigurineType.HOVERING_GHAST;
                    generatedLoot.add(FigurineItem.createStack(netherFig, FigurineFinish.PATINATED_BRONZE));
                }
            }

            // 6. End Cities -> Clockwork Airship, Astral Observatory & Golden Dragon Figurine!
            if (table.contains("end_city")) {
                if (rng.nextFloat() < 0.45F) {
                    generatedLoot.add(CollectibleItems.NavalHullKitItem.createStack(BottleShipType.CLOCKWORK_AIRSHIP));
                    generatedLoot.add(CollectibleItems.MasterPresetItem.createScroll(MasterMaquettePreset.ASTRAL_OBSERVATORY));
                }
                if (rng.nextFloat() < 0.35F) {
                    FigurineType endFig = rng.nextBoolean() ? FigurineType.SOARING_DRAGON : FigurineType.VOID_WATCHER;
                    generatedLoot.add(FigurineItem.createStack(endFig, FigurineFinish.IMPERIAL_GOLD));
                }
            }

            return generatedLoot;
        }

        @Override
        public MapCodec<? extends IGlobalLootModifier> codec() {
            return CODEC;
        }
    }

    @EventBusSubscriber(modid = ArsMinuta.MOD_ID)
    public static class TradeEvents {
        @SubscribeEvent
        public static void onWandererTrades(WandererTradesEvent event) {
            event.getRareTrades().add((trader, rng) -> new MerchantOffer(
                    new ItemCost(Items.EMERALD, 12),
                    new ItemStack(AMItems.SEALED_DRIFT_BOTTLE.get(), 1),
                    2, 10, 0.05F));
            event.getRareTrades().add((trader, rng) -> {
                FigurineType[] all = FigurineType.values();
                FigurineType pick = all[rng.nextInt(all.length)];
                return new MerchantOffer(
                        new ItemCost(Items.EMERALD, 16),
                        CollectibleItems.PewterMoldItem.createStack(pick),
                        1, 15, 0.05F);
            });
            event.getGenericTrades().add((trader, rng) -> new MerchantOffer(
                    new ItemCost(Items.EMERALD, 4),
                    new ItemStack(AMItems.SILK_RIGGING.get(), 2),
                    6, 5, 0.05F));
        }

        @SubscribeEvent
        public static void onVillagerTrades(VillagerTradesEvent event) {
            if (event.getType() == net.minecraft.world.entity.npc.VillagerProfession.CARTOGRAPHER) {
                event.getTrades().get(4).add((trader, rng) -> {
                    MasterMaquettePreset[] presets = {
                            MasterMaquettePreset.ALPINE_HAMLET,
                            MasterMaquettePreset.COASTAL_CITADEL,
                            MasterMaquettePreset.GOTHIC_CATHEDRAL
                    };
                    return new MerchantOffer(
                            new ItemCost(Items.EMERALD, 18),
                            CollectibleItems.MasterPresetItem.createScroll(presets[rng.nextInt(presets.length)]),
                            2, 15, 0.05F);
                });
            }
        }
    }

    private ArsMinutaExploration() {
    }
}
