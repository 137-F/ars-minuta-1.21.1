package com.vidatranquila.arsminuta.block.entity;

import com.vidatranquila.arsminuta.registry.AMBlockEntities;
import com.vidatranquila.arsminuta.registry.AMDataComponents;
import com.vidatranquila.arsminuta.registry.AMDataComponents.MaquetteSnapshot;
import com.vidatranquila.arsminuta.registry.AMDataComponents.PlacedFigurine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MaquettePlinthBlockEntity extends BlockEntity {

    public static final int GRID = 16;
    public static final int TOTAL_VOXELS = GRID * GRID * GRID; // 4096
    public static final int MAX_FIGURINES = 24;

    private final List<BlockState> palette = new ArrayList<>();
    private final short[] voxels = new short[TOTAL_VOXELS];
    private final List<PlacedFigurine> figurines = new ArrayList<>();

    private String title = "";
    private String author = "";
    private long createdDay = 0L;
    private boolean hasCloche = false;
    private int filledCount = 0;

    // Incremented on every change so the client renderer invalidates its culled mesh cache in O(1)
    private int meshRevision = 1;
    public transient Object clientMeshCache = null;
    public transient int clientCachedRevision = -1;

    public MaquettePlinthBlockEntity(BlockPos pos, BlockState state) {
        super(AMBlockEntities.MAQUETTE_PLINTH.get(), pos, state);
        this.palette.add(Blocks.AIR.defaultBlockState());
    }

    public static int index(int mx, int my, int mz) {
        return (my << 8) | (mz << 4) | mx;
    }

    public boolean inBounds(int mx, int my, int mz) {
        return mx >= 0 && mx < GRID && my >= 0 && my < GRID && mz >= 0 && mz < GRID;
    }

    public BlockState getMicroBlock(int mx, int my, int mz) {
        if (!inBounds(mx, my, mz)) {
            return Blocks.AIR.defaultBlockState();
        }
        int idx = voxels[index(mx, my, mz)] & 0xFFFF;
        if (idx <= 0 || idx >= palette.size()) {
            return Blocks.AIR.defaultBlockState();
        }
        return palette.get(idx);
    }

    public boolean isFilled(int mx, int my, int mz) {
        return !getMicroBlock(mx, my, mz).isAir();
    }

    public boolean setMicroBlock(int mx, int my, int mz, BlockState state, boolean syncNow) {
        if (!inBounds(mx, my, mz)) {
            return false;
        }
        BlockState normalized = state == null ? Blocks.AIR.defaultBlockState() : state.getBlock().defaultBlockState();
        int cell = index(mx, my, mz);
        boolean wasAir = (voxels[cell] == 0);
        int paletteIndex = getOrAddPaletteIndex(normalized);
        if ((voxels[cell] & 0xFFFF) == paletteIndex) {
            return false;
        }
        voxels[cell] = (short) paletteIndex;
        boolean nowAir = (paletteIndex == 0);
        if (wasAir && !nowAir) filledCount++;
        else if (!wasAir && nowAir) filledCount = Math.max(0, filledCount - 1);

        if (syncNow) {
            markVoxelsChanged();
        } else {
            meshRevision++;
        }
        return true;
    }

    private int getOrAddPaletteIndex(BlockState state) {
        if (state.isAir()) {
            return 0;
        }
        for (int i = 1; i < palette.size(); i++) {
            if (palette.get(i).getBlock() == state.getBlock()) {
                return i;
            }
        }
        palette.add(state);
        return palette.size() - 1;
    }

    public void clearAll() {
        Arrays.fill(voxels, (short) 0);
        palette.clear();
        palette.add(Blocks.AIR.defaultBlockState());
        figurines.clear();
        filledCount = 0;
        markVoxelsChanged();
    }

    public boolean addFigurine(PlacedFigurine fig) {
        if (figurines.size() >= MAX_FIGURINES) {
            return false;
        }
        figurines.removeIf(existing -> existing.mx() == fig.mx() && existing.my() == fig.my() && existing.mz() == fig.mz());
        figurines.add(fig);
        markVoxelsChanged();
        return true;
    }

    public PlacedFigurine removeNearestFigurine(int mx, int my, int mz) {
        int bestIdx = -1;
        int bestDist = Integer.MAX_VALUE;
        for (int i = 0; i < figurines.size(); i++) {
            PlacedFigurine f = figurines.get(i);
            int d = Math.abs(f.mx() - mx) + Math.abs(f.my() - my) + Math.abs(f.mz() - mz);
            if (d <= 2 && d < bestDist) {
                bestDist = d;
                bestIdx = i;
            }
        }
        if (bestIdx >= 0) {
            PlacedFigurine removed = figurines.remove(bestIdx);
            markVoxelsChanged();
            return removed;
        }
        return null;
    }

    public List<PlacedFigurine> getFigurines() {
        return figurines;
    }

    public boolean hasCloche() {
        return hasCloche;
    }

    public void setHasCloche(boolean hasCloche) {
        this.hasCloche = hasCloche;
        markVoxelsChanged();
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public long getCreatedDay() {
        return createdDay;
    }

    public int getFilledCount() {
        return filledCount;
    }

    public int getMeshRevision() {
        return meshRevision;
    }

    public boolean isEmptyMaquette() {
        return filledCount == 0 && figurines.isEmpty() && !hasCloche;
    }

    public void setMetadata(String title, String author, long day) {
        this.title = title == null ? "" : title;
        this.author = author == null ? "" : author;
        this.createdDay = day;
        markVoxelsChanged();
    }

    public void markVoxelsChanged() {
        this.meshRevision++;
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
        }
    }

    public MaquetteSnapshot toSnapshot() {
        // Compact unused palette entries before exporting
        Map<Integer, Integer> remap = new HashMap<>();
        List<String> outPalette = new ArrayList<>();
        outPalette.add("minecraft:air");
        remap.put(0, 0);

        byte[] packed = new byte[TOTAL_VOXELS * 2];
        for (int i = 0; i < TOTAL_VOXELS; i++) {
            int oldIdx = voxels[i] & 0xFFFF;
            if (oldIdx >= palette.size()) oldIdx = 0;
            Integer newIdx = remap.get(oldIdx);
            if (newIdx == null) {
                ResourceLocation key = BuiltInRegistries.BLOCK.getKey(palette.get(oldIdx).getBlock());
                newIdx = outPalette.size();
                outPalette.add(key.toString());
                remap.put(oldIdx, newIdx);
            }
            packed[i * 2] = (byte) ((newIdx >> 8) & 0xFF);
            packed[i * 2 + 1] = (byte) (newIdx & 0xFF);
        }
        return new MaquetteSnapshot(title, author, createdDay, hasCloche, outPalette, ByteBuffer.wrap(packed), List.copyOf(figurines));
    }

    public void loadFromSnapshot(MaquetteSnapshot snap) {
        this.title = snap.title();
        this.author = snap.author();
        this.createdDay = snap.createdDay();
        this.hasCloche = snap.hasCloche();

        this.palette.clear();
        for (String blockId : snap.palette()) {
            Block b = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(blockId));
            this.palette.add(b.defaultBlockState());
        }
        if (this.palette.isEmpty()) {
            this.palette.add(Blocks.AIR.defaultBlockState());
        }

        byte[] bytes = snap.voxelBytesCopy();
        this.filledCount = 0;
        for (int i = 0; i < TOTAL_VOXELS; i++) {
            int idx = 0;
            if (i * 2 + 1 < bytes.length) {
                idx = ((bytes[i * 2] & 0xFF) << 8) | (bytes[i * 2 + 1] & 0xFF);
            }
            if (idx < 0 || idx >= palette.size()) idx = 0;
            voxels[i] = (short) idx;
            if (idx != 0 && !palette.get(idx).isAir()) {
                filledCount++;
            }
        }

        this.figurines.clear();
        this.figurines.addAll(snap.figurines());
        markVoxelsChanged();
    }

    public void applyBlueprint(AMDataComponents.BlueprintData bp) {
        this.title = bp.title();
        this.author = bp.author();
        this.createdDay = bp.surveyedDay();
        this.palette.clear();
        for (String blockId : bp.palette()) {
            Block b = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(blockId));
            this.palette.add(b.defaultBlockState());
        }
        if (this.palette.isEmpty()) {
            this.palette.add(Blocks.AIR.defaultBlockState());
        }
        this.filledCount = 0;
        List<Integer> vox = bp.voxels();
        for (int i = 0; i < TOTAL_VOXELS; i++) {
            int idx = i < vox.size() ? vox.get(i) : 0;
            if (idx < 0 || idx >= palette.size()) idx = 0;
            this.voxels[i] = (short) idx;
            if (idx != 0 && !palette.get(idx).isAir()) {
                this.filledCount++;
            }
        }
        markVoxelsChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        MaquetteSnapshot snap = toSnapshot();
        tag.putString("Title", snap.title());
        tag.putString("Author", snap.author());
        tag.putLong("CreatedDay", snap.createdDay());
        tag.putBoolean("HasCloche", snap.hasCloche());

        ListTag palList = new ListTag();
        for (String s : snap.palette()) {
            palList.add(StringTag.valueOf(s));
        }
        tag.put("Palette", palList);
        tag.putByteArray("Voxels", snap.voxelBytesCopy());

        ListTag figList = new ListTag();
        for (PlacedFigurine f : snap.figurines()) {
            CompoundTag ft = new CompoundTag();
            ft.putString("Type", f.typeId());
            ft.putString("Finish", f.finishId());
            ft.putByte("MX", (byte) f.mx());
            ft.putByte("MY", (byte) f.my());
            ft.putByte("MZ", (byte) f.mz());
            ft.putByte("Rot", (byte) f.rotation16());
            figList.add(ft);
        }
        tag.put("Figurines", figList);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        String t = tag.getString("Title");
        String a = tag.getString("Author");
        long d = tag.getLong("CreatedDay");
        boolean cloche = tag.getBoolean("HasCloche");

        List<String> pal = new ArrayList<>();
        ListTag palList = tag.getList("Palette", Tag.TAG_STRING);
        for (int i = 0; i < palList.size(); i++) {
            pal.add(palList.getString(i));
        }
        if (pal.isEmpty()) pal.add("minecraft:air");

        byte[] vox = tag.getByteArray("Voxels");
        List<PlacedFigurine> figs = new ArrayList<>();
        ListTag figList = tag.getList("Figurines", Tag.TAG_COMPOUND);
        for (int i = 0; i < figList.size(); i++) {
            CompoundTag ft = figList.getCompound(i);
            figs.add(new PlacedFigurine(
                    ft.getString("Type"),
                    ft.getString("Finish"),
                    ft.getByte("MX"),
                    ft.getByte("MY"),
                    ft.getByte("MZ"),
                    ft.getByte("Rot")
            ));
        }
        loadFromSnapshot(new MaquetteSnapshot(t, a, d, cloche, pal, ByteBuffer.wrap(vox), figs));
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
