package com.vidatranquila.arsminuta.item;

import com.vidatranquila.arsminuta.content.FigurineFinish;
import com.vidatranquila.arsminuta.content.FigurineType;
import com.vidatranquila.arsminuta.registry.AMDataComponents;
import com.vidatranquila.arsminuta.registry.AMDataComponents.FigurineData;
import com.vidatranquila.arsminuta.registry.AMItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class FigurineItem extends Item {

    public FigurineItem(Properties properties) {
        super(properties);
    }

    public static ItemStack createStack(FigurineType type, FigurineFinish finish) {
        ItemStack stack = new ItemStack(AMItems.FIGURINE.get());
        stack.set(AMDataComponents.FIGURINE.get(), new FigurineData(type.id(), finish.id()));
        return stack;
    }

    public static FigurineType getType(ItemStack stack) {
        FigurineData d = stack.get(AMDataComponents.FIGURINE.get());
        return d == null ? FigurineType.MERCHANT : FigurineType.byId(d.typeId());
    }

    public static FigurineFinish getFinish(ItemStack stack) {
        FigurineData d = stack.get(AMDataComponents.FIGURINE.get());
        return d == null ? FigurineFinish.HAND_PAINTED : FigurineFinish.byId(d.finishId());
    }

    @Override
    public Component getName(ItemStack stack) {
        FigurineType type = getType(stack);
        FigurineFinish finish = getFinish(stack);
        return Component.translatable("item.arsminuta.figurine.named",
                Component.translatable(type.translationKey()),
                Component.translatable(finish.translationKey())).withStyle(finish.chatColor());
    }

    /**
     * Hand-painting mechanic: holding a Raw Pewter figurine in one hand and the Miniature Paint Kit in the other
     * hand-paints the figurine into a vivid Hand-Painted Museum Miniature!
     */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ItemStack other = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (getFinish(stack) == FigurineFinish.RAW_PEWTER && other.is(AMItems.MINIATURE_PAINT_KIT.get())) {
            if (!level.isClientSide()) {
                FigurineType type = getType(stack);
                ItemStack painted = createStack(type, FigurineFinish.HAND_PAINTED);
                if (stack.getCount() == 1) {
                    player.setItemInHand(hand, painted);
                } else {
                    stack.shrink(1);
                    com.vidatranquila.arsminuta.ArsMinuta.giveItem(player, painted);
                }
                EquipmentSlot otherSlot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.OFFHAND : EquipmentSlot.MAINHAND;
                other.hurtAndBreak(1, player, otherSlot);
                level.playSound(null, player.blockPosition(), SoundEvents.BRUSH_GENERIC, SoundSource.PLAYERS, 0.9F, 1.3F);
                player.displayClientMessage(Component.translatable("arsminuta.msg.figurine_painted",
                        Component.translatable(type.translationKey())).withStyle(ChatFormatting.AQUA), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        return super.use(level, player, hand);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        FigurineType type = getType(stack);
        FigurineFinish finish = getFinish(stack);
        tooltip.add(Component.translatable("arsminuta.tooltip.figurine_series",
                Component.translatable(type.series().translationKey())).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("arsminuta.tooltip.figurine_finish",
                Component.translatable(finish.translationKey())).withStyle(finish.chatColor()));
        if (finish == FigurineFinish.RAW_PEWTER) {
            tooltip.add(Component.translatable("arsminuta.tooltip.figurine_paint_hint").withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.translatable("arsminuta.tooltip.figurine_place").withStyle(ChatFormatting.DARK_AQUA));
    }
}
