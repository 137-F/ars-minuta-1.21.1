package com.vidatranquila.arsminuta.item;

import com.vidatranquila.arsminuta.block.MaquettePlinthBlock;
import com.vidatranquila.arsminuta.block.entity.MaquettePlinthBlockEntity;
import com.vidatranquila.arsminuta.registry.AMDataComponents;
import com.vidatranquila.arsminuta.registry.AMItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Brass Surveyor's Theodolite: surveys real-world player builds (up to 48x16x48 -> 3x3 connected plinths!)
 * onto Parchment / Paper as collectible Architectural Blueprints ready to assemble in 1:16 miniature.
 */
public class SurveyorTheodoliteItem extends Item {

    public SurveyorTheodoliteItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos clicked = ctx.getClickedPos();
        Player player = ctx.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        ItemStack stack = ctx.getItemInHand();
        String dimId = level.dimension().location().toString();

        if (player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                stack.remove(AMDataComponents.SURVEY_SELECTION.get());
                player.displayClientMessage(Component.translatable("arsminuta.msg.theodolite_cleared")
                        .withStyle(ChatFormatting.YELLOW), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        AMDataComponents.SurveySelection sel = stack.get(AMDataComponents.SURVEY_SELECTION.get());
        if (sel == null || !sel.dimension().equals(dimId)) {
            if (!level.isClientSide()) {
                stack.set(AMDataComponents.SURVEY_SELECTION.get(),
                        new AMDataComponents.SurveySelection(dimId, clicked, Optional.empty()));
                level.playSound(null, clicked, SoundEvents.SPYGLASS_USE, SoundSource.PLAYERS, 0.8F, 1.2F);
                player.displayClientMessage(Component.translatable("arsminuta.msg.theodolite_a",
                        clicked.getX(), clicked.getY(), clicked.getZ()).withStyle(ChatFormatting.GOLD), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        if (!level.isClientSide()) {
            BlockPos a = sel.cornerA();
            int minX = Math.min(a.getX(), clicked.getX());
            int minY = Math.min(a.getY(), clicked.getY());
            int minZ = Math.min(a.getZ(), clicked.getZ());
            int maxX = Math.max(a.getX(), clicked.getX());
            int maxY = Math.max(a.getY(), clicked.getY());
            int maxZ = Math.max(a.getZ(), clicked.getZ());

            int spanX = Math.min(48, maxX - minX + 1);
            int spanZ = Math.min(48, maxZ - minZ + 1);
            int quadsX = Math.max(1, (spanX + 15) / 16);
            int quadsZ = Math.max(1, (spanZ + 15) / 16);
            int totalSheets = quadsX * quadsZ;

            if (!player.getAbilities().instabuild && countPaper(player) < totalSheets) {
                player.displayClientMessage(Component.translatable("arsminuta.msg.theodolite_need_paper", totalSheets)
                        .withStyle(ChatFormatting.RED), true);
                return InteractionResult.FAIL;
            }
            if (!player.getAbilities().instabuild) {
                consumePaper(player, totalSheets);
            }

            long day = level.getDayTime() / 24000L;
            String author = player.getGameProfile().getName();
            for (int qz = 0; qz < quadsZ; qz++) {
                for (int qx = 0; qx < quadsX; qx++) {
                    ItemStack bpStack = captureQuadrant(level, minX + qx * 16, minY, minZ + qz * 16,
                            qx, qz, quadsX, quadsZ, author, day);
                    com.vidatranquila.arsminuta.ArsMinuta.giveItem(player, bpStack);
                }
            }

            stack.remove(AMDataComponents.SURVEY_SELECTION.get());
            level.playSound(null, clicked, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 0.9F, 1.1F);
            player.displayClientMessage(Component.translatable("arsminuta.msg.theodolite_done", totalSheets)
                    .withStyle(ChatFormatting.GREEN), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    public static ItemStack captureQuadrant(Level level, int baseX, int baseY, int baseZ,
                                            int qx, int qz, int totalQx, int totalQz, String author, long day) {
        List<String> palette = new ArrayList<>();
        palette.add("minecraft:air");
        Map<String, Integer> indexMap = new HashMap<>();
        indexMap.put("minecraft:air", 0);

        List<Integer> voxels = new ArrayList<>(MaquettePlinthBlockEntity.TOTAL_VOXELS);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int my = 0; my < 16; my++) {
            for (int mz = 0; mz < 16; mz++) {
                for (int mx = 0; mx < 16; mx++) {
                    cursor.set(baseX + mx, baseY + my, baseZ + mz);
                    BlockState st = level.getBlockState(cursor);
                    if (st.isAir() || st.getBlock() instanceof MaquettePlinthBlock) {
                        voxels.add(0);
                    } else {
                        String id = BuiltInRegistries.BLOCK.getKey(st.getBlock()).toString();
                        Integer idx = indexMap.get(id);
                        if (idx == null) {
                            idx = palette.size();
                            palette.add(id);
                            indexMap.put(id, idx);
                        }
                        voxels.add(idx);
                    }
                }
            }
        }

        String title = totalQx == 1 && totalQz == 1
                ? "Relevo (" + baseX + ", " + baseZ + ")"
                : "Relevo Q(" + (qx + 1) + "," + (qz + 1) + ") [" + totalQx + "x" + totalQz + "]";

        ItemStack out = new ItemStack(AMItems.ARCHITECTURAL_BLUEPRINT.get());
        out.set(AMDataComponents.BLUEPRINT.get(),
                new AMDataComponents.BlueprintData(title, author, day, qx, qz, totalQx, totalQz, palette, voxels));
        return out;
    }

    private static int countPaper(Player player) {
        int c = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.is(Items.PAPER)) c += s.getCount();
        }
        return c;
    }

    private static void consumePaper(Player player, int count) {
        int rem = count;
        for (int i = 0; i < player.getInventory().getContainerSize() && rem > 0; i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.is(Items.PAPER)) {
                int take = Math.min(rem, s.getCount());
                s.shrink(take);
                rem -= take;
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("arsminuta.tooltip.theodolite").withStyle(ChatFormatting.GRAY));
        AMDataComponents.SurveySelection sel = stack.get(AMDataComponents.SURVEY_SELECTION.get());
        if (sel != null) {
            BlockPos a = sel.cornerA();
            tooltip.add(Component.translatable("arsminuta.tooltip.theodolite_anchor", a.getX(), a.getY(), a.getZ())
                    .withStyle(ChatFormatting.GOLD));
        }
    }
}
