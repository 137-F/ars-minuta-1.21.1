package com.vidatranquila.arsminuta.block;

import com.mojang.serialization.MapCodec;
import com.vidatranquila.arsminuta.block.entity.MaquettePlinthBlockEntity;
import com.vidatranquila.arsminuta.content.FigurineFinish;
import com.vidatranquila.arsminuta.content.FigurineType;
import com.vidatranquila.arsminuta.content.MasterMaquettePreset;
import com.vidatranquila.arsminuta.item.FigurineItem;
import com.vidatranquila.arsminuta.maquette.MaquetteRaycaster;
import com.vidatranquila.arsminuta.maquette.MasterMaquetteBuilder;
import com.vidatranquila.arsminuta.registry.AMDataComponents;
import com.vidatranquila.arsminuta.registry.AMDataComponents.PlacedFigurine;
import com.vidatranquila.arsminuta.registry.AMItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.NameTagItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

public class MaquettePlinthBlock extends BaseEntityBlock {

    public static final MapCodec<MaquettePlinthBlock> CODEC = simpleCodec(MaquettePlinthBlock::new);

    public static final BooleanProperty NORTH = BooleanProperty.create("north");
    public static final BooleanProperty SOUTH = BooleanProperty.create("south");
    public static final BooleanProperty EAST = BooleanProperty.create("east");
    public static final BooleanProperty WEST = BooleanProperty.create("west");
    public static final BooleanProperty CLOCHE = BooleanProperty.create("cloche");

