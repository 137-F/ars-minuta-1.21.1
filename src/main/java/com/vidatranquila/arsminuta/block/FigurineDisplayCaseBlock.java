package com.vidatranquila.arsminuta.block;

import com.mojang.serialization.MapCodec;
import com.vidatranquila.arsminuta.block.entity.FigurineDisplayCaseBlockEntity;
import com.vidatranquila.arsminuta.content.FigurineFinish;
import com.vidatranquila.arsminuta.content.FigurineType;
import com.vidatranquila.arsminuta.item.FigurineItem;
import com.vidatranquila.arsminuta.registry.AMDataComponents.FigurineData;
import com.vidatranquila.arsminuta.registry.AMItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Set;

public class FigurineDisplayCaseBlock extends BaseEntityBlock {

    public static final MapCodec<FigurineDisplayCaseBlock> CODEC = simpleCodec(FigurineDisplayCaseBlock::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    private static final VoxelShape SHAPE = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 14.0D, 15.0D);

    public FigurineDisplayCaseBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FigurineDisplayCaseBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof FigurineDisplayCaseBlockEntity be)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        int aimedSlot = computeAimedSlot(state.getValue(FACING), pos, hit.getLocation());

        if (stack.is(AMItems.FIGURINE.get())) {
            if (!level.isClientSide()) {
                FigurineData data = new FigurineData(FigurineItem.getType(stack).id(), FigurineItem.getFinish(stack).id());
                if (be.setAtOrNext(aimedSlot, data)) {
                    if (!player.getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                    level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.8F, 1.25F);
                } else {
                    player.displayClientMessage(Component.translatable("arsminuta.msg.vitrine_full")
                            .withStyle(ChatFormatting.YELLOW), true);
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }

        if (player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                FigurineData removed = be.removeAtOrLast(aimedSlot);
                if (removed != null) {
                    ItemStack out = FigurineItem.createStack(FigurineType.byId(removed.typeId()), FigurineFinish.byId(removed.finishId()));
                    com.vidatranquila.arsminuta.ArsMinuta.giveItem(player, out);
                    level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.8F, 1.2F);
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }

        if (!level.isClientSide() && hand == InteractionHand.MAIN_HAND) {
            Set<String> uniqueTypes = new HashSet<>();
            FigurineType.Series matchedSeries = null;
            boolean pureSeries = true;
            for (int i = 0; i < FigurineDisplayCaseBlockEntity.SLOTS; i++) {
                FigurineData d = be.getSlot(i);
                if (d != null) {
                    uniqueTypes.add(d.typeId());
                    FigurineType.Series s = FigurineType.byId(d.typeId()).series();
                    if (matchedSeries == null) matchedSeries = s;
                    else if (matchedSeries != s) pureSeries = false;
                }
            }
            if (be.getFilledCount() == 0) {
                player.displayClientMessage(Component.translatable("arsminuta.msg.vitrine_empty")
                        .withStyle(ChatFormatting.GRAY), true);
            } else if (pureSeries && matchedSeries != null && uniqueTypes.size() >= 8) {
                player.displayClientMessage(Component.translatable("arsminuta.msg.vitrine_series_complete",
                        Component.translatable(matchedSeries.translationKey()), be.getFilledCount())
                        .withStyle(ChatFormatting.GOLD), true);
            } else {
                player.displayClientMessage(Component.translatable("arsminuta.msg.vitrine_status",
                        be.getFilledCount(), FigurineDisplayCaseBlockEntity.SLOTS).withStyle(ChatFormatting.AQUA), true);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    private static int computeAimedSlot(Direction facing, BlockPos pos, Vec3 hitVec) {
        double lx = hitVec.x - pos.getX();
        double lz = hitVec.z - pos.getZ();
        double u;
        double v;
        switch (facing) {
            case SOUTH -> { u = lx; v = 1.0D - lz; }
            case EAST -> { u = 1.0D - lz; v = 1.0D - lx; }
            case WEST -> { u = lz; v = lx; }
            default -> { u = 1.0D - lx; v = lz; }
        }
        int col = Mth.clamp((int) (u * 4.0D), 0, 3);
        int row = Mth.clamp((int) (v * 3.0D), 0, 2);
        return row * 4 + col;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof FigurineDisplayCaseBlockEntity be) {
                for (int i = 0; i < FigurineDisplayCaseBlockEntity.SLOTS; i++) {
                    FigurineData d = be.getSlot(i);
                    if (d != null) {
                        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(),
                                FigurineItem.createStack(FigurineType.byId(d.typeId()), FigurineFinish.byId(d.finishId())));
                    }
                }
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
