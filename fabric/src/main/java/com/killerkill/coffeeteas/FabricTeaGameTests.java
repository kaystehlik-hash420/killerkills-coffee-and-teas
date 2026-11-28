package com.killerkill.coffeeteas;

import com.killerkill.coffeeteas.gametest.TeaGameTests;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

public class FabricTeaGameTests {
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
}
