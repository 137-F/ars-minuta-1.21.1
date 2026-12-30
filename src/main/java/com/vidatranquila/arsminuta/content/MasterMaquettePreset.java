package com.vidatranquila.arsminuta.content;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum MasterMaquettePreset {
    STORM_LIGHTHOUSE("storm_lighthouse", DioramaSampleType.ABYSSAL_FOAM),
    COASTAL_CITADEL("coastal_citadel", DioramaSampleType.ABYSSAL_FOAM),
    SUNKEN_SANCTUARY("sunken_sanctuary", DioramaSampleType.BIOLUMINESCENT_MOSS),
    SUN_PYRAMID("sun_pyramid", DioramaSampleType.SOLAR_VITRIFIED_SAND),
    ALPINE_HAMLET("alpine_hamlet", DioramaSampleType.PERENNIAL_FROST),
    GOTHIC_CATHEDRAL("gothic_cathedral", DioramaSampleType.PERENNIAL_FROST),
    NETHER_BASTION_CUT("nether_bastion_cut", DioramaSampleType.INCANDESCENT_ASH),
    ASTRAL_OBSERVATORY("astral_observatory", DioramaSampleType.ASTRAL_VOID_DUST);

    private static final Map<String, MasterMaquettePreset> BY_ID = Arrays.stream(values())
            .collect(Collectors.toMap(MasterMaquettePreset::id, Function.identity()));

    private final String id;
    private final DioramaSampleType requiredSample;

    MasterMaquettePreset(String id, DioramaSampleType requiredSample) {
        this.id = id;
        this.requiredSample = requiredSample;
    }

    public String id() {
        return id;
    }

    public DioramaSampleType requiredSample() {
        return requiredSample;
    }

    public String translationKey() {
        return "arsminuta.preset." + id;
    }

    public String sourceHintKey() {
        return "arsminuta.preset." + id + ".source";
    }

    public static MasterMaquettePreset byId(String id) {
        return BY_ID.getOrDefault(id, STORM_LIGHTHOUSE);
    }
}
