package com.killerkill.coffeeteas.block.entity;

import com.killerkill.coffeeteas.content.CoffeeTeasContent;
import com.killerkill.coffeeteas.tea.KettleHeat;
import com.killerkill.coffeeteas.tea.TeaKind;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public class KettleBlockEntity extends BlockEntity {
    public static final int SERVINGS = 4;
    private int water;
    private @Nullable Item first;
    private @Nullable Item second;

    public KettleBlockEntity(BlockPos pos, BlockState state) {
        super(CoffeeTeasContent.KETTLE_BE, pos, state);
    }

    public int water() {
        return this.water;
    }

    public boolean fill() {
        if (this.water >= SERVINGS) {
            return false;
        }
        this.water = SERVINGS;
        this.changed();
        return true;
    }

    public boolean addIngredient(ItemStack stack, boolean consume) {
        Item item = stack.getItem();
        if (stack.isEmpty() || !this.accepts(item)) {
            return false;
        }
        if (this.first == null) {
            this.first = item;
        } else {
            this.second = item;
        }
        if (consume) {
            stack.shrink(1);
        }
        this.changed();
        return true;
    }

    public @Nullable Item pourDrink() {
        if (this.level == null || this.water <= 0 || !KettleHeat.isHot(this.level, this.worldPosition)) {
            return null;
        }
        TeaKind kind = TeaKind.exact(this.ingredients());
        if (kind == null) {
            return null;
        }
        this.water--;
        if (this.water == 0) {
            this.first = null;
            this.second = null;
        }
        this.changed();
        return kind.drink();
    }

    private boolean accepts(Item item) {
        if (this.first != null && this.second != null) {
            return false;
        }
        if (item == this.first || item == this.second) {
            return false;
        }
        Set<Item> next = this.ingredients();
        next.add(item);
        return TeaKind.isPrefix(next);
    }

    private Set<Item> ingredients() {
        Set<Item> items = new HashSet<>();
        if (this.first != null) {
            items.add(this.first);
        }
        if (this.second != null) {
            items.add(this.second);
        }
        return items;
    }

    private void changed() {
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("Water", this.water);
        this.writeItem(output, "First", this.first);
        this.writeItem(output, "Second", this.second);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.water = input.getIntOr("Water", 0);
        this.first = this.readItem(input, "First");
        this.second = this.readItem(input, "Second");
    }

    private void writeItem(ValueOutput output, String key, @Nullable Item item) {
        if (item != null) {
            output.putString(key, BuiltInRegistries.ITEM.getKey(item).toString());
        }
    }

    private @Nullable Item readItem(ValueInput input, String key) {
        String id = input.getStringOr(key, "");
        if (id.isEmpty()) {
            return null;
        }
        return BuiltInRegistries.ITEM.getValue(Identifier.parse(id));
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }
}
