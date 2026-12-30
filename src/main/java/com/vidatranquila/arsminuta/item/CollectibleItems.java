package com.vidatranquila.arsminuta.item;

import com.vidatranquila.arsminuta.block.ShipInBottleBlock;
import com.vidatranquila.arsminuta.content.BottleShipType;
import com.vidatranquila.arsminuta.content.BottleShipType.QualityGrade;
import com.vidatranquila.arsminuta.content.DioramaSampleType;
import com.vidatranquila.arsminuta.content.FigurineFinish;
import com.vidatranquila.arsminuta.content.FigurineType;
import com.vidatranquila.arsminuta.content.MasterMaquettePreset;
import com.vidatranquila.arsminuta.registry.AMDataComponents;
import com.vidatranquila.arsminuta.registry.AMDataComponents.BottleShipData;
import com.vidatranquila.arsminuta.registry.AMItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public final class CollectibleItems {

    private static final BottleShipType[] SEA_HULL_POOL = {
            BottleShipType.DISCOVERY_CARAVEL,
            BottleShipType.MERCHANT_BRIGANTINE,
            BottleShipType.IMPERIAL_GALLEON,
            BottleShipType.FRIGATE_OF_THE_LINE,
            BottleShipType.NORDIC_LONGSKIP,
            BottleShipType.SCARLET_JUNK,
            BottleShipType.POLAR_ICEBREAKER,
            BottleShipType.BRASS_NAUTILUS
    };

    private static final FigurineType[] MARITIME_FIGURINES = {
            FigurineType.NAVAL_CAPTAIN,
            FigurineType.HELMSMAN,
            FigurineType.CROWS_NEST_LOOKOUT,
            FigurineType.DEEP_SEA_DIVER,
            FigurineType.CORSAIR,
            FigurineType.POLAR_EXPLORER,
            FigurineType.LIGHTHOUSE_KEEPER,
            FigurineType.ABYSSAL_KRAKEN,
            FigurineType.ABYSSAL_GUARDIAN
    };

    private static final MasterMaquettePreset[] MARITIME_PRESETS = {
            MasterMaquettePreset.STORM_LIGHTHOUSE,
            MasterMaquettePreset.COASTAL_CITADEL,
            MasterMaquettePreset.SUNKEN_SANCTUARY
    };

    /** Head-wearable Modeler's Brass Loupe granting precision bonus when rigging Ships-in-Bottles. */
    public static class ModelerLoupeItem extends Item implements Equipable {
        public ModelerLoupeItem(Properties properties) {
            super(properties);
        }

        @Override
        public EquipmentSlot getEquipmentSlot() {
            return EquipmentSlot.HEAD;
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            return this.swapWithEquipmentSlot(this, level, player, hand);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.translatable("arsminuta.tooltip.loupe").withStyle(ChatFormatting.GRAY));
        }
    }

    /** BlockItem for ShipInBottleBlock supporting both empty bottles and completed 4-star ships. */
    public static class ShipBottleBlockItem extends BlockItem {
        public ShipBottleBlockItem(Block block, Properties properties) {
            super(block, properties);
        }

        public static ItemStack createCompletedStack(BottleShipType ship, QualityGrade grade, String builder, long day) {
            ItemStack stack = new ItemStack(AMItems.SHIP_IN_BOTTLE.get());
            stack.set(AMDataComponents.BOTTLE_SHIP.get(), new BottleShipData(ship.id(), grade.id(), 4, builder, day));
            return stack;
        }

        @Override
        public Component getName(ItemStack stack) {
            BottleShipData data = stack.get(AMDataComponents.BOTTLE_SHIP.get());
            if (data != null && data.stage() >= 2) {
                BottleShipType ship = BottleShipType.byId(data.shipId());
                if (data.stage() == 4) {
                    QualityGrade grade = QualityGrade.byId(data.gradeId());
                    return Component.translatable("block.arsminuta.ship_in_bottle.complete",
                            Component.translatable(ship.translationKey()), grade.stars()).withStyle(grade.color());
                }
                return Component.translatable("block.arsminuta.ship_in_bottle.wip",
                        Component.translatable(ship.translationKey())).withStyle(ChatFormatting.AQUA);
            }
            return super.getName(stack);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            BottleShipData data = stack.get(AMDataComponents.BOTTLE_SHIP.get());
            if (data == null || data.stage() == 0) {
                tooltip.add(Component.translatable("arsminuta.tooltip.bottle_empty").withStyle(ChatFormatting.GRAY));
                return;
            }
            BottleShipType ship = BottleShipType.byId(data.shipId());
            if (data.stage() >= 2) {
                tooltip.add(Component.translatable(ship.translationKey()).withStyle(ChatFormatting.GOLD));
            }
            if (data.stage() == 4) {
                QualityGrade grade = QualityGrade.byId(data.gradeId());
                tooltip.add(Component.translatable("arsminuta.tooltip.bottle_grade",
                        Component.translatable(grade.translationKey()), grade.stars()).withStyle(grade.color()));
                if (!data.builderName().isEmpty()) {
                    tooltip.add(Component.translatable("arsminuta.tooltip.blueprint_meta",
                            data.builderName(), data.builtDay()).withStyle(ChatFormatting.GRAY));
                }
            } else {
                tooltip.add(Component.translatable("arsminuta.msg.bottle_hint." + data.stage())
                        .withStyle(ChatFormatting.DARK_AQUA));
            }
        }
    }

    /** Folded Naval Hull & Mast Kit slid through the bottleneck. 11 of 12 are exploration-exclusive! */
    public static class NavalHullKitItem extends Item {
        public NavalHullKitItem(Properties properties) {
            super(properties);
        }

        public static ItemStack createStack(BottleShipType ship) {
            ItemStack s = new ItemStack(AMItems.NAVAL_HULL_KIT.get());
            s.set(AMDataComponents.SHIP_PART_ID.get(), ship.id());
            return s;
        }

        public static BottleShipType getShip(ItemStack stack) {
            return BottleShipType.byId(stack.getOrDefault(AMDataComponents.SHIP_PART_ID.get(), BottleShipType.COASTAL_SLOOP.id()));
        }

        @Override
        public Component getName(ItemStack stack) {
            return Component.translatable("item.arsminuta.naval_hull_kit.named",
                    Component.translatable(getShip(stack).translationKey())).withStyle(ChatFormatting.AQUA);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            BottleShipType ship = getShip(stack);
            tooltip.add(Component.translatable("arsminuta.tooltip.hull_sea_needed",
                    Component.translatable(ship.sampleType().translationKey())).withStyle(ship.sampleType().chatColor()));
            if (ship.requiresSeaRelic()) {
                tooltip.add(Component.translatable("arsminuta.tooltip.sea_exclusive").withStyle(ChatFormatting.GOLD));
            }
        }
    }

    /** Reusable Soapstone Pewter Casting Mold for casting Raw Pewter figurines on the Modeler's Workbench. */
    public static class PewterMoldItem extends Item {
        public PewterMoldItem(Properties properties) {
            super(properties);
        }

        public static ItemStack createStack(FigurineType type) {
            ItemStack s = new ItemStack(AMItems.PEWTER_MOLD.get());
            s.set(AMDataComponents.MOLD_FIGURINE_ID.get(), type.id());
            return s;
        }

        public static FigurineType getFigurine(ItemStack stack) {
            return FigurineType.byId(stack.getOrDefault(AMDataComponents.MOLD_FIGURINE_ID.get(), FigurineType.MERCHANT.id()));
        }

        @Override
        public Component getName(ItemStack stack) {
            return Component.translatable("item.arsminuta.pewter_mold.named",
                    Component.translatable(getFigurine(stack).translationKey())).withStyle(ChatFormatting.GOLD);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.translatable("arsminuta.tooltip.mold_use").withStyle(ChatFormatting.GRAY));
        }
    }

    /** Environmental Diorama Sample collected in the field under specific geographic/climatic conditions. */
    public static class DioramaSampleItem extends Item {
        public DioramaSampleItem(Properties properties) {
            super(properties);
        }

        public static ItemStack createStack(DioramaSampleType type) {
            ItemStack s = new ItemStack(AMItems.DIORAMA_SAMPLE.get());
            s.set(AMDataComponents.SAMPLE_ID.get(), type.id());
            return s;
        }

        public static DioramaSampleType getSample(ItemStack stack) {
            return DioramaSampleType.byId(stack.getOrDefault(AMDataComponents.SAMPLE_ID.get(), DioramaSampleType.ABYSSAL_FOAM.id()));
        }

        @Override
        public Component getName(ItemStack stack) {
            DioramaSampleType t = getSample(stack);
            return Component.translatable(t.translationKey()).withStyle(t.chatColor());
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            DioramaSampleType t = getSample(stack);
            tooltip.add(Component.translatable(t.conditionKey()).withStyle(ChatFormatting.GRAY));
        }
    }

    /** Field Sampler Case: captures authentic environmental samples when real-world conditions are met! */
    public static class FieldSamplerItem extends Item {
        public FieldSamplerItem(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack held = player.getItemInHand(hand);
            DioramaSampleType detected = detectEnvironmentSample(level, player);
            if (detected == null) {
                if (!level.isClientSide()) {
                    player.displayClientMessage(Component.translatable("arsminuta.msg.sampler_no_match")
                            .withStyle(ChatFormatting.YELLOW), true);
                }
                return InteractionResultHolder.pass(held);
            }

            if (!level.isClientSide()) {
                if (!player.getAbilities().instabuild && !consumeGlassBottle(player)) {
                    player.displayClientMessage(Component.translatable("arsminuta.msg.sampler_need_bottle")
                            .withStyle(ChatFormatting.RED), true);
                    return InteractionResultHolder.fail(held);
                }
                ItemStack sample = DioramaSampleItem.createStack(detected);
                com.vidatranquila.arsminuta.ArsMinuta.giveItem(player, sample);
                level.playSound(null, player.blockPosition(), SoundEvents.BOTTLE_FILL_DRAGONBREATH, SoundSource.PLAYERS, 0.8F, 1.3F);
                player.displayClientMessage(Component.translatable("arsminuta.msg.sampler_collected",
                        Component.translatable(detected.translationKey())).withStyle(detected.chatColor()), true);
            }
            return InteractionResultHolder.sidedSuccess(held, level.isClientSide());
        }

        public static DioramaSampleType detectEnvironmentSample(Level level, Player player) {
            BlockPos pos = player.blockPosition();
            if (level.dimension() == Level.END) {
                return DioramaSampleType.ASTRAL_VOID_DUST;
            }
            if (level.dimension() == Level.NETHER) {
                return DioramaSampleType.INCANDESCENT_ASH;
            }
            if (player.isUnderWater() || (level.getFluidState(pos).is(FluidTags.WATER) && pos.getY() <= 55)) {
                return DioramaSampleType.ABYSSAL_FOAM;
            }
            Biome biome = level.getBiome(pos).value();
            if (biome.coldEnoughToSnow(pos) && (pos.getY() >= 115 || level.isRaining())) {
                return DioramaSampleType.PERENNIAL_FROST;
            }
            long timeOfDay = level.getDayTime() % 24000L;
            BlockState below = level.getBlockState(pos.below());
            if (!level.isRaining() && timeOfDay >= 3500L && timeOfDay <= 8500L
                    && (below.is(Blocks.SAND) || below.is(Blocks.RED_SAND) || below.is(Blocks.TERRACOTTA))) {
                return DioramaSampleType.SOLAR_VITRIFIED_SAND;
            }
            if (pos.getY() <= 20 && !level.canSeeSky(pos)) {
                for (BlockPos check : BlockPos.betweenClosed(pos.offset(-3, -2, -3), pos.offset(3, 2, 3))) {
                    BlockState st = level.getBlockState(check);
                    if (st.is(Blocks.MOSS_BLOCK) || st.is(Blocks.GLOW_LICHEN) || st.is(Blocks.SCULK)
                            || st.is(Blocks.AMETHYST_CLUSTER) || st.is(Blocks.BUDDING_AMETHYST)) {
                        return DioramaSampleType.BIOLUMINESCENT_MOSS;
                    }
                }
            }
            return null;
        }

        private static boolean consumeGlassBottle(Player player) {
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                ItemStack s = player.getInventory().getItem(i);
                if (s.is(Items.GLASS_BOTTLE)) {
                    s.shrink(1);
                    return true;
                }
            }
            return false;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.translatable("arsminuta.tooltip.sampler").withStyle(ChatFormatting.GRAY));
        }
    }

    /** Found Blueprint Scroll & Assembled Master Maquette Kit for the 8 Exploration Monuments. */
    public static class MasterPresetItem extends Item {
        private final boolean assembledKit;

        public MasterPresetItem(Properties properties, boolean assembledKit) {
            super(properties);
            this.assembledKit = assembledKit;
        }

        public static ItemStack createScroll(MasterMaquettePreset preset) {
            ItemStack s = new ItemStack(AMItems.MASTER_BLUEPRINT_SCROLL.get());
            s.set(AMDataComponents.PRESET_ID.get(), preset.id());
            return s;
        }

        public static ItemStack createKit(MasterMaquettePreset preset) {
            ItemStack s = new ItemStack(AMItems.MASTER_MAQUETTE_KIT.get());
            s.set(AMDataComponents.PRESET_ID.get(), preset.id());
            return s;
        }

        public static MasterMaquettePreset getPreset(ItemStack stack) {
            return MasterMaquettePreset.byId(stack.getOrDefault(AMDataComponents.PRESET_ID.get(), MasterMaquettePreset.STORM_LIGHTHOUSE.id()));
        }

        @Override
        public Component getName(ItemStack stack) {
            MasterMaquettePreset p = getPreset(stack);
            String key = assembledKit ? "item.arsminuta.master_maquette_kit.named" : "item.arsminuta.master_blueprint_scroll.named";
            return Component.translatable(key, Component.translatable(p.translationKey()))
                    .withStyle(assembledKit ? ChatFormatting.GOLD : ChatFormatting.AQUA);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            MasterMaquettePreset p = getPreset(stack);
            if (!assembledKit) {
                tooltip.add(Component.translatable("arsminuta.tooltip.scroll_req",
                        Component.translatable(p.requiredSample().translationKey())).withStyle(p.requiredSample().chatColor()));
                tooltip.add(Component.translatable("arsminuta.tooltip.scroll_workbench").withStyle(ChatFormatting.GRAY));
            } else {
                tooltip.add(Component.translatable("arsminuta.tooltip.kit_use").withStyle(ChatFormatting.DARK_AQUA));
            }
        }
    }

    /** Wax-sealed Sea Drift Bottle found floating on oceans or washed ashore on beaches! */
    public static class SealedDriftBottleItem extends Item {
        public SealedDriftBottleItem(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!level.isClientSide()) {
                RandomSource rng = level.random;
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }

                float roll = rng.nextFloat();
                ItemStack primary;
                if (roll < 0.04F) {
                    // 4% Jackpot: Intact bioluminescent Flying Dutchman Ship-in-a-Bottle!
                    primary = ShipBottleBlockItem.createCompletedStack(
                            BottleShipType.FLYING_DUTCHMAN, QualityGrade.IMPERIAL_ARCHIVE, "Relíquia Marítima", level.getDayTime() / 24000L);
                } else if (roll < 0.58F) {
                    // 54%: Exclusive Carved Naval Hull from the High Seas + Silk Rigging!
                    BottleShipType hull = SEA_HULL_POOL[rng.nextInt(SEA_HULL_POOL.length)];
                    primary = NavalHullKitItem.createStack(hull);
                    com.vidatranquila.arsminuta.ArsMinuta.giveItem(player, new ItemStack(AMItems.SILK_RIGGING.get(), 1 + rng.nextInt(2)));
                } else if (roll < 0.84F) {
                    // 26%: Rare Maritime Figurine (Hand-Painted or Patinated Bronze!)
                    FigurineType fig = MARITIME_FIGURINES[rng.nextInt(MARITIME_FIGURINES.length)];
                    FigurineFinish fin = rng.nextFloat() < 0.30F ? FigurineFinish.PATINATED_BRONZE : FigurineFinish.HAND_PAINTED;
                    primary = FigurineItem.createStack(fig, fin);
                } else {
                    // 16%: Water-stained Coastal/Abyssal Master Maquette Scroll + Soapstone Mold!
                    MasterMaquettePreset preset = MARITIME_PRESETS[rng.nextInt(MARITIME_PRESETS.length)];
                    primary = MasterPresetItem.createScroll(preset);
                    FigurineType moldType = MARITIME_FIGURINES[rng.nextInt(MARITIME_FIGURINES.length)];
                    com.vidatranquila.arsminuta.ArsMinuta.giveItem(player, PewterMoldItem.createStack(moldType));
                }

                com.vidatranquila.arsminuta.ArsMinuta.giveItem(player, primary);
                // Also return an empty Blown-Glass Ship Bottle 40% of the time!
                if (rng.nextFloat() < 0.40F) {
                    com.vidatranquila.arsminuta.ArsMinuta.giveItem(player, new ItemStack(AMItems.SHIP_IN_BOTTLE.get()));
                }

                level.playSound(null, player.blockPosition(), SoundEvents.BUNDLE_DROP_CONTENTS, SoundSource.PLAYERS, 0.9F, 1.1F);
                player.displayClientMessage(Component.translatable("arsminuta.msg.drift_opened", primary.getHoverName())
                        .withStyle(ChatFormatting.GOLD), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.translatable("arsminuta.tooltip.drift_bottle").withStyle(ChatFormatting.AQUA));
        }
    }

    /** Curator's Compendium: Field Guide & Museum Collection Ledger. */
    public static class CuratorCompendiumItem extends Item {
        public CuratorCompendiumItem(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!level.isClientSide()) {
                int tipIndex = (int) ((level.getGameTime() / 20L + player.tickCount) % 6);
                player.sendSystemMessage(Component.translatable("arsminuta.compendium.header").withStyle(ChatFormatting.GOLD));
                player.sendSystemMessage(Component.translatable("arsminuta.compendium.summary",
                        FigurineType.values().length, FigurineFinish.values().length,
                        BottleShipType.values().length, MasterMaquettePreset.values().length).withStyle(ChatFormatting.AQUA));
                player.sendSystemMessage(Component.translatable("arsminuta.compendium.tip." + tipIndex).withStyle(ChatFormatting.GRAY));
                level.playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.8F, 1.1F);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.translatable("arsminuta.tooltip.compendium").withStyle(ChatFormatting.GRAY));
        }
    }

    private CollectibleItems() {
    }
}
