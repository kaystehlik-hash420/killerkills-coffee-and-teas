package com.killerkill.coffeeteas;

import com.killerkill.coffeeteas.gametest.TeaGameTests;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class CoffeeTeasGameTests {
    private static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS =
            DeferredRegister.create(BuiltInRegistries.TEST_FUNCTION, Constants.MOD_ID);
    private static final List<Test> TESTS = List.of(
            test("no_heat", TeaGameTests::noHeat),
            test("empty_kettle", TeaGameTests::emptyRefuses),
            test("four_pours", TeaGameTests::fourPours),
            test("green_tea", TeaGameTests::greenTea),
            test("calm_tea", TeaGameTests::calmTea),
            test("creative_keeps_ingredient", TeaGameTests::creativeKeepsIngredient),
            test("black_and_glow", TeaGameTests::blackAndGlow),
            test("grow_and_harvest", TeaGameTests::growAndHarvest),
            test("campfire_dries", TeaGameTests::campfireDries),
            test("seed_drops", TeaGameTests::seedDrops),
            test("trade_compost_cutout", TeaGameTests::tradeCompostCutout));

    private CoffeeTeasGameTests() {}

    public static void register(IEventBus bus) {
        FUNCTIONS.register(bus);
        bus.addListener(CoffeeTeasGameTests::registerTests);
    }

    private static void registerTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> environment =
                event.registerEnvironment(Constants.id("tea"), new TestEnvironmentDefinition.AllOf());
        TestData<Holder<TestEnvironmentDefinition<?>>> data =
                new TestData<>(environment, Identifier.withDefaultNamespace("empty"), 100, 0, true);
        for (Test test : TESTS) {
            event.registerTest(
                    Constants.id(test.name),
                    new FunctionGameTestInstance(test.function.key(), data));
        }
    }

    private static Test test(String name, Consumer<GameTestHelper> body) {
        return new Test(name, FUNCTIONS.register(name, () -> body));
    }

    private record Test(String name, DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> function) {}
}
