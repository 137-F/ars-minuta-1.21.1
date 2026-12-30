package com.vidatranquila.arsminuta.content;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum FigurineType {
    // Series I: Townsfolk & Artisans (10)
    MERCHANT("merchant", Series.TOWNSFOLK, Pose.STANDING, 0xFFD8B48A, 0xFF2F5E8C, 0xFFC9983A, false),
    BLACKSMITH("blacksmith", Series.TOWNSFOLK, Pose.TOOL_RAISED, 0xFFC99B72, 0xFF3A3532, 0xFF8C5230, false),
    LIBRARIAN("librarian", Series.TOWNSFOLK, Pose.BOOK_HOLDING, 0xFFE2BE96, 0xFF6E2635, 0xFFE8DEC8, false),
    FARMER("farmer", Series.TOWNSFOLK, Pose.STANDING, 0xFFD2A478, 0xFF567A35, 0xFFD9B84E, false),
    TOWN_GUARD("town_guard", Series.TOWNSFOLK, Pose.SPEAR_GUARD, 0xFFD9B088, 0xFF707985, 0xFF254470, false),
    BAKER("baker", Series.TOWNSFOLK, Pose.STANDING, 0xFFE4BC96, 0xFFF0EDE6, 0xFFB8743B, false),
    CARTOGRAPHER("cartographer", Series.TOWNSFOLK, Pose.SPYGLASS, 0xFFD8B088, 0xFF3C6458, 0xFFD4AF37, false),
    HOROLOGIST("horologist", Series.TOWNSFOLK, Pose.BOOK_HOLDING, 0xFFE0BA94, 0xFF2C2638, 0xFFDAA520, false),
    ANGLER("angler", Series.TOWNSFOLK, Pose.TOOL_RAISED, 0xFFC8966C, 0xFF3B6E75, 0xFF9C7B48, false),
    BUILDER("builder", Series.TOWNSFOLK, Pose.TOOL_RAISED, 0xFFD3A378, 0xFF8B4C2B, 0xFF7D848D, false),

    // Series II: Maritime & Expedition (10)
    NAVAL_CAPTAIN("naval_captain", Series.EXPEDITION, Pose.SPYGLASS, 0xFFDAB088, 0xFF1B3358, 0xFFE0B84C, true),
    HELMSMAN("helmsman", Series.EXPEDITION, Pose.STANDING, 0xFFC9986E, 0xFF2E4D6B, 0xFF8A5A32, true),
    CROWS_NEST_LOOKOUT("crows_nest_lookout", Series.EXPEDITION, Pose.SPYGLASS, 0xFFD8AD82, 0xFF8C3B2B, 0xFFE6D9C2, true),
    DEEP_SEA_DIVER("deep_sea_diver", Series.EXPEDITION, Pose.DIVING_HELM, 0xFFB87333, 0xFF4A5D4E, 0xFF66D6E8, true),
    CORSAIR("corsair", Series.EXPEDITION, Pose.TOOL_RAISED, 0xFFC6936A, 0xFF6E1E24, 0xFF222226, true),
    IMPERIAL_SURVEYOR("imperial_surveyor", Series.EXPEDITION, Pose.SPYGLASS, 0xFFDAB28A, 0xFF5C4632, 0xFFD4AF37, false),
    POLAR_EXPLORER("polar_explorer", Series.EXPEDITION, Pose.SPEAR_GUARD, 0xFFDDB692, 0xFFD8E2E8, 0xFF4A6B82, true),
    MOUNTAINEER("mountaineer", Series.EXPEDITION, Pose.TOOL_RAISED, 0xFFD2A37A, 0xFF6B533B, 0xFFC24632, true),
    ARCHAEOLOGIST("archaeologist", Series.EXPEDITION, Pose.BOOK_HOLDING, 0xFFD8AE84, 0xFF9E845C, 0xFF5C4028, true),
    LIGHTHOUSE_KEEPER("lighthouse_keeper", Series.EXPEDITION, Pose.LANTERN_BEARER, 0xFFD4A880, 0xFF243447, 0xFFFFCC55, true),

    // Series III: Court, Chivalry & Legends (8)
    CROWNED_KING("crowned_king", Series.COURT, Pose.SPEAR_GUARD, 0xFFE3BC96, 0xFF7A1828, 0xFFFFD040, true),
    IMPERIAL_QUEEN("imperial_queen", Series.COURT, Pose.BOOK_HOLDING, 0xFFE8C4A0, 0xFF3E236E, 0xFFFFD858, true),
    JOUSTING_KNIGHT("jousting_knight", Series.COURT, Pose.SPEAR_GUARD, 0xFFB8C0C8, 0xFF8A949E, 0xFFB8292F, true),
    RAMPARTS_ARCHER("ramparts_archer", Series.COURT, Pose.SPYGLASS, 0xFFD6AC84, 0xFF2F5438, 0xFF7A5230, false),
    ARCHMAGE("archmage", Series.COURT, Pose.LANTERN_BEARER, 0xFFDCC0A2, 0xFF2B235A, 0xFF6CE6FF, true),
    ROYAL_BARD("royal_bard", Series.COURT, Pose.BOOK_HOLDING, 0xFFE0B890, 0xFF9C3346, 0xFFE5C158, true),
    CLOCKWORK_AUTOMATON("clockwork_automaton", Series.COURT, Pose.STANDING, 0xFFC8963E, 0xFF8C5E2A, 0xFF58E0D8, true),
    CLASSICAL_SERAPH("classical_seraph", Series.COURT, Pose.WINGED, 0xFFF2EFE9, 0xFFDED9CE, 0xFFE5C66B, true),

    // Series IV: Colossi & Beasts (8)
    IRON_SENTINEL("iron_sentinel", Series.BEASTS, Pose.COLOSSUS, 0xFFC8C4BC, 0xFF9E9A90, 0xFF5C8A47, false),
    SKELETON_MARKSMAN("skeleton_marksman", Series.BEASTS, Pose.SPYGLASS, 0xFFE5E2D8, 0xFFC8C4B8, 0xFF6E5238, false),
    ABYSSAL_GUARDIAN("abyssal_guardian", Series.BEASTS, Pose.BEAST_QUAD, 0xFF538A7E, 0xFF3A645C, 0xFFF27D42, true),
    VOID_WATCHER("void_watcher", Series.BEASTS, Pose.STANDING, 0xFF1A1822, 0xFF121018, 0xFFD95BFF, true),
    HOVERING_GHAST("hovering_ghast", Series.BEASTS, Pose.FLOATING, 0xFFF0F0F2, 0xFFD0D2D8, 0xFFCF4848, true),
    INFERNAL_BLAZE("infernal_blaze", Series.BEASTS, Pose.FLOATING, 0xFFFFB82E, 0xFFD96A1B, 0xFFFFF08A, true),
    SOARING_DRAGON("soaring_dragon", Series.BEASTS, Pose.WINGED, 0xFF221E29, 0xFF383044, 0xFFC44DFF, true),
    ABYSSAL_KRAKEN("abyssal_kraken", Series.BEASTS, Pose.FLOATING, 0xFF6E243B, 0xFF471628, 0xFF4EE0B8, true);

    public enum Series {
        TOWNSFOLK("townsfolk"),
        EXPEDITION("expedition"),
        COURT("court"),
        BEASTS("beasts");

        private final String id;

        Series(String id) {
            this.id = id;
        }

        public String id() {
            return id;
        }

        public String translationKey() {
            return "arsminuta.series." + id;
        }
    }

    public enum Pose {
        STANDING,
        TOOL_RAISED,
        BOOK_HOLDING,
        SPEAR_GUARD,
        SPYGLASS,
        DIVING_HELM,
        LANTERN_BEARER,
        WINGED,
        COLOSSUS,
        BEAST_QUAD,
        FLOATING
    }

    private static final Map<String, FigurineType> BY_ID = Arrays.stream(values())
            .collect(Collectors.toMap(FigurineType::id, Function.identity()));

    private final String id;
    private final Series series;
    private final Pose pose;
    private final int headColor;
    private final int bodyColor;
    private final int accentColor;
    private final boolean explorationExclusive;

    FigurineType(String id, Series series, Pose pose, int headColor, int bodyColor, int accentColor, boolean explorationExclusive) {
        this.id = id;
        this.series = series;
        this.pose = pose;
        this.headColor = headColor;
        this.bodyColor = bodyColor;
        this.accentColor = accentColor;
        this.explorationExclusive = explorationExclusive;
    }

    public String id() {
        return id;
    }

    public Series series() {
        return series;
    }

    public Pose pose() {
        return pose;
    }

    public int headColor() {
        return headColor;
    }

    public int bodyColor() {
        return bodyColor;
    }

    public int accentColor() {
        return accentColor;
    }

    public boolean explorationExclusive() {
        return explorationExclusive;
    }

    public String translationKey() {
        return "arsminuta.figurine." + id;
    }

    public String hintTranslationKey() {
        return "arsminuta.figurine." + id + ".hint";
    }

    public static FigurineType byId(String id) {
        return BY_ID.getOrDefault(id, MERCHANT);
    }

    public static List<FigurineType> bySeries(Series series) {
        return Arrays.stream(values()).filter(t -> t.series == series).toList();
    }
}