    private static final VoxelShape BASE_SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 2.0D, 16.0D);
    private static final VoxelShape CLOCHE_SHAPE = Shapes.or(BASE_SHAPE, Block.box(0.5D, 2.0D, 0.5D, 15.5D, 18.0D, 15.5D));
    private static final VoxelShape WORK_INTERACT_SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 18.0D, 16.0D);

    public MaquettePlinthBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(NORTH, false)
                .setValue(SOUTH, false)
                .setValue(EAST, false)
                .setValue(WEST, false)
                .setValue(CLOCHE, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, SOUTH, EAST, WEST, CLOCHE);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (state.getValue(CLOCHE)) {
            return CLOCHE_SHAPE;
        }
        if (level.getBlockEntity(pos) instanceof MaquettePlinthBlockEntity be && !be.isEmptyMaquette()) {
            return WORK_INTERACT_SHAPE;
        }
        return BASE_SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(CLOCHE) ? CLOCHE_SHAPE : BASE_SHAPE;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        boolean cloche = false;
        AMDataComponents.MaquetteSnapshot snap = ctx.getItemInHand().get(AMDataComponents.MAQUETTE_SNAPSHOT.get());
        if (snap != null) {
            cloche = snap.hasCloche();
        }
        return this.defaultBlockState()
                .setValue(NORTH, level.getBlockState(pos.north()).is(this))
                .setValue(SOUTH, level.getBlockState(pos.south()).is(this))
                .setValue(EAST, level.getBlockState(pos.east()).is(this))
                .setValue(WEST, level.getBlockState(pos.west()).is(this))
                .setValue(CLOCHE, cloche);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction dir, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (dir.getAxis().isHorizontal()) {
            BooleanProperty prop = switch (dir) {
                case NORTH -> NORTH;
                case SOUTH -> SOUTH;
                case EAST -> EAST;
                default -> WEST;
            };
            return state.setValue(prop, neighborState.is(this));
        }
        return super.updateShape(state, dir, neighborState, level, pos, neighborPos);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MaquettePlinthBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.getBlockEntity(pos) instanceof MaquettePlinthBlockEntity be) {
            AMDataComponents.MaquetteSnapshot snap = stack.get(AMDataComponents.MAQUETTE_SNAPSHOT.get());
            if (snap != null) {
                be.loadFromSnapshot(snap);
            } else if (placer instanceof Player player) {
                be.setMetadata("", player.getGameProfile().getName(), level.getDayTime() / 24000L);
            }
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof MaquettePlinthBlockEntity be)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();

        // 1. Museum Inspection when covered by a Glass Cloche
        if (be.hasCloche()) {
            if (stack.is(AMItems.MODELER_TWEEZERS.get()) && player.isShiftKeyDown()) {
                if (!level.isClientSide()) {
                    be.setHasCloche(false);
                    level.setBlock(pos, state.setValue(CLOCHE, false), Block.UPDATE_ALL);
                    if (!player.getAbilities().instabuild) {
                        com.vidatranquila.arsminuta.ArsMinuta.giveItem(player, new ItemStack(AMItems.GLASS_CLOCHE.get()));
                    }
                    level.playSound(null, pos, SoundEvents.GLASS_HIT, SoundSource.BLOCKS, 0.7F, 1.3F);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide());
            }
            if (!level.isClientSide() && hand == InteractionHand.MAIN_HAND) {
                showMuseumPlaque(player, be);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }

        // 2. Seal with Glass Cloche
        if (stack.is(AMItems.GLASS_CLOCHE.get())) {
            if (!level.isClientSide()) {
                be.setHasCloche(true);
                level.setBlock(pos, state.setValue(CLOCHE, true), Block.UPDATE_ALL);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.8F, 1.2F);
                showMuseumPlaque(player, be);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }

        // 3. Name the Maquette Plaque with a Name Tag
        if (stack.getItem() instanceof NameTagItem && stack.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME)) {
            if (!level.isClientSide()) {
                String customTitle = stack.getHoverName().getString();
                be.setMetadata(customTitle,
                        be.getAuthor().isEmpty() ? player.getGameProfile().getName() : be.getAuthor(),
                        level.getDayTime() / 24000L);
                player.displayClientMessage(Component.translatable("arsminuta.msg.plaque_engraved", customTitle)
                        .withStyle(ChatFormatting.GOLD), true);
                level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.4F, 1.6F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }

        // 4. Apply Master Maquette Kit (Exploration Blueprint Kit assembled!)
        if (stack.is(AMItems.MASTER_MAQUETTE_KIT.get())) {
            String presetId = stack.getOrDefault(AMDataComponents.PRESET_ID.get(), MasterMaquettePreset.STORM_LIGHTHOUSE.id());
            MasterMaquettePreset preset = MasterMaquettePreset.byId(presetId);
            if (!level.isClientSide()) {
                MasterMaquetteBuilder.buildPreset(be, preset, player.getGameProfile().getName(), level.getDayTime() / 24000L);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 0.9F, 1.1F);
                player.displayClientMessage(Component.translatable("arsminuta.msg.preset_built",
                        Component.translatable(preset.translationKey())).withStyle(ChatFormatting.GOLD), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }

        // 5. Apply Surveyed Architectural Blueprint (from Player's Real Build!)
        if (stack.is(AMItems.ARCHITECTURAL_BLUEPRINT.get())) {
            AMDataComponents.BlueprintData bp = stack.get(AMDataComponents.BLUEPRINT.get());
            if (bp != null) {
                if (!level.isClientSide()) {
                    if (!player.getAbilities().instabuild && !consumeMaquetteSupplies(player, 2)) {
                        player.displayClientMessage(Component.translatable("arsminuta.msg.need_supplies")
                                .withStyle(ChatFormatting.RED), true);
                        return ItemInteractionResult.FAIL;
                    }
                    be.applyBlueprint(bp);
                    level.playSound(null, pos, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.BLOCKS, 0.8F, 1.1F);
                    player.displayClientMessage(Component.translatable("arsminuta.msg.blueprint_applied", bp.title())
                            .withStyle(ChatFormatting.AQUA), true);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide());
            }
        }

        // 6. Place a Collectible 3D Figurine onto the exact targeted micro-block!
        if (stack.is(AMItems.FIGURINE.get())) {
            MaquetteRaycaster.SubVoxelHit subHit = MaquetteRaycaster.raycast(player, pos, be::isFilled);
            if (subHit != null) {
                int fx = Mth.clamp(subHit.placeX(), 0, 15);
                int fy = Mth.clamp(subHit.placeY(), 0, 15);
                int fz = Mth.clamp(subHit.placeZ(), 0, 15);
                if (!level.isClientSide()) {
                    FigurineType fType = FigurineItem.getType(stack);
                    FigurineFinish fFinish = FigurineItem.getFinish(stack);
                    int rot16 = Mth.floor((player.getYRot() + 180.0F) * 16.0F / 360.0F + 0.5F) & 15;
                    if (be.addFigurine(new PlacedFigurine(fType.id(), fFinish.id(), fx, fy, fz, rot16))) {
                        if (!player.getAbilities().instabuild) {
                            stack.shrink(1);
                        }
                        level.playSound(null, pos, SoundEvents.ARMOR_STAND_PLACE, SoundSource.BLOCKS, 0.7F, 1.6F);
                    }
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide());
            }
        }

        // 7. Precision Sub-Voxel Manipulation (Tweezers + any BlockItem, just like standard building in 1:16 miniature!)
        boolean hasTweezers = main.is(AMItems.MODELER_TWEEZERS.get()) || off.is(AMItems.MODELER_TWEEZERS.get())
                || main.is(AMItems.MODELER_LOUPE.get()) || off.is(AMItems.MODELER_LOUPE.get());

        if (hasTweezers) {
            if (hand == InteractionHand.OFF_HAND && (main.is(AMItems.MODELER_TWEEZERS.get()) || main.getItem() instanceof BlockItem)) {
                return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
            }
            MaquetteRaycaster.SubVoxelHit subHit = MaquetteRaycaster.raycast(player, pos, be::isFilled);
            if (subHit == null) {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }

            // Shift + Right-Click with Tweezers removes either a Figurine at that spot or the targeted micro-block!
            if (player.isShiftKeyDown()) {
                if (!level.isClientSide()) {
                    PlacedFigurine removedFig = be.removeNearestFigurine(subHit.hitX(), subHit.hitY(), subHit.hitZ());
                    if (removedFig != null) {
                        ItemStack figStack = FigurineItem.createStack(
                                FigurineType.byId(removedFig.typeId()),
                                FigurineFinish.byId(removedFig.finishId()));
                        if (!player.getAbilities().instabuild) {
                            com.vidatranquila.arsminuta.ArsMinuta.giveItem(player, figStack);
                        }
                        level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.7F, 1.4F);
                    } else if (subHit.hitExistingVoxel()) {
                        be.setMicroBlock(subHit.hitX(), subHit.hitY(), subHit.hitZ(), Blocks.AIR.defaultBlockState(), true);
                        level.playSound(null, pos, SoundEvents.STONE_HIT, SoundSource.BLOCKS, 0.45F, 1.7F);
                    }
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide());
            }

            // Place micro-block from whichever hand holds a BlockItem
            BlockItem blockItem = null;
            ItemStack blockStack = ItemStack.EMPTY;
            if (main.getItem() instanceof BlockItem bi && !(bi.getBlock() instanceof MaquettePlinthBlock)) {
                blockItem = bi;
                blockStack = main;
            } else if (off.getItem() instanceof BlockItem bi && !(bi.getBlock() instanceof MaquettePlinthBlock)) {
                blockItem = bi;
                blockStack = off;
            }

            if (blockItem != null) {
                if (!level.isClientSide()) {
                    if (placeMicroVoxelAcrossConnectedPlinths(level, pos, be, subHit.placeX(), subHit.placeY(), subHit.placeZ(),
                            blockItem.getBlock().defaultBlockState())) {
                        // 1 real block provides 64 micro-blocks (1:16 economy): 1/64 chance to consume 1 block in survival
                        if (!player.getAbilities().instabuild && level.random.nextInt(64) == 0) {
                            blockStack.shrink(1);
                        }
                        level.playSound(null, pos, blockItem.getBlock().defaultBlockState().getSoundType().getPlaceSound(),
                                SoundSource.BLOCKS, 0.45F, 1.65F);
                    }
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide());
            }
        }

        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    public static boolean placeMicroVoxelAcrossConnectedPlinths(Level level, BlockPos originPos, MaquettePlinthBlockEntity originBe,
                                                                int px, int py, int pz, BlockState microState) {
        if (py < 0 || py >= MaquettePlinthBlockEntity.GRID) {
            return false;
        }
        int dx = Math.floorDiv(px, MaquettePlinthBlockEntity.GRID);
        int dz = Math.floorDiv(pz, MaquettePlinthBlockEntity.GRID);
        int localX = Math.floorMod(px, MaquettePlinthBlockEntity.GRID);
        int localZ = Math.floorMod(pz, MaquettePlinthBlockEntity.GRID);

        if (dx == 0 && dz == 0) {
            return originBe.setMicroBlock(localX, py, localZ, microState, true);
        }
        BlockPos neighborPos = originPos.offset(dx, 0, dz);
        if (level.getBlockEntity(neighborPos) instanceof MaquettePlinthBlockEntity neighborBe && !neighborBe.hasCloche()) {
            return neighborBe.setMicroBlock(localX, py, localZ, microState, true);
        }
        return false;
    }

    private static boolean consumeMaquetteSupplies(Player player, int needed) {
        int available = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.is(AMItems.MAQUETTE_SUPPLIES.get())) {
                available += s.getCount();
            }
        }
        if (available < needed) {
            return false;
        }
        int remaining = needed;
        for (int i = 0; i < player.getInventory().getContainerSize() && remaining > 0; i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.is(AMItems.MAQUETTE_SUPPLIES.get())) {
                int take = Math.min(remaining, s.getCount());
                s.shrink(take);
                remaining -= take;
            }
        }
        return true;
    }

    private static void showMuseumPlaque(Player player, MaquettePlinthBlockEntity be) {
        Component titleComp = be.getTitle().isEmpty()
                ? Component.translatable("arsminuta.plaque.untitled")
                : (be.getTitle().contains("_") && !be.getTitle().contains(" ")
                ? Component.translatable("arsminuta.preset." + be.getTitle())
                : Component.literal(be.getTitle()));
        String author = be.getAuthor().isEmpty() ? "—" : be.getAuthor();
        player.displayClientMessage(Component.translatable("arsminuta.plaque.display",
                titleComp, author, be.getFilledCount(), be.getFigurines().size()).withStyle(ChatFormatting.GOLD), true);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof MaquettePlinthBlockEntity be) {
            if (!player.getAbilities().instabuild || !be.isEmptyMaquette()) {
                ItemStack drop = new ItemStack(this.asItem());
                if (!be.isEmptyMaquette()) {
                    drop.set(AMDataComponents.MAQUETTE_SNAPSHOT.get(), be.toSnapshot());
                }
                ItemEntity entity = new ItemEntity(level, pos.getX() + 0.5D, pos.getY() + 0.3D, pos.getZ() + 0.5D, drop);
                entity.setDefaultPickUpDelay();
                level.addFreshEntity(entity);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
}
