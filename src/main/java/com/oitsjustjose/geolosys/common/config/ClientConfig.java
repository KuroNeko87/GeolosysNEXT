package com.oitsjustjose.geolosys.common.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;

public class ClientConfig {
    public static final ModConfigSpec CLIENT_CONFIG;
    private static final Builder CLIENT_BUILDER = new Builder();
    private static final String CATEGORY_CLIENT = "client";
    public static ModConfigSpec.IntValue PROPICK_HUD_X;
    public static ModConfigSpec.IntValue PROPICK_HUD_Y;
    public static ModConfigSpec.BooleanValue ENABLE_TAG_DEBUG;

    static {
        init();
        CLIENT_CONFIG = CLIENT_BUILDER.build();
    }

    public static void init() {
        CLIENT_BUILDER.comment("Client-Side Settings").push(CATEGORY_CLIENT);

        PROPICK_HUD_X = CLIENT_BUILDER.comment("The X-position of the Prospector's Pickaxe Depth HUD").defineInRange("propickHUDX", 2, 0, Integer.MAX_VALUE);
        PROPICK_HUD_Y = CLIENT_BUILDER.comment("The Y-position of the Prospector's Pickaxe Depth HUD").defineInRange("propickHUDY", 2, 0, Integer.MAX_VALUE);
        ENABLE_TAG_DEBUG = CLIENT_BUILDER.comment("Enable Minecraft object tag tooltip with Advanced Tooltips on (F3+\"H\")").define("enableTagDebug", true);
        CLIENT_BUILDER.pop();
    }
}
