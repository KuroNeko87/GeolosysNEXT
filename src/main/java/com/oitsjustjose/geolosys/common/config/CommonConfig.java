package com.oitsjustjose.geolosys.common.config;

import java.util.List;

import com.google.common.collect.Lists;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;

public class CommonConfig {
    public static final ModConfigSpec COMMON_CONFIG;
    private static final Builder COMMON_BUILDER = new Builder();
    public static ModConfigSpec.BooleanValue DEBUG_WORLD_GEN;
    public static ModConfigSpec.BooleanValue ADVANCED_DEBUG_WORLD_GEN;
    public static ModConfigSpec.BooleanValue REMOVE_VEIN_ORES;
    public static ModConfigSpec.DoubleValue CHUNK_SKIP_CHANCE;
    public static ModConfigSpec.IntValue MAX_SAMPLES_PER_CHUNK;
    public static ModConfigSpec.IntValue NUMBER_PLUTONS_PER_CHUNK;
    public static ModConfigSpec.BooleanValue ENABLE_PRO_PICK_DMG;
    public static ModConfigSpec.IntValue PRO_PICK_DURABILITY;
    public static ModConfigSpec.IntValue PRO_PICK_RANGE;
    public static ModConfigSpec.IntValue PRO_PICK_DIAMETER;
    public static ModConfigSpec.ConfigValue<List<? extends String>> PRO_PICK_DETECTION_BLACKLIST;
    public static ModConfigSpec.ConfigValue<List<? extends String>> DEFAULT_REPLACEMENT_MATS;
    private static final String CATEGORY_FEATURE_CONTROL = "feature control";
    private static final String CATEGORY_PROSPECTING = "prospecting";

    private static final List<String> stoneIshMaterials = Lists.newArrayList("minecraft:stone", "minecraft:andesite", "minecraft:diorite", "minecraft:granite", "minecraft:netherrack", "minecraft:sandstone", "minecraft:deepslate", "minecraft:tuff", "minecraft:calcite", "minecraft:dripstone_block");

    static {
        init();
        COMMON_CONFIG = COMMON_BUILDER.build();
    }

    private static void init() {
        COMMON_BUILDER.comment("Feature Control").push(CATEGORY_FEATURE_CONTROL);
        DEBUG_WORLD_GEN = COMMON_BUILDER.comment("Output info into the logs when generating Geolosys deposits").define("debugWorldgen", false);
        ADVANCED_DEBUG_WORLD_GEN = COMMON_BUILDER.comment("Outputs really advanced info when generating deposits.").define("advancedDebugWorldGen", false);
        REMOVE_VEIN_ORES = COMMON_BUILDER.comment("Setting this to true will flat out replace all Vein blocks (Copper + Granite Veins and Iron + Tuff Veins)\n Otherwise, setting to false will allow you to replace vanilla ores associated with ore veins with geolosys equivalents.").define("removeVeinOres", false);
        DEFAULT_REPLACEMENT_MATS = COMMON_BUILDER.comment("The fallback materials which a Deposit can replace if they're not specified by the deposit itself\n" + "Format: Comma-delimited set of <modid:block> (see default for example)").defineList("defaultReplacementMaterials", stoneIshMaterials, rawName -> rawName instanceof String);
        COMMON_BUILDER.pop();

        COMMON_BUILDER.comment("Prospecting Options").push(CATEGORY_PROSPECTING);
        MAX_SAMPLES_PER_CHUNK = COMMON_BUILDER.comment("Maximum samples that can generate with each pluton within a chunk").defineInRange("maxSamplesPerChunk", 10, 1, 256);
        NUMBER_PLUTONS_PER_CHUNK = COMMON_BUILDER.comment("The number of times Geolosys will attempt to place plutons in a given chunk").defineInRange("numPlutonsPerChunk", 2, 1, Integer.MAX_VALUE);
        CHUNK_SKIP_CHANCE = COMMON_BUILDER.comment("The upper limit of RNG for generating any pluton in a given chunk.\nLarger values indicate further distance between plutons.").defineInRange("chunkSkipChance", 0.84, 0.0, 1.0);
        ENABLE_PRO_PICK_DMG = COMMON_BUILDER.comment("Allow the prospector's pick to get damaged").define("enableProPickDmg", false);
        PRO_PICK_DURABILITY = COMMON_BUILDER.comment("Max durability of a prospector's pick if damage is enabled").defineInRange("proPickDurability", 1024, 1, Integer.MAX_VALUE);
        PRO_PICK_RANGE = COMMON_BUILDER.comment("The range (depth) of the prospector's pick prospecting cycle").defineInRange("proPickRange", 5, 1, Integer.MAX_VALUE);
        PRO_PICK_DIAMETER = COMMON_BUILDER.comment("The diameter of the prospector's pick prospecting cycle").defineInRange("proPickDiameter", 5, 1, Integer.MAX_VALUE);
        PRO_PICK_DETECTION_BLACKLIST = COMMON_BUILDER.comment("A list of blocks to always ignore when prospecting, even if they're in a deposit.").defineList("proPickDetectionBlacklist", stoneIshMaterials, rawName -> rawName instanceof String);
        COMMON_BUILDER.pop();
    }
}
