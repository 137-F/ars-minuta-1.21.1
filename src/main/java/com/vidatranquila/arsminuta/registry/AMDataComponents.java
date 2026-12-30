package com.vidatranquila.arsminuta.registry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.vidatranquila.arsminuta.ArsMinuta;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public final class AMDataComponents {

    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, ArsMinuta.MOD_ID);

    public record FigurineData(String typeId, String finishId) {
        public static final Codec<FigurineData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.STRING.fieldOf("type").forGetter(FigurineData::typeId),
                Codec.STRING.fieldOf("finish").forGetter(FigurineData::finishId)
        ).apply(inst, FigurineData::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, FigurineData> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, FigurineData::typeId,
                ByteBufCodecs.STRING_UTF8, FigurineData::finishId,
                FigurineData::new
        );
    }

    public record PlacedFigurine(String typeId, String finishId, int mx, int my, int mz, int rotation16) {
        public static final Codec<PlacedFigurine> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.STRING.fieldOf("type").forGetter(PlacedFigurine::typeId),
                Codec.STRING.fieldOf("finish").forGetter(PlacedFigurine::finishId),
                Codec.INT.fieldOf("mx").forGetter(PlacedFigurine::mx),
                Codec.INT.fieldOf("my").forGetter(PlacedFigurine::my),
                Codec.INT.fieldOf("mz").forGetter(PlacedFigurine::mz),
                Codec.INT.fieldOf("rot").forGetter(PlacedFigurine::rotation16)
        ).apply(inst, PlacedFigurine::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, PlacedFigurine> STREAM_CODEC = StreamCodec.of(
                (buf, val) -> {
                    buf.writeUtf(val.typeId());
                    buf.writeUtf(val.finishId());
                    buf.writeByte(val.mx());
                    buf.writeByte(val.my());
                    buf.writeByte(val.mz());
                    buf.writeByte(val.rotation16());
                },
                buf -> new PlacedFigurine(
                        buf.readUtf(),
                        buf.readUtf(),
                        buf.readByte(),
                        buf.readByte(),
                        buf.readByte(),
                        buf.readByte()
                )
        );
    }

    /**
     * Stage:
     * 0 = Empty bottle
     * 1 = Sea resin poured
     * 2 = Folded hull & masts inserted
     * 3 = Rigging raised via bottleneck tweezers
     * 4 = Sealed with red wax (Complete collectible!)
     */
    public record BottleShipData(String shipId, String gradeId, int stage, String builderName, long builtDay) {
        public static final Codec<BottleShipData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.STRING.fieldOf("ship").forGetter(BottleShipData::shipId),
                Codec.STRING.fieldOf("grade").forGetter(BottleShipData::gradeId),
                Codec.INT.fieldOf("stage").forGetter(BottleShipData::stage),
                Codec.STRING.fieldOf("builder").forGetter(BottleShipData::builderName),
                Codec.LONG.fieldOf("day").forGetter(BottleShipData::builtDay)
        ).apply(inst, BottleShipData::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, BottleShipData> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, BottleShipData::shipId,
                ByteBufCodecs.STRING_UTF8, BottleShipData::gradeId,
                ByteBufCodecs.VAR_INT, BottleShipData::stage,
                ByteBufCodecs.STRING_UTF8, BottleShipData::builderName,
                ByteBufCodecs.VAR_LONG, BottleShipData::builtDay,
                BottleShipData::new
        );
    }

    public record SurveySelection(String dimension, BlockPos cornerA, Optional<BlockPos> cornerB) {
        public static final Codec<SurveySelection> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.STRING.fieldOf("dimension").forGetter(SurveySelection::dimension),
                BlockPos.CODEC.fieldOf("corner_a").forGetter(SurveySelection::cornerA),
                BlockPos.CODEC.optionalFieldOf("corner_b").forGetter(SurveySelection::cornerB)
        ).apply(inst, SurveySelection::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, SurveySelection> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, SurveySelection::dimension,
                BlockPos.STREAM_CODEC, SurveySelection::cornerA,
                ByteBufCodecs.optional(BlockPos.STREAM_CODEC), SurveySelection::cornerB,
                SurveySelection::new
        );
    }

    public record BlueprintData(String title, String author, long surveyedDay, int quadX, int quadZ,
                                int totalQuadsX, int totalQuadsZ, List<String> palette, List<Integer> voxels) {
        public static final Codec<BlueprintData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.STRING.fieldOf("title").forGetter(BlueprintData::title),
                Codec.STRING.fieldOf("author").forGetter(BlueprintData::author),
                Codec.LONG.fieldOf("day").forGetter(BlueprintData::surveyedDay),
                Codec.INT.fieldOf("qx").forGetter(BlueprintData::quadX),
                Codec.INT.fieldOf("qz").forGetter(BlueprintData::quadZ),
                Codec.INT.fieldOf("tqx").forGetter(BlueprintData::totalQuadsX),
                Codec.INT.fieldOf("tqz").forGetter(BlueprintData::totalQuadsZ),
                Codec.STRING.listOf().fieldOf("palette").forGetter(BlueprintData::palette),
                Codec.INT.listOf().fieldOf("voxels").forGetter(BlueprintData::voxels)
        ).apply(inst, BlueprintData::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, BlueprintData> STREAM_CODEC = StreamCodec.of(
                (buf, val) -> {
                    buf.writeUtf(val.title());
                    buf.writeUtf(val.author());
                    buf.writeVarLong(val.surveyedDay());
                    buf.writeVarInt(val.quadX());
                    buf.writeVarInt(val.quadZ());
                    buf.writeVarInt(val.totalQuadsX());
                    buf.writeVarInt(val.totalQuadsZ());
                    buf.writeCollection(val.palette(), ByteBufCodecs.STRING_UTF8);
                    buf.writeVarInt(val.voxels().size());
                    for (int v : val.voxels()) {
                        buf.writeShort(v);
                    }
                },
                buf -> {
                    String title = buf.readUtf();
                    String author = buf.readUtf();
                    long day = buf.readVarLong();
                    int qx = buf.readVarInt();
                    int qz = buf.readVarInt();
                    int tqx = buf.readVarInt();
                    int tqz = buf.readVarInt();
                    List<String> palette = buf.readList(ByteBufCodecs.STRING_UTF8);
                    int len = buf.readVarInt();
                    List<Integer> voxels = new ArrayList<>(len);
                    for (int i = 0; i < len; i++) {
                        voxels.add((int) buf.readUnsignedShort());
                    }
                    return new BlueprintData(title, author, day, qx, qz, tqx, tqz, List.copyOf(palette), List.copyOf(voxels));
                }
        );
    }

    public record MaquetteSnapshot(String title, String author, long createdDay, boolean hasCloche,
                                   List<String> palette, ByteBuffer packedVoxels, List<PlacedFigurine> figurines) {
        public MaquetteSnapshot {
            palette = List.copyOf(palette);
            figurines = List.copyOf(figurines);
            byte[] copy = new byte[packedVoxels.remaining()];
            packedVoxels.duplicate().get(copy);
            packedVoxels = ByteBuffer.wrap(copy).asReadOnlyBuffer();
        }

        public byte[] voxelBytesCopy() {
            byte[] arr = new byte[packedVoxels.remaining()];
            packedVoxels.duplicate().get(arr);
            return arr;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MaquetteSnapshot other)) return false;
            return createdDay == other.createdDay
                    && hasCloche == other.hasCloche
                    && title.equals(other.title)
                    && author.equals(other.author)
                    && palette.equals(other.palette)
                    && figurines.equals(other.figurines)
                    && Arrays.equals(voxelBytesCopy(), other.voxelBytesCopy());
        }

        @Override
        public int hashCode() {
            int result = title.hashCode();
            result = 31 * result + author.hashCode();
            result = 31 * result + Long.hashCode(createdDay);
            result = 31 * result + Boolean.hashCode(hasCloche);
            result = 31 * result + palette.hashCode();
            result = 31 * result + figurines.hashCode();
            result = 31 * result + Arrays.hashCode(voxelBytesCopy());
            return result;
        }

        public static final Codec<MaquetteSnapshot> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.STRING.fieldOf("title").forGetter(MaquetteSnapshot::title),
                Codec.STRING.fieldOf("author").forGetter(MaquetteSnapshot::author),
                Codec.LONG.fieldOf("day").forGetter(MaquetteSnapshot::createdDay),
                Codec.BOOL.fieldOf("cloche").forGetter(MaquetteSnapshot::hasCloche),
                Codec.STRING.listOf().fieldOf("palette").forGetter(MaquetteSnapshot::palette),
                Codec.BYTE_BUFFER.fieldOf("voxels").forGetter(MaquetteSnapshot::packedVoxels),
                PlacedFigurine.CODEC.listOf().fieldOf("figurines").forGetter(MaquetteSnapshot::figurines)
        ).apply(inst, MaquetteSnapshot::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, MaquetteSnapshot> STREAM_CODEC = StreamCodec.of(
                (buf, val) -> {
                    buf.writeUtf(val.title());
                    buf.writeUtf(val.author());
                    buf.writeVarLong(val.createdDay());
                    buf.writeBoolean(val.hasCloche());
                    buf.writeCollection(val.palette(), ByteBufCodecs.STRING_UTF8);
                    byte[] bytes = val.voxelBytesCopy();
                    buf.writeByteArray(bytes);
                    PlacedFigurine.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, val.figurines());
                },
                buf -> new MaquetteSnapshot(
                        buf.readUtf(),
                        buf.readUtf(),
                        buf.readVarLong(),
                        buf.readBoolean(),
                        buf.readList(ByteBufCodecs.STRING_UTF8),
                        ByteBuffer.wrap(buf.readByteArray()),
                        PlacedFigurine.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf)
                )
        );
    }

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<FigurineData>> FIGURINE =
            DATA_COMPONENTS.register("figurine", () -> DataComponentType.<FigurineData>builder()
                    .persistent(FigurineData.CODEC)
                    .networkSynchronized(FigurineData.STREAM_CODEC)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<BottleShipData>> BOTTLE_SHIP =
            DATA_COMPONENTS.register("bottle_ship", () -> DataComponentType.<BottleShipData>builder()
                    .persistent(BottleShipData.CODEC)
                    .networkSynchronized(BottleShipData.STREAM_CODEC)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SurveySelection>> SURVEY_SELECTION =
            DATA_COMPONENTS.register("survey_selection", () -> DataComponentType.<SurveySelection>builder()
                    .persistent(SurveySelection.CODEC)
                    .networkSynchronized(SurveySelection.STREAM_CODEC)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<BlueprintData>> BLUEPRINT =
            DATA_COMPONENTS.register("blueprint", () -> DataComponentType.<BlueprintData>builder()
                    .persistent(BlueprintData.CODEC)
                    .networkSynchronized(BlueprintData.STREAM_CODEC)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<MaquetteSnapshot>> MAQUETTE_SNAPSHOT =
            DATA_COMPONENTS.register("maquette_snapshot", () -> DataComponentType.<MaquetteSnapshot>builder()
                    .persistent(MaquetteSnapshot.CODEC)
                    .networkSynchronized(MaquetteSnapshot.STREAM_CODEC)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> PRESET_ID =
            DATA_COMPONENTS.register("preset_id", () -> DataComponentType.<String>builder()
                    .persistent(Codec.STRING)
                    .networkSynchronized(ByteBufCodecs.STRING_UTF8)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> SAMPLE_ID =
            DATA_COMPONENTS.register("sample_id", () -> DataComponentType.<String>builder()
                    .persistent(Codec.STRING)
                    .networkSynchronized(ByteBufCodecs.STRING_UTF8)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> MOLD_FIGURINE_ID =
            DATA_COMPONENTS.register("mold_figurine_id", () -> DataComponentType.<String>builder()
                    .persistent(Codec.STRING)
                    .networkSynchronized(ByteBufCodecs.STRING_UTF8)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> SHIP_PART_ID =
            DATA_COMPONENTS.register("ship_part_id", () -> DataComponentType.<String>builder()
                    .persistent(Codec.STRING)
                    .networkSynchronized(ByteBufCodecs.STRING_UTF8)
                    .build());

    private AMDataComponents() {
    }
}
