package com.vidatranquila.arsminuta.item;

import com.vidatranquila.arsminuta.registry.AMDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.List;

public final class MaquetteToolItems {

    public static class ModelerTweezersItem extends Item {
        public ModelerTweezersItem(Properties properties) {
            super(properties);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.translatable("arsminuta.tooltip.tweezers.1").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("arsminuta.tooltip.tweezers.2").withStyle(ChatFormatting.DARK_AQUA));
        }
    }

    public static class ArchitecturalBlueprintItem extends Item {
        public ArchitecturalBlueprintItem(Properties properties) {
            super(properties);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            AMDataComponents.BlueprintData bp = stack.get(AMDataComponents.BLUEPRINT.get());
            if (bp != null) {
                tooltip.add(Component.literal(bp.title()).withStyle(ChatFormatting.GOLD));
                tooltip.add(Component.translatable("arsminuta.tooltip.blueprint_meta", bp.author(), bp.surveyedDay())
                        .withStyle(ChatFormatting.GRAY));
            }
            tooltip.add(Component.translatable("arsminuta.tooltip.blueprint_use").withStyle(ChatFormatting.DARK_AQUA));
        }
    }

    public static class MaquettePlinthBlockItem extends BlockItem {
        public MaquettePlinthBlockItem(Block block, Properties properties) {
            super(block, properties);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            AMDataComponents.MaquetteSnapshot snap = stack.get(AMDataComponents.MAQUETTE_SNAPSHOT.get());
            if (snap != null) {
                if (!snap.title().isEmpty()) {
                    tooltip.add(Component.literal("« " + snap.title() + " »").withStyle(ChatFormatting.GOLD));
                }
                int count = 0;
                byte[] b = snap.voxelBytesCopy();
                for (int i = 0; i + 1 < b.length; i += 2) {
                    if (b[i] != 0 || b[i + 1] != 0) count++;
                }
                tooltip.add(Component.translatable("arsminuta.tooltip.plinth_saved", count, snap.figurines().size())
                        .withStyle(ChatFormatting.AQUA));
            } else {
                tooltip.add(Component.translatable("arsminuta.tooltip.plinth_empty").withStyle(ChatFormatting.GRAY));
            }
        }
    }

    private MaquetteToolItems() {
    }
}
