package com.finallion.graveyard.blockentities.enums;

import net.minecraft.util.StringRepresentable;

public enum SarcophagusPart implements StringRepresentable {
    HEAD("head"),
    FOOT("foot");

    private final String name;

    SarcophagusPart(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
