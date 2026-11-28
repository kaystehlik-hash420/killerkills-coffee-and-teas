package com.killerkill.coffeeteas;

import com.killerkill.coffeeteas.platform.Services;

public class CommonClass {
    public static void init() {
        Constants.LOG.info(
                "Loaded {} on {} ({})",
                Constants.MOD_NAME,
                Services.PLATFORM.getPlatformName(),
                Services.PLATFORM.getEnvironmentName());
    }
}
