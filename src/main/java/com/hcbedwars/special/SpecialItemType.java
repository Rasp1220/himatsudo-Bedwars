package com.hcbedwars.special;

public enum SpecialItemType {
    FIREBALL,
    TNT,
    BRIDGE_EGG,
    DREAM_DEFENDER;

    public static SpecialItemType fromString(String s) {
        for (SpecialItemType t : values()) {
            if (t.name().equalsIgnoreCase(s)) return t;
        }
        return null;
    }
}
