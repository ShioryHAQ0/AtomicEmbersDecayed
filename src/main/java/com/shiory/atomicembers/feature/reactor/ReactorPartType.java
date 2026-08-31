package com.shiory.atomicembers.feature.reactor;

public enum ReactorPartType {
    INPUT,
    OUTPUT,
    URANIUM_238,
    DAWNSTONE,
    ASHEN_STONE;

    public boolean member() {
        return this != INPUT && this != OUTPUT;
    }
}
