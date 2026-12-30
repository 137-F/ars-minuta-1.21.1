package com.vidatranquila.arsminuta.content;

import net.minecraft.ChatFormatting;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum DioramaSampleType {
    ABYSSAL_FOAM("abyssal_foam", ChatFormatting.DARK_AQUA, 0xFF1F6E8C),
    PERENNIAL_FROST("perennial_frost", ChatFormatting.AQUA, 0xFFB8ECFF),
    SOLAR_VITRIFIED_SAND("solar_vitrified_sand", ChatFormatting.GOLD, 0xFFE8B858),
    BIOLUMINESCENT_MOSS("bioluminescent_moss", ChatFormatting.GREEN, 0xFF56E39F),
    INCANDESCENT_ASH("incandescent_ash", ChatFormatting.RED, 0xFFE05A2B),
    ASTRAL_VOID_DUST("astral_void_dust", ChatFormatting.LIGHT_PURPLE, 0xFFB86BFF);

    private static final Map<String, DioramaSampleType> BY_ID = Arrays.stream(values())
            .collect(Collectors.toMap(DioramaSampleType::id, Function.identity()));

    private final String id;
    private final ChatFormatting chatColor;
    private final int tint;

    DioramaSampleType(String id, ChatFormatting chatColor, int tint) {
        this.id = id;
        this.chatColor = chatColor;
        this.tint = tint;
    }

    public String id() {
        return id;
    }

    public ChatFormatting chatColor() {
        return chatColor;
    }

    public int tint() {
        return tint;
    }

    public String translationKey() {
        return "arsminuta.sample." + id;
    }

    public String conditionKey() {
        return "arsminuta.sample." + id + ".condition";
    }

    public static DioramaSampleType byId(String id) {
        return BY_ID.getOrDefault(id, ABYSSAL_FOAM);
    }
}
