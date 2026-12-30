package com.vidatranquila.arsminuta.block;

import com.mojang.serialization.MapCodec;
import com.vidatranquila.arsminuta.block.entity.ShipInBottleBlockEntity;
import com.vidatranquila.arsminuta.content.BottleShipType;
import com.vidatranquila.arsminuta.content.BottleShipType.QualityGrade;
import com.vidatranquila.arsminuta.content.DioramaSampleType;
import com.vidatranquila.arsminuta.registry.AMDataComponents;
import com.vidatranquila.arsminuta.registry.AMDataComponents.BottleShipData;
import com.vidatranquila.arsminuta.registry.AMItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

public class ShipInBottleBlock extends BaseEntityBlock {

    public static final MapCodec<ShipInBottleBlock> CODEC = simpleCodec(ShipInBottleBlock::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty EMISSIVE = BooleanProperty.create("emissive");

    private static final VoxelShape NS_SHAPE = Block.box(4.0D, 0.0D, 1.0D, 12.0D, 9.0D, 15.0D);
    private static final VoxelShape EW_SHAPE = Block.box(1.0D, 0.0D, 4.0D, 15.0D, 9.0D, 12.0D);

    public ShipInBottleBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(EMISSIVE, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, EMISSIVE);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? NS_SHAPE : EW_SHAPE;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        boolean emissive = false;
        BottleShipData data = ctx.getItemInHand().get(AMDataComponents.BOTTLE_SHIP.get());
        if (data != null && data.stage() >= 2) {
            emissive = BottleShipType.byId(data.shipId()).emissive();
        }
        return this.defaultBlockState()
                .setValue(FACING, ctx.getHorizontalDirection().getOpposite())
                .setValue(EMISSIVE, emissive);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ShipInBottleBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.getBlockEntity(pos) instanceof ShipInBottleBlockEntity be) {
            BottleShipData data = stack.get(AMDataComponents.BOTTLE_SHIP.get());
            if (data != null) {
                be.loadFromComponentData(data);
            }
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof ShipInBottleBlockEntity be)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        int stage = be.getStage();

