package com.vidatranquila.arsminuta.block.entity;

import com.vidatranquila.arsminuta.content.BottleShipType;
import com.vidatranquila.arsminuta.content.BottleShipType.QualityGrade;
import com.vidatranquila.arsminuta.content.DioramaSampleType;
import com.vidatranquila.arsminuta.registry.AMBlockEntities;
import com.vidatranquila.arsminuta.registry.AMDataComponents.BottleShipData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ShipInBottleBlockEntity extends BlockEntity {

    private String shipId = BottleShipType.COASTAL_SLOOP.id();
    private String gradeId = QualityGrade.ARTISAN.id();
    private String sampleId = DioramaSampleType.ABYSSAL_FOAM.id();
    private int stage = 0; // 0=empty, 1=sea, 2=hull_folded, 3=rigging_raised, 4=wax_sealed
    private String builderName = "";
    private long builtDay = 0L;

    public ShipInBottleBlockEntity(BlockPos pos, BlockState state) {
        super(AMBlockEntities.SHIP_IN_BOTTLE.get(), pos, state);
    }

    public BottleShipType getShipType() {
        return BottleShipType.byId(shipId);
    }

    public QualityGrade getGrade() {
        return QualityGrade.byId(gradeId);
    }

    public DioramaSampleType getSampleType() {
        return DioramaSampleType.byId(sampleId);
    }

    public int getStage() {
        return stage;
    }

    public String getBuilderName() {
        return builderName;
    }

    public long getBuiltDay() {
        return builtDay;
    }

    public void pourSeaBase(DioramaSampleType sample) {
        this.sampleId = sample.id();
        this.stage = 1;
        sync();
    }

    public void insertFoldedHull(BottleShipType ship) {
        this.shipId = ship.id();
        this.stage = 2;
        sync();
    }

    public void raiseRigging(QualityGrade grade) {
        this.gradeId = grade.id();
        this.stage = 3;
        sync();
    }

    public void sealBottle(String builder, long day) {
        this.builderName = builder == null ? "" : builder;
        this.builtDay = day;
        this.stage = 4;
        sync();
    }

    public BottleShipData toComponentData() {
        return new BottleShipData(shipId, gradeId, stage, builderName, builtDay);
    }

    public void loadFromComponentData(BottleShipData data) {
        this.shipId = data.shipId();
        this.gradeId = data.gradeId();
        this.stage = data.stage();
        this.builderName = data.builderName();
        this.builtDay = data.builtDay();
        this.sampleId = BottleShipType.byId(this.shipId).sampleType().id();
        sync();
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
        tag.putString("Ship", shipId);
        tag.putString("Grade", gradeId);
        tag.putString("Sample", sampleId);
        tag.putInt("Stage", stage);
        tag.putString("Builder", builderName);
        tag.putLong("Day", builtDay);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.shipId = tag.getString("Ship");
        this.gradeId = tag.getString("Grade");
        this.sampleId = tag.contains("Sample") ? tag.getString("Sample") : BottleShipType.byId(shipId).sampleType().id();
        this.stage = tag.getInt("Stage");
        this.builderName = tag.getString("Builder");
        this.builtDay = tag.getLong("Day");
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
