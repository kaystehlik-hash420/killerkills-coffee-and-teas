package com.killerkill.coffeeteas.item;

import com.killerkill.coffeeteas.content.CoffeeTeasContent;
import com.killerkill.coffeeteas.tea.TeaKind;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.level.Level;

public class TeaItem extends Item {
    private final TeaKind kind;

    public TeaItem(TeaKind kind, Properties properties) {
        super(properties.stacksTo(16).component(net.minecraft.core.component.DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK));
        this.kind = kind;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide()) {
            this.kind.apply(entity);
        }
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (entity instanceof Player player && player.hasInfiniteMaterials()) {
            return result;
        }
        ItemStack mug = new ItemStack(CoffeeTeasContent.MUG);
        if (result.isEmpty()) {
            return mug;
        }
        if (entity instanceof Player player && !player.getInventory().add(mug)) {
            player.drop(mug, false, net.minecraft.util.Prediction.SERVER_ONLY);
        }
        return result;
    }
}
