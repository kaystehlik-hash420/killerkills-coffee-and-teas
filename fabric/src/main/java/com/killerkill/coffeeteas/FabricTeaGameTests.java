package com.killerkill.coffeeteas;

import com.killerkill.coffeeteas.gametest.TeaGameTests;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

public class FabricTeaGameTests {
    @GameTest(structure = "minecraft:empty", maxTicks = 100)
    public void modPresenceFlag(GameTestHelper helper) {
        TeaGameTests.modPresenceFlag(helper);
    }

    @GameTest(structure = "minecraft:empty", maxTicks = 100)
    public void noHeat(GameTestHelper helper) {
        TeaGameTests.noHeat(helper);
    }

    @GameTest(structure = "minecraft:empty", maxTicks = 100)
    public void emptyKettle(GameTestHelper helper) {
        TeaGameTests.emptyRefuses(helper);
    }

    @GameTest(structure = "minecraft:empty", maxTicks = 100)
    public void fourPours(GameTestHelper helper) {
        TeaGameTests.fourPours(helper);
    }

    @GameTest(structure = "minecraft:empty", maxTicks = 100)
    public void greenTea(GameTestHelper helper) {
        TeaGameTests.greenTea(helper);
    }

    @GameTest(structure = "minecraft:empty", maxTicks = 100)
    public void calmTea(GameTestHelper helper) {
        TeaGameTests.calmTea(helper);
    }

    @GameTest(structure = "minecraft:empty", maxTicks = 100)
    public void creativeKeepsIngredient(GameTestHelper helper) {
        TeaGameTests.creativeKeepsIngredient(helper);
    }

    @GameTest(structure = "minecraft:empty", maxTicks = 100)
    public void blackAndGlow(GameTestHelper helper) {
        TeaGameTests.blackAndGlow(helper);
    }

    @GameTest(structure = "minecraft:empty", maxTicks = 100)
    public void growAndHarvest(GameTestHelper helper) {
        TeaGameTests.growAndHarvest(helper);
    }

    @GameTest(structure = "minecraft:empty", maxTicks = 100)
    public void campfireDries(GameTestHelper helper) {
        TeaGameTests.campfireDries(helper);
    }

    @GameTest(structure = "minecraft:empty", maxTicks = 100)
    public void seedDrops(GameTestHelper helper) {
        TeaGameTests.seedDrops(helper);
    }

    @GameTest(structure = "minecraft:empty", maxTicks = 100)
    public void tradeCompostCutout(GameTestHelper helper) {
        TeaGameTests.tradeCompostCutout(helper);
    }
}
