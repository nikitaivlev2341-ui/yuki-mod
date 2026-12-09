package com.yukimod.entity;

import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

public enum Emotion {
    NEUTRAL(null, 0, null),
    HAPPY(ParticleTypes.HAPPY_VILLAGER, 5, SoundEvents.ENTITY_ALLAY_ITEM_GIVEN),
    LOVE(ParticleTypes.HEART, 6, SoundEvents.ENTITY_ALLAY_ITEM_GIVEN),
    SHY(ParticleTypes.HEART, 2, SoundEvents.ENTITY_ALLAY_AMBIENT_WITHOUT_ITEM),
    ANGRY(ParticleTypes.ANGRY_VILLAGER, 3, SoundEvents.ENTITY_VILLAGER_NO),
    SAD(ParticleTypes.FALLING_WATER, 6, SoundEvents.ENTITY_ALLAY_HURT),
    COLD(ParticleTypes.SNOWFLAKE, 10, SoundEvents.ENTITY_PLAYER_HURT_FREEZE),
    SURPRISED(ParticleTypes.CRIT, 6, SoundEvents.ENTITY_ALLAY_AMBIENT_WITH_ITEM),
    WAVE(ParticleTypes.NOTE, 2, SoundEvents.ENTITY_ALLAY_AMBIENT_WITHOUT_ITEM);

    public final ParticleEffect particle;
    public final int count;
    public final SoundEvent sound;

    Emotion(ParticleEffect p, int c, SoundEvent s) { particle = p; count = c; sound = s; }

    public static Emotion byIndex(int i) { Emotion[] v = values(); return v[Math.floorMod(i, v.length)]; }
}
