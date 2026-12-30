package com.vidatranquila.arsminuta.content;

import net.minecraft.ChatFormatting;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum BottleShipType {
    COASTAL_SLOOP("coastal_sloop", 1, 0xFF7A4E2D, 0xFFF2ECE1, 0xFF287494, false, false, DioramaSampleType.ABYSSAL_FOAM),
    DISCOVERY_CARAVEL("discovery_caravel", 2, 0xFF6B4226, 0xFFF5EFE2, 0xFF236B8E, true, false, DioramaSampleType.ABYSSAL_FOAM),
    MERCHANT_BRIGANTINE("merchant_brigantine", 2, 0xFF5A3820, 0xFFEADFC9, 0xFF1E6385, true, false, DioramaSampleType.ABYSSAL_FOAM),
    IMPERIAL_GALLEON("imperial_galleon", 3, 0xFF5C3419, 0xFFFFF4D8, 0xFF19587A, true, false, DioramaSampleType.ABYSSAL_FOAM),
    FRIGATE_OF_THE_LINE("frigate_of_the_line", 3, 0xFF2F2B28, 0xFFEDE8DF, 0xFF1C4F6E, true, false, DioramaSampleType.ABYSSAL_FOAM),
    NORDIC_LONGSKIP("nordic_longskip", 1, 0xFF6E4726, 0xFFC23B2B, 0xFF4D94B8, true, false, DioramaSampleType.PERENNIAL_FROST),
    SCARLET_JUNK("scarlet_junk", 3, 0xFF592A1E, 0xFFC83228, 0xFF22848E, true, false, DioramaSampleType.SOLAR_VITRIFIED_SAND),
    PADDLE_STEAMER("paddle_steamer", 1, 0xFF3E3A38, 0xFFD9B44A, 0xFF2A6F7D, true, false, DioramaSampleType.INCANDESCENT_ASH),
    BRASS_NAUTILUS("brass_nautilus", 0, 0xFFC48E3C, 0xFF5EE6D8, 0xFF113F59, true, true, DioramaSampleType.BIOLUMINESCENT_MOSS),
    CLOCKWORK_AIRSHIP("clockwork_airship", 2, 0xFF8A582C, 0xFFE8D8B5, 0xFF8C63C9, true, false, DioramaSampleType.ASTRAL_VOID_DUST),
    POLAR_ICEBREAKER("polar_icebreaker", 2, 0xFF8F2D24, 0xFFE5ECEF, 0xFF88D4F2, true, false, DioramaSampleType.PERENNIAL_FROST),
    FLYING_DUTCHMAN("flying_dutchman", 3, 0xFF1F3D36, 0xFF66FFD2, 0xFF103834, true, true, DioramaSampleType.BIOLUMINESCENT_MOSS);

    public enum QualityGrade {
        STUDY("study", "★", ChatFormatting.GRAY),
        ARTISAN("artisan", "★★", ChatFormatting.AQUA),
        MASTERPIECE("masterpiece", "★★★", ChatFormatting.GOLD),
        IMPERIAL_ARCHIVE("imperial_archive", "★★★★", ChatFormatting.LIGHT_PURPLE);

        private final String id;
        private final String stars;
        private final ChatFormatting color;

        QualityGrade(String id, String stars, ChatFormatting color) {
            this.id = id;
            this.stars = stars;
            this.color = color;
        }

        public String id() {
            return id;
        }

        public String stars() {
            return stars;
        }

        public ChatFormatting color() {
            return color;
        }

        public String translationKey() {
            return "arsminuta.grade." + id;
        }

        public static QualityGrade byId(String id) {
            for (QualityGrade g : values()) {
                if (g.id.equals(id)) return g;
            }
            return ARTISAN;
        }
    }

    private static final Map<String, BottleShipType> BY_ID = Arrays.stream(values())
            .collect(Collectors.toMap(BottleShipType::id, Function.identity()));

    private final String id;
    private final int masts;
    private final int hullColor;
    private final int sailColor;
    private final int seaColor;
    private final boolean requiresSeaRelic;
    private final boolean emissive;
    private final DioramaSampleType sampleType;

    BottleShipType(String id, int masts, int hullColor, int sailColor, int seaColor,
                   boolean requiresSeaRelic, boolean emissive, DioramaSampleType sampleType) {
        this.id = id;
        this.masts = masts;
        this.hullColor = hullColor;
        this.sailColor = sailColor;
        this.seaColor = seaColor;
        this.requiresSeaRelic = requiresSeaRelic;
        this.emissive = emissive;
        this.sampleType = sampleType;
    }

    public String id() {
        return id;
    }

    public int masts() {
        return masts;
    }

    public int hullColor() {
        return hullColor;
    }

    public int sailColor() {
        return sailColor;
    }

    public int seaColor() {
        return seaColor;
    }

    public boolean requiresSeaRelic() {
        return requiresSeaRelic;
    }

    public boolean emissive() {
        return emissive;
    }

    public DioramaSampleType sampleType() {
        return sampleType;
    }

    public String translationKey() {
        return "arsminuta.ship." + id;
    }

    public static BottleShipType byId(String id) {
        return BY_ID.getOrDefault(id, COASTAL_SLOOP);
    }
}
