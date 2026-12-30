package com.oitsjustjose.geolosys.common.network;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashSet;

public class PacketHelpers {
    public static String messagify(HashSet<BlockState> blocks) {
        StringBuilder sb = new StringBuilder();
        // I hate old for-loops but I need the index.
        int idx = 0;
        for (BlockState b : blocks) {
            sb.append(new ItemStack(b.getBlock()).getDisplayName().getString().replace("[", "").replace("]", ""));
            if ((idx + 2) == blocks.size()) {
                sb.append(" & ");
            } else if ((idx + 1) != blocks.size()) {
                sb.append(", ");
            }
            idx++;
        }
        return sb.toString();
    }
}
