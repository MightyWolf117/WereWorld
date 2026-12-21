package com.wereworld.client;

import com.wereworld.faction.FactionType;

public final class ClientFactionData {
    public static String factionId = "none";
    public static int reputation = 0;
    public static int rank = 0;
    public static int repHunters = 0;
    public static int repWild = 0;
    public static int repTrue = 0;
    public static boolean canSummon = false;

    private ClientFactionData() {}

    public static FactionType getFaction() {
        return FactionType.byId(factionId);
    }
}
