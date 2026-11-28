package com.killerkill.coffeeteas.tea;

import com.killerkill.coffeeteas.Constants;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

public final class TeaSeeds {
    public static final float DROP_CHANCE = 0.05F;
    public static final TagKey<Biome> BIOMES = TagKey.create(Registries.BIOME, Constants.id("tea_seed_biomes"));

    private TeaSeeds() {}
}
