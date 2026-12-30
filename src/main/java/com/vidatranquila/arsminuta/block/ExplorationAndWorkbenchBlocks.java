package com.vidatranquila.arsminuta.block;

import com.mojang.serialization.MapCodec;
import com.vidatranquila.arsminuta.content.DioramaSampleType;
import com.vidatranquila.arsminuta.content.FigurineFinish;
import com.vidatranquila.arsminuta.content.FigurineType;
import com.vidatranquila.arsminuta.content.MasterMaquettePreset;
import com.vidatranquila.arsminuta.item.CollectibleItems;
import com.vidatranquila.arsminuta.item.FigurineItem;
import com.vidatranquila.arsminuta.registry.AMDataComponents;
import com.vidatranquila.arsminuta.registry.AMItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

public final class ExplorationAndWorkbenchBlocks {

    /**
     * Wax-sealed Drift Bottle found bobbing in oceans or washed up on beaches.
     * Right-clicking or breaking retrieves the SealedDriftBottleItem.
     */
    public static class DriftBottleBlock extends Block implements SimpleWaterloggedBlock {
        public static final MapCodec<DriftBottleBlock> CODEC = simpleCodec(DriftBottleBlock::new);
        public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
        private static final VoxelShape SHAPE = Block.box(4.0D, 0.0D, 4.0D, 12.0D, 8.0D, 12.0D);

        public DriftBottleBlock(Properties properties) {
            super(properties);
            this.registerDefaultState(this.stateDefinition.any().setValue(WATERLOGGED, false));
        }

        @Override
        protected MapCodec<? extends Block> codec() {
            return CODEC;
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(WATERLOGGED);
        }

        @Override
        public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return SHAPE;
        }

        @Nullable
        @Override
        public BlockState getStateForPlacement(BlockPlaceContext ctx) {
            FluidState fluid = ctx.getLevel().getFluidState(ctx.getClickedPos());
            return this.defaultBlockState().setValue(WATERLOGGED, fluid.is(FluidTags.WATER));
        }

        @Override
        public FluidState getFluidState(BlockState state) {
            return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
        }

        @Override
        public BlockState updateShape(BlockState state, Direction dir, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
            if (state.getValue(WATERLOGGED)) {
                level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
            }
            return super.updateShape(state, dir, neighbor, level, pos, neighborPos);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (!level.isClientSide()) {
                BlockState replacement = state.getValue(WATERLOGGED)
                        ? Fluids.WATER.defaultFluidState().createLegacyBlock()
                        : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
                level.setBlock(pos, replacement, Block.UPDATE_ALL);
                com.vidatranquila.arsminuta.ArsMinuta.giveItem(player, new ItemStack(AMItems.SEALED_DRIFT_BOTTLE.get()));
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.7F, 1.2F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        @Override
        public void animateTick(BlockState state, Level level, BlockPos pos, net.minecraft.util.RandomSource random) {
            if (random.nextInt(6) == 0) {
                double px = pos.getX() + 0.30D + random.nextDouble() * 0.40D;
                double py = pos.getY() + (state.getValue(WATERLOGGED) ? 0.45D : 0.32D);
                double pz = pos.getZ() + 0.30D + random.nextDouble() * 0.40D;
                level.addParticle(net.minecraft.core.particles.ParticleTypes.END_ROD, px, py, pz, 0.0D, 0.008D, 0.0D);
            }
        }

        @Override
        public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
            if (!level.isClientSide() && !player.getAbilities().instabuild) {
                ItemEntity drop = new ItemEntity(level, pos.getX() + 0.5D, pos.getY() + 0.3D, pos.getZ() + 0.5D,
                        new ItemStack(AMItems.SEALED_DRIFT_BOTTLE.get()));
                drop.setDefaultPickUpDelay();
                level.addFreshEntity(drop);
            }
            return super.playerWillDestroy(level, pos, state, player);
        }
    }

    /**
     * Modeler's Workbench:
     * 1) Cast Raw Pewter Figurines from reusable Soapstone Pewter Molds + Iron/Copper Ingots;
     * 2) Assemble found Master Blueprint Scrolls + Environmental Sample + 2 Maquette Supplies -> Master Maquette Kit;
     * 3) Mill Planks + Clay/Stone into Maquette Supplies.
     */
    public static class ModelerWorkbenchBlock extends Block {
        public static final MapCodec<ModelerWorkbenchBlock> CODEC = simpleCodec(ModelerWorkbenchBlock::new);
        public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

        public ModelerWorkbenchBlock(Properties properties) {
            super(properties);
            this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
        }