        // Stage 0 -> 1: Pour Diorama Sea / Cloud Sample into the empty bottle
        if (stage == 0 && stack.is(AMItems.DIORAMA_SAMPLE.get())) {
            if (!level.isClientSide()) {
                String sampleId = stack.getOrDefault(AMDataComponents.SAMPLE_ID.get(), DioramaSampleType.ABYSSAL_FOAM.id());
                DioramaSampleType sample = DioramaSampleType.byId(sampleId);
                be.pourSeaBase(sample);
                if (!player.getAbilities().instabuild) stack.shrink(1);
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8F, 1.2F);
                player.displayClientMessage(Component.translatable("arsminuta.msg.bottle_stage1")
                        .withStyle(ChatFormatting.AQUA), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }

        // Stage 1 -> 2: Slide folded Naval Hull Kit through the narrow bottleneck
        if (stage == 1 && stack.is(AMItems.NAVAL_HULL_KIT.get())) {
            String shipId = stack.getOrDefault(AMDataComponents.SHIP_PART_ID.get(), BottleShipType.COASTAL_SLOOP.id());
            BottleShipType ship = BottleShipType.byId(shipId);
            if (!level.isClientSide()) {
                if (ship.sampleType() != be.getSampleType()) {
                    player.displayClientMessage(Component.translatable("arsminuta.msg.bottle_wrong_sea",
                            Component.translatable(ship.sampleType().translationKey())).withStyle(ChatFormatting.RED), true);
                    return ItemInteractionResult.FAIL;
                }
                be.insertFoldedHull(ship);
                if (ship.emissive()) {
                    level.setBlock(pos, state.setValue(EMISSIVE, true), Block.UPDATE_ALL);
                }
                if (!player.getAbilities().instabuild) stack.shrink(1);
                level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.7F, 1.6F);
                player.displayClientMessage(Component.translatable("arsminuta.msg.bottle_stage2",
                        Component.translatable(ship.translationKey())).withStyle(ChatFormatting.AQUA), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }

        // Stage 2 -> 3: Raise masts & rigging through bottleneck with Long Bottleneck Tweezers!
        if (stage == 2 && stack.is(AMItems.BOTTLENECK_TWEEZERS.get())) {
            if (!level.isClientSide()) {
                ItemStack off = player.getOffhandItem();
                boolean hasSilkRigging = off.is(AMItems.SILK_RIGGING.get());
                boolean hasString = off.is(Items.STRING);
                boolean hasLoupe = player.getItemBySlot(EquipmentSlot.HEAD).is(AMItems.MODELER_LOUPE.get());

                if (!player.getAbilities().instabuild && !hasSilkRigging && !hasString) {
                    player.displayClientMessage(Component.translatable("arsminuta.msg.bottle_need_rigging")
                            .withStyle(ChatFormatting.YELLOW), true);
                    return ItemInteractionResult.FAIL;
                }

                // Precision tension roll
                if (!hasSilkRigging && !hasLoupe && !player.getAbilities().instabuild && level.random.nextFloat() < 0.25F) {
                    off.shrink(1);
                    level.playSound(null, pos, SoundEvents.CROSSBOW_LOADING_END.value(), SoundSource.BLOCKS, 0.7F, 0.7F);
                    player.displayClientMessage(Component.translatable("arsminuta.msg.bottle_rigging_snapped")
                            .withStyle(ChatFormatting.RED), true);
                    return ItemInteractionResult.SUCCESS;
                }

                if (!player.getAbilities().instabuild) {
                    off.shrink(1);
                }

                QualityGrade grade;
                if (hasSilkRigging && hasLoupe) {
                    grade = QualityGrade.IMPERIAL_ARCHIVE;
                } else if (hasSilkRigging || hasLoupe) {
                    grade = QualityGrade.MASTERPIECE;
                } else {
                    grade = level.random.nextBoolean() ? QualityGrade.ARTISAN : QualityGrade.STUDY;
                }

                be.raiseRigging(grade);
                level.playSound(null, pos, SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.BLOCKS, 0.8F, 1.5F);
                player.displayClientMessage(Component.translatable("arsminuta.msg.bottle_stage3",
                        grade.stars()).withStyle(grade.color()), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }

        // Stage 3 -> 4: Cork & stamp with Red Sealing Wax!
        if (stage == 3 && stack.is(AMItems.SEALING_WAX.get())) {
            if (!level.isClientSide()) {
                be.sealBottle(player.getGameProfile().getName(), level.getDayTime() / 24000L);
                if (!player.getAbilities().instabuild) stack.shrink(1);
                level.playSound(null, pos, SoundEvents.HONEY_BLOCK_PLACE, SoundSource.BLOCKS, 0.8F, 1.3F);
                player.displayClientMessage(Component.translatable("arsminuta.msg.bottle_completed",
                        Component.translatable(be.getShipType().translationKey()), be.getGrade().stars())
                        .withStyle(ChatFormatting.GOLD), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }

        // Inspection of current stage or completed Museum Ship-in-a-Bottle
        if (!level.isClientSide() && hand == InteractionHand.MAIN_HAND) {
            if (stage == 4) {
                player.displayClientMessage(Component.translatable("arsminuta.msg.bottle_inspect",
                        Component.translatable(be.getShipType().translationKey()),
                        be.getGrade().stars(),
                        be.getBuilderName().isEmpty() ? "—" : be.getBuilderName(),
                        be.getBuiltDay()).withStyle(be.getGrade().color()), true);
            } else {
                player.displayClientMessage(Component.translatable("arsminuta.msg.bottle_hint." + stage)
                        .withStyle(ChatFormatting.GRAY), true);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof ShipInBottleBlockEntity be) {
            if (!player.getAbilities().instabuild || be.getStage() > 0) {
                ItemStack drop = new ItemStack(this.asItem());
                if (be.getStage() > 0) {
                    drop.set(AMDataComponents.BOTTLE_SHIP.get(), be.toComponentData());
                }
                ItemEntity entity = new ItemEntity(level, pos.getX() + 0.5D, pos.getY() + 0.3D, pos.getZ() + 0.5D, drop);
                entity.setDefaultPickUpDelay();
                level.addFreshEntity(entity);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
}
