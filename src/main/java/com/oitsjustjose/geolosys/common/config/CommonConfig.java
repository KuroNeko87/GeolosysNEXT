package com.oitsjustjose.geolosys.common.config;

import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.core.io.WritingMode;
import com.google.common.collect.Lists;
import com.oitsjustjose.geolosys.common.items.ProPickTier;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.Builder;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class CommonConfig {
    public static final ForgeConfigSpec COMMON_CONFIG;
    private static final Builder COMMON_BUILDER = new Builder();
    public static ForgeConfigSpec.BooleanValue DEBUG_WORLD_GEN;
    public static ForgeConfigSpec.BooleanValue ADVANCED_DEBUG_WORLD_GEN;
    public static ForgeConfigSpec.BooleanValue REMOVE_VEIN_ORES;
    public static ForgeConfigSpec.DoubleValue CHUNK_SKIP_CHANCE;
    public static ForgeConfigSpec.IntValue MAX_SAMPLES_PER_CHUNK;
    public static ForgeConfigSpec.IntValue NUMBER_PLUTONS_PER_CHUNK;
    public static ForgeConfigSpec.BooleanValue ENABLE_PRO_PICK;
    public static ForgeConfigSpec.BooleanValue PICKS_WEAR_OUT;
    public static ForgeConfigSpec.BooleanValue CHUNK_SCAN_NAMES_ORES;
    public static final Map<ProPickTier, PickSettings> PICKS = new EnumMap<>(ProPickTier.class);
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> PRO_PICK_DETECTION_BLACKLIST;
    public static ForgeConfigSpec.BooleanValue GIVE_MANUAL_TO_NEW;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> DEFAULT_REPLACEMENT_MATS;
    private static final String CATEGORY_FEATURE_CONTROL = "feature control";
    private static final String CATEGORY_PROSPECTING = "prospecting";

    private static final List<String> stoneIshMaterials = Lists.newArrayList("minecraft:stone", "minecraft:andesite", "minecraft:diorite", "minecraft:granite", "minecraft:netherrack", "minecraft:sandstone", "minecraft:deepslate", "minecraft:tuff", "minecraft:calcite", "minecraft:dripstone_block");

    static {
        init();
        CompatConfig.init(COMMON_BUILDER);
        COMMON_CONFIG = COMMON_BUILDER.build();
    }

    public static void loadConfig(ForgeConfigSpec spec, Path path) {
        final CommentedFileConfig configData = CommentedFileConfig.builder(path).sync().autosave().writingMode(WritingMode.REPLACE).build();

        configData.load();
        spec.setConfig(configData);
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
        ENABLE_PRO_PICK = COMMON_BUILDER.comment("Enable the prospector's pickaxe").define("enableProPick", true);
        PICKS_WEAR_OUT = COMMON_BUILDER.comment("Prospector's picks wear out. Needs a restart").define("picksWearOut", true);
        CHUNK_SCAN_NAMES_ORES = COMMON_BUILDER.comment("When a pick finds nothing nearby, name every ore in the chunk instead of only telling how strong and deep the signal is").define("chunkScanNamesOres", false);
        PRO_PICK_DETECTION_BLACKLIST = COMMON_BUILDER.comment("A list of blocks to always ignore when prospecting, even if they're in a deposit.").defineList("proPickDetectionBlacklist", stoneIshMaterials, rawName -> rawName instanceof String);
        GIVE_MANUAL_TO_NEW = COMMON_BUILDER.comment("Give players a Field Manual if they haven't gotten one").define("giveManual", true);
        definePick(ProPickTier.COPPER, 190, 8, 5, 0);
        definePick(ProPickTier.IRON, 250, 12, 5, 0);
        definePick(ProPickTier.GOLD, 32, 12, 9, 1);
        COMMON_BUILDER.pop();
    }

    private static void definePick(ProPickTier tier, int durability, int range, int width, int chunkRadius) {
        COMMON_BUILDER.push(tier.metal + " pick");
        PICKS.put(tier, new PickSettings(
                COMMON_BUILDER.comment("Uses, if picks wear out. Needs a restart").defineInRange("durability", durability, 1, 100000),
                COMMON_BUILDER.comment("How many blocks deep the close scan reaches").defineInRange("range", range, 1, 64),
                COMMON_BUILDER.comment("How many blocks wide the close scan is").defineInRange("width", width, 1, 33),
                COMMON_BUILDER.comment("How many chunks in each direction the chunk scan looks at besides the current one").defineInRange("chunkRadius", chunkRadius, 0, 4)));
        COMMON_BUILDER.pop();
    }

    public record PickSettings(ForgeConfigSpec.IntValue durability, ForgeConfigSpec.IntValue range, ForgeConfigSpec.IntValue width, ForgeConfigSpec.IntValue chunkRadius) {
    }
}
