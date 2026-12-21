package com.wereworld.faction;

/**
 * Las 3 facciones principales de WereWorld 3.0.
 */
public enum FactionType {
    NONE("none", 0xFF94A3B8),
    HUNTERS("hunters", 0xFF38BDF8),
    WILD_WEREWOLVES("wild_werewolves", 0xFFE11D48),
    TRUE_WEREWOLVES("true_werewolves", 0xFFF59E0B);

    public final String id;
    public final int colorRgb;

    FactionType(String id, int colorRgb) {
        this.id = id;
        this.colorRgb = colorRgb;
    }

    public static FactionType byId(String id) {
        if (id == null) return NONE;
        for (FactionType t : values()) {
            if (t.id.equalsIgnoreCase(id)) return t;
        }
        return NONE;
    }
}
