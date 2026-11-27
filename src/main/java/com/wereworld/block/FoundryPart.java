package com.wereworld.block;

import net.minecraft.util.StringRepresentable;

public enum FoundryPart implements StringRepresentable {
    LEFT("left"),
    RIGHT("right");

    private final String name;

    FoundryPart(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    @Override
    public String toString() {
        return this.name;
    }
}
