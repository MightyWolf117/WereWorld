package com.wereworld.client;

import com.wereworld.network.SyncLycanthropyPayload;

public class ClientLycanthropyData {
    public static boolean isLycanthrope = false;
    public static boolean isTransformed = false;
    public static boolean isAlpha = false;
    public static int karma = 0;
    public static int controlLevel = 0;
    public static int wildLevel = 0;
    public static int evolutionPoints = 0;
    public static int alphaHp = 0;
    public static int alphaDef = 0;
    public static int alphaSpd = 0;
    public static int alphaJump = 0;
    public static int alphaAtk = 0;
    public static boolean isBrutalSprint = false;

    public static void update(SyncLycanthropyPayload payload) {
        isLycanthrope = payload.isLycanthrope();
        isTransformed = payload.isTransformed();
        isAlpha = payload.isAlpha();
        karma = payload.karma();
        controlLevel = payload.controlLevel();
        wildLevel = payload.wildLevel();
        evolutionPoints = payload.evolutionPoints();
        alphaHp = payload.alphaHp();
        alphaDef = payload.alphaDef();
        alphaSpd = payload.alphaSpd();
        alphaJump = payload.alphaJump();
        alphaAtk = payload.alphaAtk();
        isBrutalSprint = payload.isBrutalSprint();
    }
}
