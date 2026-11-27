package com.wereworld.client;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class ClientExplorationJournalData {
    private static Map<String, Integer> kills = Collections.emptyMap();

    public static void update(Map<String, Integer> newKills) {
        kills = new LinkedHashMap<>(newKills);
    }

    public static Map<String, Integer> getKills() {
        return kills;
    }
}
