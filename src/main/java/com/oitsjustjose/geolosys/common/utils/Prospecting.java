package com.oitsjustjose.geolosys.common.utils;

import java.util.HashSet;

import com.oitsjustjose.geolosys.Geolosys;
import com.oitsjustjose.geolosys.api.GeolosysAPI;
import com.oitsjustjose.geolosys.api.world.deposits.TopLayerDeposit;
import com.oitsjustjose.geolosys.common.config.CommonConfig;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

public class Prospecting {
    private static HashSet<BlockState> depositBlocks;
    private static HashSet<BlockState> detectionBlacklist;
    private static HashSet<BlockState> signalBlocks;

    public static HashSet<BlockState> getDepositBlocks() {
        if (depositBlocks == null) {
            depositBlocks = new HashSet<>();
            populateDepositBlocks();
        }
        return depositBlocks;
    }

    /**
     * @return what the chunk scan counts: everything the pick can detect, except surface deposits such as peat, which
     * would show up as a strong signal wherever they lie
     */
    public static HashSet<BlockState> getSignalBlocks() {
        if (signalBlocks == null) {
            HashSet<BlockState> blocks = new HashSet<>();
            GeolosysAPI.plutonRegistry.getOres().forEach(deposit -> {
                HashSet<BlockState> ores = deposit.getAllOres();
                if (ores != null && !(deposit instanceof TopLayerDeposit)) {
                    ores.stream().filter(state -> state != null && canDetect(state)).forEach(blocks::add);
                }
            });
            signalBlocks = blocks;
        }
        return signalBlocks;
    }

    public static void populateDepositBlocks() {
        signalBlocks = null;
        depositBlocks = new HashSet<>();

        GeolosysAPI.plutonRegistry.getOres().forEach((pluton) -> {
            HashSet<BlockState> ores = pluton.getAllOres();
            if (ores != null) {
                depositBlocks.addAll(ores);
            }
        });
    }

    public static HashSet<BlockState> getDetectionBlacklist() {
        if (detectionBlacklist == null) {
            detectionBlacklist = new HashSet<>();
            populateDetectionBlacklist();
        }
        return detectionBlacklist;
    }

    public static void populateDetectionBlacklist() {
        detectionBlacklist = new HashSet<>();

        CommonConfig.PRO_PICK_DETECTION_BLACKLIST.get().forEach(s -> {
            Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(s));
            if (block != null) {
                detectionBlacklist.add(block.defaultBlockState());
            } else {
                Geolosys.getInstance().LOGGER
                        .warn("The item {} in the proPickDetectionBlacklist config option was not valid", s);
            }
        });
    }

    public static boolean canDetect(BlockState test) {
        return !getDetectionBlacklist().contains(test.getBlock().defaultBlockState());
    }
}
