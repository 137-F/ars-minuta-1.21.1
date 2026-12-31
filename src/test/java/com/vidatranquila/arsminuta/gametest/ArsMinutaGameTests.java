package com.vidatranquila.arsminuta.gametest;

import com.vidatranquila.arsminuta.ArsMinuta;
import com.vidatranquila.arsminuta.block.MaquettePlinthBlock;
import com.vidatranquila.arsminuta.block.entity.FigurineDisplayCaseBlockEntity;
import com.vidatranquila.arsminuta.block.entity.MaquettePlinthBlockEntity;
import com.vidatranquila.arsminuta.block.entity.ShipInBottleBlockEntity;
import com.vidatranquila.arsminuta.content.BottleShipType;
import com.vidatranquila.arsminuta.content.BottleShipType.QualityGrade;
import com.vidatranquila.arsminuta.content.DioramaSampleType;
import com.vidatranquila.arsminuta.content.FigurineFinish;
import com.vidatranquila.arsminuta.content.FigurineType;
import com.vidatranquila.arsminuta.content.MasterMaquettePreset;
import com.vidatranquila.arsminuta.item.CollectibleItems;
import com.vidatranquila.arsminuta.item.FigurineItem;
import com.vidatranquila.arsminuta.item.SurveyorTheodoliteItem;
import com.vidatranquila.arsminuta.maquette.MaquetteRaycaster;
import com.vidatranquila.arsminuta.maquette.MasterMaquetteBuilder;
import com.vidatranquila.arsminuta.registry.AMBlocks;
import com.vidatranquila.arsminuta.registry.AMDataComponents;
import com.vidatranquila.arsminuta.registry.AMDataComponents.PlacedFigurine;
import com.vidatranquila.arsminuta.registry.AMItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ArsMinuta.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ArsMinutaGameTests {

    @GameTest(template = "empty_test")
    public static void subVoxelManipulableMaquetteAndConnectedPlinths(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos pWest = helper.absolutePos(new BlockPos(2, 2, 2));
        BlockPos pEast = pWest.east();

        level.setBlockAndUpdate(pWest, AMBlocks.MAQUETTE_PLINTH.get().defaultBlockState());
        level.setBlockAndUpdate(pEast, AMBlocks.MAQUETTE_PLINTH.get().defaultBlockState().setValue(MaquettePlinthBlock.WEST, true));
        level.setBlockAndUpdate(pWest, level.getBlockState(pWest).updateShape(Direction.EAST, level.getBlockState(pEast), level, pWest, pEast));

        helper.assertTrue(level.getBlockState(pWest).getValue(MaquettePlinthBlock.EAST), "West plinth did not connect EAST");
        helper.assertTrue(level.getBlockState(pEast).getValue(MaquettePlinthBlock.WEST), "East plinth did not connect WEST");

        var beWest = (MaquettePlinthBlockEntity) level.getBlockEntity(pWest);
        var beEast = (MaquettePlinthBlockEntity) level.getBlockEntity(pEast);

        // Sub-voxel raycast onto empty velvet board -> hits (15, 0, 8)
        Vec3 start = new Vec3(pWest.getX() + 15.5D / 16.0D, pWest.getY() + 1.5D, pWest.getZ() + 8.5D / 16.0D);
        Vec3 end = new Vec3(pWest.getX() + 15.5D / 16.0D, pWest.getY(), pWest.getZ() + 8.5D / 16.0D);
        var boardHit = MaquetteRaycaster.raycastSegment(start, end, pWest, beWest::isFilled);
        helper.assertTrue(boardHit != null && !boardHit.hitExistingVoxel()
                && boardHit.placeX() == 15 && boardHit.placeY() == 0 && boardHit.placeZ() == 8,
                "DDA raycaster missed velvet board cell (15,0,8)");

        beWest.setMicroBlock(15, 0, 8, Blocks.STONE_BRICKS.defaultBlockState(), true);
        // Place across connected plinth seam (px = 16 -> localX = 0 on East plinth!)
        boolean seamPlaced = MaquettePlinthBlock.placeMicroVoxelAcrossConnectedPlinths(
                level, pWest, beWest, 16, 0, 8, Blocks.GOLD_BLOCK.defaultBlockState());
        helper.assertTrue(seamPlaced && beEast.getMicroBlock(0, 0, 8).is(Blocks.GOLD_BLOCK),
                "Cross-plinth 1:16 placement failed across connected plinths");

        // Place figurine + cloche and test DataComponent snapshot round-trip
        beWest.addFigurine(new PlacedFigurine(FigurineType.NAVAL_CAPTAIN.id(), FigurineFinish.IMPERIAL_GOLD.id(), 15, 1, 8, 4));
        beWest.setHasCloche(true);
        beWest.setMetadata("Forte Imperial", "Sillens7", 42L);

        AMDataComponents.MaquetteSnapshot snap1 = beWest.toSnapshot();
        AMDataComponents.MaquetteSnapshot snap2 = beWest.toSnapshot();
        helper.assertTrue(snap1.equals(snap2) && snap1.hashCode() == snap2.hashCode(), "MaquetteSnapshot value equality failed");

        BlockPos pCopy = helper.absolutePos(new BlockPos(2, 2, 4));
        level.setBlockAndUpdate(pCopy, AMBlocks.MAQUETTE_PLINTH.get().defaultBlockState());
        var beCopy = (MaquettePlinthBlockEntity) level.getBlockEntity(pCopy);
        beCopy.loadFromSnapshot(snap1);
        helper.assertTrue(beCopy.hasCloche() && beCopy.getMicroBlock(15, 0, 8).is(Blocks.STONE_BRICKS)
                && beCopy.getFigurines().size() == 1 && "Forte Imperial".equals(beCopy.getTitle()),
                "MaquetteSnapshot failed to restore micro-blocks, figurine, or cloche");
        helper.succeed();
    }

    @GameTest(template = "empty_test")
    public static void theodoliteSurveysRealBuildIntoMiniature(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos origin = helper.absolutePos(new BlockPos(1, 2, 1));
        level.setBlockAndUpdate(origin, Blocks.QUARTZ_BRICKS.defaultBlockState());
        level.setBlockAndUpdate(origin.above(), Blocks.SEA_LANTERN.defaultBlockState());
        level.setBlockAndUpdate(origin.east().north(0), Blocks.DARK_OAK_PLANKS.defaultBlockState());

        ItemStack bpStack = SurveyorTheodoliteItem.captureQuadrant(
                level, origin.getX(), origin.getY(), origin.getZ(), 0, 0, 1, 1, "Sillens7", 10L);
        var bp = bpStack.get(AMDataComponents.BLUEPRINT.get());
        helper.assertTrue(bp != null, "Theodolite did not produce BlueprintData");

        BlockPos plinthPos = helper.absolutePos(new BlockPos(4, 2, 4));
        level.setBlockAndUpdate(plinthPos, AMBlocks.MAQUETTE_PLINTH.get().defaultBlockState());
        var plinthBe = (MaquettePlinthBlockEntity) level.getBlockEntity(plinthPos);
        plinthBe.applyBlueprint(bp);

        helper.assertTrue(plinthBe.getMicroBlock(0, 0, 0).is(Blocks.QUARTZ_BRICKS), "1:16 blueprint missed (0,0,0) Quartz Bricks");
        helper.assertTrue(plinthBe.getMicroBlock(0, 1, 0).is(Blocks.SEA_LANTERN), "1:16 blueprint missed (0,1,0) Sea Lantern");
        helper.assertTrue(plinthBe.getMicroBlock(1, 0, 0).is(Blocks.DARK_OAK_PLANKS), "1:16 blueprint missed (1,0,0) Planks");
        helper.succeed();
    }

    @GameTest(template = "empty_test")
    public static void shipInBottleFourStageAssemblyAndImperialGrade(GameTestHelper helper) {
        var level = helper.getLevel();
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos pos = helper.absolutePos(new BlockPos(2, 2, 2));
        level.setBlockAndUpdate(pos, AMBlocks.SHIP_IN_BOTTLE.get().defaultBlockState());
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);

        // Stage 0 -> 1: Pour Abyssal Foam sample
        ItemStack sample = CollectibleItems.DioramaSampleItem.createStack(DioramaSampleType.ABYSSAL_FOAM);
        player.setItemInHand(InteractionHand.MAIN_HAND, sample);
        level.getBlockState(pos).useItemOn(sample, level, player, InteractionHand.MAIN_HAND, hit);

        // Stage 1 -> 2: Slide Imperial Galleon folded hull
        ItemStack hull = CollectibleItems.NavalHullKitItem.createStack(BottleShipType.IMPERIAL_GALLEON);
        player.setItemInHand(InteractionHand.MAIN_HAND, hull);
        level.getBlockState(pos).useItemOn(hull, level, player, InteractionHand.MAIN_HAND, hit);

        // Stage 2 -> 3: Raise masts wearing Modeler's Loupe + Silk Rigging in offhand -> 4-star Imperial Archive!
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(AMItems.MODELER_LOUPE.get()));
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(AMItems.SILK_RIGGING.get(), 2));
        ItemStack tweezers = new ItemStack(AMItems.BOTTLENECK_TWEEZERS.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, tweezers);
        level.getBlockState(pos).useItemOn(tweezers, level, player, InteractionHand.MAIN_HAND, hit);

        // Stage 3 -> 4: Seal with Imperial Sealing Wax
        ItemStack wax = new ItemStack(AMItems.SEALING_WAX.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, wax);
        level.getBlockState(pos).useItemOn(wax, level, player, InteractionHand.MAIN_HAND, hit);

        var be = (ShipInBottleBlockEntity) level.getBlockEntity(pos);
        helper.assertTrue(be.getStage() == 4 && be.getShipType() == BottleShipType.IMPERIAL_GALLEON
                && be.getGrade() == QualityGrade.IMPERIAL_ARCHIVE,
                "Ship-in-a-Bottle failed 4-stage Imperial Archive assembly: stage=" + be.getStage() + ", grade=" + be.getGrade());
        helper.succeed();
    }

    @GameTest(template = "empty_test")
    public static void figurineCastingPaintingAndVelvetVitrine(GameTestHelper helper) {
        var level = helper.getLevel();
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos wbPos = helper.absolutePos(new BlockPos(2, 2, 2));
        level.setBlockAndUpdate(wbPos, AMBlocks.MODELER_WORKBENCH.get().defaultBlockState());
        var wbHit = new BlockHitResult(Vec3.atCenterOf(wbPos), Direction.UP, wbPos, false);

        // Cast Raw Pewter figurine from reusable Soapstone Mold + Iron Ingot
        ItemStack mold = CollectibleItems.PewterMoldItem.createStack(FigurineType.HOROLOGIST);
        player.setItemInHand(InteractionHand.MAIN_HAND, mold);
        player.getInventory().add(new ItemStack(Items.IRON_INGOT, 1));
        level.getBlockState(wbPos).useItemOn(mold, level, player, InteractionHand.MAIN_HAND, wbHit);
        helper.assertTrue(mold.getCount() == 1, "Reusable soapstone mold should not be consumed");

        ItemStack casted = ItemStack.EMPTY;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.is(AMItems.FIGURINE.get())) {
                casted = s;
                break;
            }
        }
        helper.assertTrue(!casted.isEmpty() && FigurineItem.getFinish(casted) == FigurineFinish.RAW_PEWTER,
                "Workbench failed to cast RAW_PEWTER Horologist figurine");

        // Hand-paint with Miniature Paint Kit in offhand
        player.setItemInHand(InteractionHand.MAIN_HAND, casted);
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(AMItems.MINIATURE_PAINT_KIT.get()));
        casted.use(level, player, InteractionHand.MAIN_HAND);
        ItemStack painted = player.getMainHandItem();
        helper.assertTrue(FigurineItem.getFinish(painted) == FigurineFinish.HAND_PAINTED,
                "Paint kit failed to hand-paint raw pewter figurine");

        // Mount into 12-niche Velvet Vitrine
        BlockPos vitPos = helper.absolutePos(new BlockPos(3, 2, 2));
        level.setBlockAndUpdate(vitPos, AMBlocks.FIGURINE_DISPLAY_CASE.get().defaultBlockState());
        var vitBe = (FigurineDisplayCaseBlockEntity) level.getBlockEntity(vitPos);
        var vitHit = new BlockHitResult(Vec3.atCenterOf(vitPos), Direction.UP, vitPos, false);
        level.getBlockState(vitPos).useItemOn(painted, level, player, InteractionHand.MAIN_HAND, vitHit);
        helper.assertTrue(vitBe.getFilledCount() == 1, "Velvet vitrine did not mount painted figurine");
        helper.succeed();
    }

    @GameTest(template = "empty_test")
    public static void driftBottlesExplorationLootAndMasterMaquettes(GameTestHelper helper) {
        var level = helper.getLevel();
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        // Uncork 24 Sealed Ocean Drift Bottles -> verify maritime loot flows cleanly
        ItemStack bottles = new ItemStack(AMItems.SEALED_DRIFT_BOTTLE.get(), 24);
        player.setItemInHand(InteractionHand.MAIN_HAND, bottles);
        for (int i = 0; i < 24; i++) {
            player.getMainHandItem().use(level, player, InteractionHand.MAIN_HAND);
        }
        int foundRelics = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (!s.isEmpty() && !s.is(AMItems.SEALED_DRIFT_BOTTLE.get())) {
                foundRelics += s.getCount();
            }
        }
        helper.assertTrue(foundRelics >= 24, "Drift bottles failed to award ocean relics: " + foundRelics);

        // Verify all 8 Master Maquette Presets construct rich 16x16x16 monuments
        BlockPos plinthPos = helper.absolutePos(new BlockPos(2, 2, 2));
        level.setBlockAndUpdate(plinthPos, AMBlocks.MAQUETTE_PLINTH.get().defaultBlockState());
        var plinthBe = (MaquettePlinthBlockEntity) level.getBlockEntity(plinthPos);
        for (MasterMaquettePreset preset : MasterMaquettePreset.values()) {
            MasterMaquetteBuilder.buildPreset(plinthBe, preset, "Curador", 1L);
            helper.assertTrue(plinthBe.getFilledCount() >= 80,
                    "Master Maquette preset " + preset.id() + " built too few micro-blocks: " + plinthBe.getFilledCount());
        }

        // Verify GlobalLootModifier injects relics into shipwreck_treasure loot rolls
        var shipwreckKey = ResourceKey.create(Registries.LOOT_TABLE,
                ResourceLocation.withDefaultNamespace("chests/shipwreck_treasure"));
        var table = level.getServer().reloadableRegistries().getLootTable(shipwreckKey);
        var params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(plinthPos))
                .create(LootContextParamSets.CHEST);
        int driftDrops = 0;
        for (int i = 0; i < 40; i++) {
            for (ItemStack drop : table.getRandomItems(params)) {
                if (drop.is(AMItems.SEALED_DRIFT_BOTTLE.get())) {
                    driftDrops += drop.getCount();
                }
            }
        }
        helper.assertTrue(driftDrops > 0, "GlobalLootModifier never injected Sealed Drift Bottles into shipwreck_treasure");
        helper.succeed();
    }

    @GameTest(template = "empty_test")
    public static void grandeMuseuExhibitsPlacementAndFacing(GameTestHelper helper) {
        var level = helper.getLevel();
        var exhibits = java.util.List.of(
                AMBlocks.STEAMPUNK_GENIUS.get(),
                AMBlocks.ASTRAL_SENTINEL.get(),
                AMBlocks.DRAFTING_PANTOGRAPH.get(),
                AMBlocks.AETHER_COIL_RIFLE.get(),
                AMBlocks.CHRONOMETRIC_GLOBE.get(),
                AMBlocks.CURATOR_CONSERVATORY_MAQUETTE.get(),
                AMBlocks.SHADOW_THEOREM_MAQUETTE.get()
        );
        Direction[] dirs = Direction.Plane.HORIZONTAL.stream().toArray(Direction[]::new);
        for (int i = 0; i < exhibits.size(); i++) {
            var block = exhibits.get(i);
            Direction expected = dirs[i % dirs.length];
            BlockPos pos = helper.absolutePos(new BlockPos(1 + (i % 4), 2, 1 + (i / 4)));
            var placed = block.defaultBlockState().setValue(com.vidatranquila.arsminuta.block.MuseumExhibitBlock.FACING, expected);
            level.setBlockAndUpdate(pos, placed);
            var actual = level.getBlockState(pos);
            helper.assertTrue(actual.is(block), "Failed to place exhibit block: " + block);
            helper.assertTrue(actual.getValue(com.vidatranquila.arsminuta.block.MuseumExhibitBlock.FACING) == expected,
                    "Exhibit facing mismatch for " + block);
            var rotated = actual.rotate(net.minecraft.world.level.block.Rotation.CLOCKWISE_90);
            helper.assertTrue(rotated.getValue(com.vidatranquila.arsminuta.block.MuseumExhibitBlock.FACING) == expected.getClockWise(),
                    "Exhibit rotation failed for " + block);
        }
        helper.succeed();
    }
}
