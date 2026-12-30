package com.vidatranquila.arsminuta.block.entity;

import com.vidatranquila.arsminuta.registry.AMBlockEntities;
import com.vidatranquila.arsminuta.registry.AMDataComponents.FigurineData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

public class FigurineDisplayCaseBlockEntity extends BlockEntity {

    public static final int SLOTS = 12; // 3 stepped velvet shelves x 4 niches

    private final FigurineData[] slots = new FigurineData[SLOTS];

    public FigurineDisplayCaseBlockEntity(BlockPos pos, BlockState state) {
        super(AMBlockEntities.FIGURINE_DISPLAY_CASE.get(), pos, state);
    }

    @Nullable
    public FigurineData getSlot(int index) {
        if (index < 0 || index >= SLOTS) return null;
        return slots[index];
    }

    public int getFilledCount() {
        int c = 0;
        for (FigurineData d : slots) {
            if (d != null) c++;
        }
        return c;
    }

    public boolean insertNext(FigurineData data) {
        for (int i = 0; i < SLOTS; i++) {
            if (slots[i] == null) {
                slots[i] = data;
                sync();
                return true;
            }
        }
        return false;
    }

    public boolean setAtOrNext(int preferredSlot, FigurineData data) {
        if (preferredSlot >= 0 && preferredSlot < SLOTS && slots[preferredSlot] == null) {
            slots[preferredSlot] = data;
            sync();
            return true;
        }
        return insertNext(data);
    }

    @Nullable
    public FigurineData removeAtOrLast(int preferredSlot) {
        if (preferredSlot >= 0 && preferredSlot < SLOTS && slots[preferredSlot] != null) {
            FigurineData removed = slots[preferredSlot];
            slots[preferredSlot] = null;
            sync();
            return removed;
        }
        for (int i = SLOTS - 1; i >= 0; i--) {
            if (slots[i] != null) {
                FigurineData removed = slots[i];
                slots[i] = null;
                sync();
                return removed;
            }
        }
        return null;
    }

    private void sync() {
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ListTag list = new ListTag();
        for (int i = 0; i < SLOTS; i++) {
            if (slots[i] != null) {
                CompoundTag st = new CompoundTag();
                st.putByte("Slot", (byte) i);
                st.putString("Type", slots[i].typeId());
                st.putString("Finish", slots[i].finishId());
                list.add(st);
            }
        }
        tag.put("Items", list);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        for (int i = 0; i < SLOTS; i++) slots[i] = null;
        ListTag list = tag.getList("Items", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag st = list.getCompound(i);
            int slot = st.getByte("Slot") & 0xFF;
            if (slot < SLOTS) {
                slots[slot] = new FigurineData(st.getString("Type"), st.getString("Finish"));
            }
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
