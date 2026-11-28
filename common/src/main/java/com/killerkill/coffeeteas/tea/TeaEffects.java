package com.killerkill.coffeeteas.tea;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/** Durations are in ticks. Change them here. */
public final class TeaEffects {
    public static final int GREEN_DURATION = 10 * 20;
    public static final int BLACK_DURATION = 60 * 20;
    public static final int GLOW_DURATION = 90 * 20;
    public static final int AMPLIFIER = 0;

    private TeaEffects() {}

    public static void green(LivingEntity entity) {
        entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, GREEN_DURATION, AMPLIFIER));
    }

    public static void black(LivingEntity entity) {
        entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, BLACK_DURATION, AMPLIFIER));
    }

    public static void glow(LivingEntity entity) {
        entity.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, GLOW_DURATION, AMPLIFIER));
    }

    public static void calm(LivingEntity entity) {
        List<Holder<MobEffect>> harmful = new ArrayList<>();
        for (MobEffectInstance instance : entity.getActiveEffects()) {
            if (instance.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
                harmful.add(instance.getEffect());
            }
        }
        for (Holder<MobEffect> effect : harmful) {
            entity.removeEffect(effect);
        }
    }
}
