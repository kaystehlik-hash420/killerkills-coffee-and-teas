package com.killerkill.coffeeteas;

import com.killerkill.coffeeteas.gametest.CallbackGameTest;
import com.killerkill.coffeeteas.gametest.TeaGameTests;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

public final class CoffeeTeasGameTests {
    private CoffeeTeasGameTests() {}

    public static void register(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(Constants.id("tea"), new TestEnvironmentDefinition.AllOf());
        TestData<Holder<TestEnvironmentDefinition<?>>> data =
                new TestData<>(environment, Identifier.withDefaultNamespace("empty"), 100, 0, true);
        event.registerTest(Constants.id("no_heat"), new CallbackGameTest(data, TeaGameTests::noHeat));
        event.registerTest(Constants.id("empty_kettle"), new CallbackGameTest(data, TeaGameTests::emptyRefuses));
        event.registerTest(Constants.id("four_pours"), new CallbackGameTest(data, TeaGameTests::fourPours));
        event.registerTest(Constants.id("green_tea"), new CallbackGameTest(data, TeaGameTests::greenTea));
        event.registerTest(Constants.id("calm_tea"), new CallbackGameTest(data, TeaGameTests::calmTea));
        event.registerTest(Constants.id("creative_keeps_ingredient"), new CallbackGameTest(data, TeaGameTests::creativeKeepsIngredient));
        event.registerTest(Constants.id("black_and_glow"), new CallbackGameTest(data, TeaGameTests::blackAndGlow));
        event.registerTest(Constants.id("grow_and_harvest"), new CallbackGameTest(data, TeaGameTests::growAndHarvest));
        event.registerTest(Constants.id("campfire_dries"), new CallbackGameTest(data, TeaGameTests::campfireDries));
        event.registerTest(Constants.id("seed_drops"), new CallbackGameTest(data, TeaGameTests::seedDrops));
        event.registerTest(Constants.id("trade_compost_cutout"), new CallbackGameTest(data, TeaGameTests::tradeCompostCutout));
    }
}
