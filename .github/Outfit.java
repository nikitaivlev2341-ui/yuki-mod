package com.yukimod.entity;

/** Одяг (не броня). warmth впливає на те, чи мерзне Юкі в холодних біомах. */
public enum Outfit {
    WINTER_COAT("winter_coat", "Біле зимове пальто", 3),
    KNIT_SWEATER("knit_sweater", "В'язаний светр", 2),
    SNOW_DRESS("snow_dress", "Сніжна сукня", 0),
    FLUFFY_HOODIE("fluffy_hoodie", "Пухнасте худі", 2);

    public final String id;
    public final String title;
    public final int warmth;

    Outfit(String id, String title, int warmth) { this.id = id; this.title = title; this.warmth = warmth; }

    public static Outfit byIndex(int i) { Outfit[] v = values(); return v[Math.floorMod(i, v.length)]; }
}