        @Override
        protected MapCodec<? extends Block> codec() {
            return CODEC;
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Nullable
        @Override
        public BlockState getStateForPlacement(BlockPlaceContext ctx) {
            return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
        }

        @Override
        protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                                  Player player, InteractionHand hand, BlockHitResult hit) {
            // 1. Cast Figurine from Reusable Soapstone Pewter Mold
            if (stack.is(AMItems.PEWTER_MOLD.get())) {
                if (!level.isClientSide()) {
                    if (!player.getAbilities().instabuild && !consumeCastingMetal(player)) {
                        player.displayClientMessage(Component.translatable("arsminuta.msg.workbench_need_metal")
                                .withStyle(ChatFormatting.RED), true);
                        return ItemInteractionResult.FAIL;
                    }
                    FigurineType fig = CollectibleItems.PewterMoldItem.getFigurine(stack);
                    ItemStack casted = FigurineItem.createStack(fig, FigurineFinish.RAW_PEWTER);
                    com.vidatranquila.arsminuta.ArsMinuta.giveItem(player, casted);
                    level.playSound(null, pos, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.45F, 1.55F);
                    player.displayClientMessage(Component.translatable("arsminuta.msg.workbench_casted",
                            Component.translatable(fig.translationKey())).withStyle(ChatFormatting.AQUA), true);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide());
            }

            // 2. Assemble Exploration Master Blueprint Scroll -> Master Maquette Kit
            if (stack.is(AMItems.MASTER_BLUEPRINT_SCROLL.get())) {
                if (!level.isClientSide()) {
                    MasterMaquettePreset preset = CollectibleItems.MasterPresetItem.getPreset(stack);
                    DioramaSampleType reqSample = preset.requiredSample();
                    if (!player.getAbilities().instabuild && (!hasSample(player, reqSample) || countSupplies(player) < 2)) {
                        player.displayClientMessage(Component.translatable("arsminuta.msg.workbench_kit_req",
                                Component.translatable(reqSample.translationKey())).withStyle(ChatFormatting.RED), true);
                        return ItemInteractionResult.FAIL;
                    }
                    if (!player.getAbilities().instabuild) {
                        consumeSample(player, reqSample);
                        consumeSupplies(player, 2);
                        stack.shrink(1);
                    }
                    ItemStack kit = CollectibleItems.MasterPresetItem.createKit(preset);
                    com.vidatranquila.arsminuta.ArsMinuta.giveItem(player, kit);
                    level.playSound(null, pos, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.BLOCKS, 0.9F, 1.15F);
                    player.displayClientMessage(Component.translatable("arsminuta.msg.workbench_kit_done",
                            Component.translatable(preset.translationKey())).withStyle(ChatFormatting.GOLD), true);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide());
            }

            // 3. Mill Planks into Maquette Supplies
            if (stack.is(ItemTags.PLANKS)) {
                if (!level.isClientSide()) {
                    if (!player.getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                    com.vidatranquila.arsminuta.ArsMinuta.giveItem(player, new ItemStack(AMItems.MAQUETTE_SUPPLIES.get(), 2));
                    level.playSound(null, pos, SoundEvents.VILLAGER_WORK_FLETCHER, SoundSource.BLOCKS, 0.7F, 1.2F);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide());
            }

            if (!level.isClientSide() && hand == InteractionHand.MAIN_HAND) {
                player.displayClientMessage(Component.translatable("arsminuta.msg.workbench_help")
                        .withStyle(ChatFormatting.GRAY), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }

        private static boolean consumeCastingMetal(Player player) {
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                ItemStack s = player.getInventory().getItem(i);
                if (s.is(Items.IRON_INGOT) || s.is(Items.COPPER_INGOT)) {
                    s.shrink(1);
                    return true;
                }
            }
            return false;
        }

        private static boolean hasSample(Player player, DioramaSampleType type) {
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                ItemStack s = player.getInventory().getItem(i);
                if (s.is(AMItems.DIORAMA_SAMPLE.get())
                        && type.id().equals(s.getOrDefault(AMDataComponents.SAMPLE_ID.get(), ""))) {
                    return true;
                }
            }
            return false;
        }

        private static void consumeSample(Player player, DioramaSampleType type) {
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                ItemStack s = player.getInventory().getItem(i);
                if (s.is(AMItems.DIORAMA_SAMPLE.get())
                        && type.id().equals(s.getOrDefault(AMDataComponents.SAMPLE_ID.get(), ""))) {
                    s.shrink(1);
                    return;
                }
            }
        }

        private static int countSupplies(Player player) {
            int c = 0;
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                ItemStack s = player.getInventory().getItem(i);
                if (s.is(AMItems.MAQUETTE_SUPPLIES.get())) c += s.getCount();
            }
            return c;
        }

        private static void consumeSupplies(Player player, int n) {
            int rem = n;
            for (int i = 0; i < player.getInventory().getContainerSize() && rem > 0; i++) {
                ItemStack s = player.getInventory().getItem(i);
                if (s.is(AMItems.MAQUETTE_SUPPLIES.get())) {
                    int take = Math.min(rem, s.getCount());
                    s.shrink(take);
                    rem -= take;
                }
            }
        }
    }

    private ExplorationAndWorkbenchBlocks() {
    }
}
