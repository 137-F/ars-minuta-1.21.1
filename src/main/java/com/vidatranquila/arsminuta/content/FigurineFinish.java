package com.vidatranquila.arsminuta.content;

import net.minecraft.ChatFormatting;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum FigurineFinish {
    RAW_PEWTER("raw_pewter", ChatFormatting.GRAY, 0xFF9EA4AD, false),
    HAND_PAINTED("hand_painted", ChatFormatting.AQUA, 0xFFFFFFFF, false),
    PATINATED_BRONZE("patinated_bronze", ChatFormatting.GOLD, 0xFFB87A44, true),
    IMPERIAL_GOLD("imperial_gold", ChatFormatting.YELLOW, 0xFFFFD34D, true);

    private static final Map<String, FigurineFinish> BY_ID = Arrays.stream(values())
            .collect(Collectors.toMap(FigurineFinish::id, Function.identity()));

    private final String id;
    private final ChatFormatting chatColor;
    private final int metallicTint;
    private final boolean metallicOverride;

    FigurineFinish(String id, ChatFormatting chatColor, int metallicTint, boolean metallicOverride) {
        this.id = id;
        this.chatColor = chatColor;
        this.metallicTint = metallicTint;
        this.metallicOverride = metallicOverride;
    }

    public String id() {
        return id;
    }

    public ChatFormatting chatColor() {
        return chatColor;
    }

    public int metallicTint() {
        return metallicTint;
    }

    public boolean metallicOverride() {
        return metallicOverride;
    }

    public String translationKey() {
        return "arsminuta.finish." + id;
    }

    public static FigurineFinish byId(String id) {
        return BY_ID.getOrDefault(id, HAND_PAINTED);
    }
}
