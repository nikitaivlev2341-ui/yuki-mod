package com.yukimod.entity;

/** Колготки, гольфи тощо. */
public enum Legwear {
    NONE("none", "Без колготок", 0),
    WHITE_TIGHTS("white_tights", "Білі колготки", 1),
    BLACK_TIGHTS("black_tights", "Чорні колготки", 1),
    KNEE_SOCKS("knee_socks", "Гольфи", 1);

    public final String id;
    public final String title;
    public final int warmth;

    Legwear(String id, String title, int warmth) { this.id = id; this.title = title; this.warmth = warmth; }

    public static Legwear byIndex(int i) { Legwear[] v = values(); return v[Math.floorMod(i, v.length)]; }
}
