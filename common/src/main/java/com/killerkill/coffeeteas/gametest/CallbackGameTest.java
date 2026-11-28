package com.killerkill.coffeeteas.gametest;

import com.mojang.serialization.MapCodec;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;

public final class CallbackGameTest extends GameTestInstance {
    private final Consumer<GameTestHelper> callback;

    public CallbackGameTest(TestData<Holder<TestEnvironmentDefinition<?>>> info, Consumer<GameTestHelper> callback) {
        super(info);
        this.callback = callback;
    }

    @Override
    public void run(GameTestHelper helper) {
        this.callback.accept(helper);
    }

    @Override
    public MapCodec<? extends GameTestInstance> codec() {
        return FunctionGameTestInstance.CODEC;
    }

    @Override
    protected MutableComponent typeDescription() {
        return Component.literal("tea");
    }
}
