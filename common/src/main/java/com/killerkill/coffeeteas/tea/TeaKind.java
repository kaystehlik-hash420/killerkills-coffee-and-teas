package com.killerkill.coffeeteas.tea;

import com.killerkill.coffeeteas.content.CoffeeTeasContent;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public enum TeaKind {
    GREEN(TeaEffects::green, CoffeeTeasContent.FRESH_TEA_LEAVES),
    BLACK(TeaEffects::black, CoffeeTeasContent.DRIED_TEA_LEAVES),
    GLOW(TeaEffects::glow, CoffeeTeasContent.DRIED_TEA_LEAVES, Items.GLOW_BERRIES),
    CALM(TeaEffects::calm, CoffeeTeasContent.DRIED_TEA_LEAVES, Items.LILY_OF_THE_VALLEY);

    private final Consumer<LivingEntity> apply;
    private final List<Item> ingredients;

    TeaKind(Consumer<LivingEntity> apply, Item... ingredients) {
        this.apply = apply;
        this.ingredients = List.of(ingredients);
    }

    public Item drink() {
        return switch (this) {
            case GREEN -> CoffeeTeasContent.GREEN_TEA;
            case BLACK -> CoffeeTeasContent.BLACK_TEA;
            case GLOW -> CoffeeTeasContent.GLOW_TEA;
            case CALM -> CoffeeTeasContent.CALM_TEA;
        };
    }

    public void apply(LivingEntity entity) {
        this.apply.accept(entity);
    }

    public static boolean isIngredient(Item item) {
        for (TeaKind kind : values()) {
            if (kind.ingredients.contains(item)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isPrefix(Set<Item> loaded) {
        for (TeaKind kind : values()) {
            if (kind.ingredients.containsAll(loaded)) {
                return true;
            }
        }
        return false;
    }

    public static TeaKind exact(Set<Item> loaded) {
        for (TeaKind kind : values()) {
            if (loaded.size() == kind.ingredients.size() && kind.ingredients.containsAll(loaded)) {
                return kind;
            }
        }
        return null;
    }
}
