package com.vidatranquila.arsminuta.item;

import com.vidatranquila.arsminuta.block.MaquettePlinthBlock;
import com.vidatranquila.arsminuta.block.entity.MaquettePlinthBlockEntity;
import com.vidatranquila.arsminuta.maquette.MaquetteRaycaster;
import com.vidatranquila.arsminuta.registry.AMDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Optional;

/**
 * Modeler's Spatula & Brass Straightedge: allows selecting two micro-corners (A -> B) inside a 16x16x16 plinth
 * to fill miniature floors, walls, or water basins using the block held in the offhand (or clear if Shift-used).
 */
public class ModelerSpatulaItem extends Item {

    public ModelerSpatulaItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        Player player = ctx.getPlayer();
        if (player == null || !(level.getBlockEntity(pos) instanceof MaquettePlinthBlockEntity be) || be.hasCloche()) {
            return InteractionResult.PASS;
        }

        MaquetteRaycaster.SubVoxelHit hit = MaquetteRaycaster.raycast(player, pos, be::isFilled);
        if (hit == null) {
            return InteractionResult.PASS;
        }

        int tx = player.isShiftKeyDown() && hit.hitExistingVoxel() ? hit.hitX() : hit.placeX();
        int ty = player.isShiftKeyDown() && hit.hitExistingVoxel() ? hit.hitY() : hit.placeY();
        int tz = player.isShiftKeyDown() && hit.hitExistingVoxel() ? hit.hitZ() : hit.placeZ();
        if (!be.inBounds(tx, ty, tz)) {
            return InteractionResult.PASS;
        }

        ItemStack stack = ctx.getItemInHand();
        AMDataComponents.SurveySelection sel = stack.get(AMDataComponents.SURVEY_SELECTION.get());
        String key = pos.asLong() + "";

        if (sel == null || !sel.dimension().equals(key)) {
            if (!level.isClientSide()) {
                stack.set(AMDataComponents.SURVEY_SELECTION.get(),
                        new AMDataComponents.SurveySelection(key, new BlockPos(tx, ty, tz), Optional.empty()));
                player.displayClientMessage(Component.translatable("arsminuta.msg.spatula_a", tx, ty, tz)
                        .withStyle(ChatFormatting.AQUA), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        if (!level.isClientSide()) {
            BlockPos a = sel.cornerA();
            stack.remove(AMDataComponents.SURVEY_SELECTION.get());

            BlockState fillState = Blocks.AIR.defaultBlockState();
            ItemStack off = player.getOffhandItem();
            if (!player.isShiftKeyDown()) {
                if (!(off.getItem() instanceof BlockItem bi) || bi.getBlock() instanceof MaquettePlinthBlock) {
                    player.displayClientMessage(Component.translatable("arsminuta.msg.spatula_need_offhand")
                            .withStyle(ChatFormatting.YELLOW), true);
                    return InteractionResult.FAIL;
                }
                fillState = bi.getBlock().defaultBlockState();
            }

            int x0 = Math.max(0, Math.min(a.getX(), tx));
            int x1 = Math.min(15, Math.max(a.getX(), tx));
            int y0 = Math.max(0, Math.min(a.getY(), ty));
            int y1 = Math.min(15, Math.max(a.getY(), ty));
            int z0 = Math.max(0, Math.min(a.getZ(), tz));
            int z1 = Math.min(15, Math.max(a.getZ(), tz));

            int volume = (x1 - x0 + 1) * (y1 - y0 + 1) * (z1 - z0 + 1);
            int realBlocksNeeded = fillState.isAir() || player.getAbilities().instabuild ? 0 : Math.max(1, (volume + 63) / 64);
            if (realBlocksNeeded > 0 && off.getCount() < realBlocksNeeded) {
                player.displayClientMessage(Component.translatable("arsminuta.msg.spatula_not_enough", realBlocksNeeded)
                        .withStyle(ChatFormatting.RED), true);
                return InteractionResult.FAIL;
            }
            if (realBlocksNeeded > 0) {
                off.shrink(realBlocksNeeded);
            }

            for (int y = y0; y <= y1; y++) {
                for (int z = z0; z <= z1; z++) {
                    for (int x = x0; x <= x1; x++) {
                        be.setMicroBlock(x, y, z, fillState, false);
                    }
                }
            }
            be.markVoxelsChanged();
            level.playSound(null, pos, SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.BLOCKS, 0.6F, 1.4F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("arsminuta.tooltip.spatula").withStyle(ChatFormatting.GRAY));
    }
}
